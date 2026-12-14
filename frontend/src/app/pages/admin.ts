import { Component, OnInit, inject, signal } from '@angular/core';
import { DatePipe } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { ApiService, messageErreur } from '../api.service';
import { ADHESIONS, DIFFICULTES, Horloge, NIVEAUX, Rapport, ResultatPlanificateur, Sentier } from '../modeles';

// Administration : modifier un randonneur, rapport d'utilisation des sentiers,
// et boutons pour déclencher le planificateur sans attendre une vraie échéance.
@Component({
  selector: 'app-admin',
  imports: [FormsModule, DatePipe],
  template: `
    <h1>Administration</h1>

    <!-- 1. Mettre à jour un randonneur -->
    <h2>Modifier un randonneur</h2>
    <form class="boite" (ngSubmit)="modifier()">
      <label>Courriel du randonneur <input name="courriel" type="email" [(ngModel)]="courriel" required></label>
      <label>Adhésion
        <select name="adhesion" [(ngModel)]="adhesion">
          <option value="">Ne pas changer</option>
          @for (a of adhesions; track a) { <option [value]="a">{{ a }}</option> }
        </select>
      </label>
      <label>Niveau d'habileté
        <select name="niveau" [(ngModel)]="niveau">
          <option value="">Ne pas changer</option>
          @for (n of niveaux; track n) { <option [value]="n">{{ n }}</option> }
        </select>
      </label>
      <label>Numéro de certification (laisser vide pour ne pas changer)
        <input name="certNumero" [(ngModel)]="certNumero">
      </label>
      <label>Date de délivrance <input name="certDebut" type="date" [(ngModel)]="certDelivrance"></label>
      <label>Date d'expiration <input name="certFin" type="date" [(ngModel)]="certExpiration"></label>
      <label>Niveau d'organisateur (obligatoire avec une certification)
        <select name="niveauOrg" [(ngModel)]="niveauOrganisateur">
          <option value="">Ne pas changer</option>
          @for (d of difficultes; track d) { <option [value]="d">{{ d }}</option> }
        </select>
      </label>
      @if (erreurModif()) { <p class="erreur">{{ erreurModif() }}</p> }
      @if (succesModif()) { <p class="succes">{{ succesModif() }}</p> }
      <button type="submit">Enregistrer</button>
    </form>

    <!-- 2. Rapport d'utilisation des sentiers -->
    <h2>Rapport d'utilisation d'un sentier</h2>
    <form class="boite" (ngSubmit)="genererRapport()">
      <label>Sentier
        <select name="sentier" [(ngModel)]="sentierId">
          <option value="">Choisir un sentier</option>
          @for (s of sentiers(); track s.trailId) { <option [value]="s.trailId">{{ s.name }}</option> }
        </select>
      </label>
      <label>Du <input name="debut" type="date" [(ngModel)]="debut"></label>
      <label>Au <input name="fin" type="date" [(ngModel)]="fin"></label>
      @if (erreurRapport()) { <p class="erreur">{{ erreurRapport() }}</p> }
      <button type="submit">Générer</button>

      @if (rapport(); as r) {
        <table style="margin-top: 12px">
          <tr><th>Sentier</th><th>Période</th><th>Randonnées tenues</th><th>Participants</th><th>Randonnées annulées</th></tr>
          <tr>
            <td>{{ r.trailName }}</td>
            <td>{{ r.startDate }} au {{ r.endDate }}</td>
            <td>{{ r.hikesHeld }}</td>
            <td>{{ r.participants }}</td>
            <td>{{ r.hikesCancelled }}</td>
          </tr>
        </table>
      }
    </form>

    <!-- 3. Planificateur (démonstration) -->
    <h2>Planificateur (démonstration)</h2>
    <div class="boite">
      <p>Le planificateur s'exécute chaque minute. Pour ne pas attendre une vraie échéance,
        on peut avancer l'heure de l'application puis le lancer tout de suite.</p>
      @if (horloge(); as h) {
        <p><b>Heure de l'application :</b> {{ h.maintenant | date: 'yyyy-MM-dd HH:mm' }}
          (décalage : {{ h.decalageHeures }} h)</p>
      }
      <p>
        <input type="number" [(ngModel)]="heures" style="width: 80px; display: inline; padding: 7px">
        <button type="button" (click)="avancer()">Avancer de {{ heures }} heures</button>
        <button type="button" class="secondaire" (click)="reinitialiser()">Revenir à l'heure réelle</button>
      </p>
      <p><button type="button" (click)="executer()">Lancer le planificateur (fermer, rappel, terminer)</button></p>
      @if (resultat(); as res) {
        <p class="succes">Fermées : {{ res.fermees }}, rappels envoyés : {{ res.rappels }}, terminées : {{ res.terminees }}</p>
      }
      @if (erreurPlanif()) { <p class="erreur">{{ erreurPlanif() }}</p> }
    </div>
  `
})
export class Admin implements OnInit {
  private api = inject(ApiService);

  protected adhesions = ADHESIONS;
  protected niveaux = NIVEAUX;
  protected difficultes = DIFFICULTES;

  // Modifier un randonneur
  protected courriel = '';
  protected adhesion = '';
  protected niveau = '';
  protected certNumero = '';
  protected certDelivrance = '';
  protected certExpiration = '';
  protected niveauOrganisateur = '';
  protected erreurModif = signal('');
  protected succesModif = signal('');

  // Rapport
  protected sentiers = signal<Sentier[]>([]);
  protected sentierId = '';
  protected debut = `${new Date().getFullYear()}-01-01`;
  protected fin = `${new Date().getFullYear()}-12-31`;
  protected rapport = signal<Rapport | null>(null);
  protected erreurRapport = signal('');

  // Planificateur
  protected horloge = signal<Horloge | null>(null);
  protected heures = 24;
  protected resultat = signal<ResultatPlanificateur | null>(null);
  protected erreurPlanif = signal('');

  ngOnInit() {
    this.api.sentiers().subscribe(liste => this.sentiers.set(liste));
    this.chargerHorloge();
  }

  modifier() {
    this.erreurModif.set('');
    this.succesModif.set('');
    const certification = this.certNumero
      ? { certificateNumber: this.certNumero, issueDate: this.certDelivrance, expiryDate: this.certExpiration }
      : null;
    this.api.modifierRandonneur(this.courriel, {
      adhesion: this.adhesion || null,
      niveau: this.niveau || null,
      certification,
      niveauOrganisateur: this.niveauOrganisateur || null
    }).subscribe({
      next: () => this.succesModif.set(`Le randonneur ${this.courriel} a été mis à jour.`),
      error: e => this.erreurModif.set(messageErreur(e))
    });
  }

  genererRapport() {
    this.erreurRapport.set('');
    this.rapport.set(null);
    if (!this.sentierId) {
      this.erreurRapport.set('Choisissez un sentier.');
      return;
    }
    this.api.rapport(this.sentierId, this.debut, this.fin).subscribe({
      next: r => this.rapport.set(r),
      error: e => this.erreurRapport.set(messageErreur(e))
    });
  }

  chargerHorloge() {
    this.api.horloge().subscribe(h => this.horloge.set(h));
  }

  avancer() {
    this.api.avancerHorloge(this.heures).subscribe({
      next: h => this.horloge.set(h),
      error: e => this.erreurPlanif.set(messageErreur(e))
    });
  }

  reinitialiser() {
    this.api.reinitialiserHorloge().subscribe(h => this.horloge.set(h));
  }

  executer() {
    this.erreurPlanif.set('');
    this.api.executerPlanificateur().subscribe({
      next: r => this.resultat.set(r),
      error: e => this.erreurPlanif.set(messageErreur(e))
    });
  }
}
