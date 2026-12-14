import { Component, OnInit, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { ApiService, messageErreur } from '../api.service';
import { Sentier } from '../modeles';

// Cas d'utilisation Créer une randonnée (organisateur).
// Les règles (certification, saison du sentier, date limite, conflits) sont vérifiées par le backend.
@Component({
  selector: 'app-creer-randonnee',
  imports: [FormsModule],
  template: `
    <h1>Créer une randonnée</h1>
    <form class="boite" (ngSubmit)="creer()">
      <label>Titre <input name="titre" [(ngModel)]="titre" required></label>
      <label>Description <textarea name="description" rows="3" [(ngModel)]="description"></textarea></label>
      <label>Sentier
        <select name="sentier" [(ngModel)]="sentierId" required>
          <option value="">Choisir un sentier</option>
          @for (s of sentiers(); track s.trailId) {
            <option [value]="s.trailId">{{ s.name }} ({{ s.difficulty }}, {{ s.season }})</option>
          }
        </select>
      </label>
      <label>Début <input name="debut" type="datetime-local" [(ngModel)]="debut" required></label>
      <label>Durée prévue (minutes) <input name="duree" type="number" min="1" [(ngModel)]="dureeMinutes"></label>
      <label>Date limite d'inscription (au plus 2 semaines avant le début)
        <input name="dateLimite" type="datetime-local" [(ngModel)]="dateLimite" required>
      </label>
      <label>Capacité <input name="capacite" type="number" min="1" [(ngModel)]="capacite"></label>
      @if (erreur()) { <p class="erreur">{{ erreur() }}</p> }
      <button type="submit">Créer</button>
    </form>
  `
})
export class CreerRandonnee implements OnInit {
  private api = inject(ApiService);
  private router = inject(Router);

  protected sentiers = signal<Sentier[]>([]);
  protected titre = '';
  protected description = '';
  protected sentierId = '';
  protected debut = '';
  protected dureeMinutes = 120;
  protected dateLimite = '';
  protected capacite = 10;
  protected erreur = signal('');

  ngOnInit() {
    this.api.sentiers().subscribe({
      next: liste => this.sentiers.set(liste),
      error: e => this.erreur.set(messageErreur(e))
    });
  }

  creer() {
    this.erreur.set('');
    if (!this.sentierId || !this.debut || !this.dateLimite) {
      this.erreur.set('Le sentier, le début et la date limite sont obligatoires.');
      return;
    }
    this.api.creerRandonnee({
      titre: this.titre,
      description: this.description,
      sentierId: this.sentierId,
      debut: this.debut,
      dureeMinutes: this.dureeMinutes,
      dateLimite: this.dateLimite,
      capacite: this.capacite
    }).subscribe({
      next: r => this.router.navigate(['/randonnees', r.id]),
      error: e => this.erreur.set(messageErreur(e))
    });
  }
}
