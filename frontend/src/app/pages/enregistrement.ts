import { Component, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { ApiService, messageErreur } from '../api.service';
import { NIVEAUX } from '../modeles';

// Cas d'utilisation S'enregistrer (avec un code d'invitation).
@Component({
  selector: 'app-enregistrement',
  imports: [FormsModule, RouterLink],
  template: `
    <h1>S'enregistrer</h1>

    @if (succes()) {
      <p class="succes">Votre compte est créé. Vous pouvez maintenant <a routerLink="/connexion">vous connecter</a>.</p>
    } @else {
      <form class="boite" (ngSubmit)="enregistrer()">
        <label>Code d'invitation <input name="code" [(ngModel)]="code" required></label>
        <label>Courriel <input name="courriel" type="email" [(ngModel)]="courriel" required></label>
        <label>Mot de passe <input name="motDePasse" type="password" [(ngModel)]="motDePasse" required></label>
        <label>Nom complet <input name="nom" [(ngModel)]="nom" required></label>
        <label>Téléphone <input name="telephone" [(ngModel)]="telephone" required></label>
        <label>Adresse <input name="adresse" [(ngModel)]="adresse" required></label>
        <label>Date de naissance <input name="naissance" type="date" [(ngModel)]="naissance" required></label>
        <label>Contact d'urgence (nom) <input name="contactNom" [(ngModel)]="contactNom" required></label>
        <label>Contact d'urgence (téléphone) <input name="contactTel" [(ngModel)]="contactTelephone" required></label>
        <label>Niveau d'habileté
          <select name="niveau" [(ngModel)]="niveau">
            @for (n of niveaux; track n) { <option [value]="n">{{ n }}</option> }
          </select>
        </label>
        <label>Tuteur légal (obligatoire si moins de 18 ans) <input name="tuteur" [(ngModel)]="tuteur"></label>
        <label><input name="decharge" type="checkbox" [(ngModel)]="decharge"> J'accepte la décharge de responsabilité</label>
        @if (erreur()) { <p class="erreur">{{ erreur() }}</p> }
        <button type="submit">Créer mon compte</button>
      </form>
    }
  `
})
export class Enregistrement {
  private api = inject(ApiService);

  protected niveaux = NIVEAUX;
  protected code = '';
  protected courriel = '';
  protected motDePasse = '';
  protected nom = '';
  protected telephone = '';
  protected adresse = '';
  protected naissance = '';
  protected contactNom = '';
  protected contactTelephone = '';
  protected niveau = 'débutant';
  protected tuteur = '';
  protected decharge = false;

  protected erreur = signal('');
  protected succes = signal(false);

  enregistrer() {
    this.erreur.set('');
    if (!this.naissance) {
      this.erreur.set('La date de naissance est obligatoire.');
      return;
    }
    this.api.enregistrer({
      invitationCode: this.code,
      email: this.courriel,
      password: this.motDePasse,
      fullName: this.nom,
      phone: this.telephone,
      address: this.adresse,
      birthDate: this.naissance,
      emergencyContact: { name: this.contactNom, phone: this.contactTelephone },
      skillLevel: this.niveau,
      waiverAccepted: this.decharge,
      legalGuardianName: this.tuteur || null
    }).subscribe({
      next: () => this.succes.set(true),
      error: e => this.erreur.set(messageErreur(e))
    });
  }
}
