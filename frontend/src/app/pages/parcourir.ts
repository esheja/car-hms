import { Component, OnInit, inject, signal } from '@angular/core';
import { DatePipe } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { ApiService, messageErreur } from '../api.service';
import { AuthService } from '../auth.service';
import { DIFFICULTES, RandonneeResume } from '../modeles';

// Parcourir les randonnées (public). Filtre « Pour moi » seulement pour un randonneur connecté (H3).
@Component({
  selector: 'app-parcourir',
  imports: [FormsModule, RouterLink, DatePipe],
  template: `
    <h1>Randonnées</h1>
    <p class="sous-titre">Les sorties du club dans le parc de la Gatineau. Cliquez sur un titre pour voir les détails.</p>

    <form class="boite filtres" (ngSubmit)="chercher()">
      <label>Sentier
        <input name="sentier" [(ngModel)]="sentier" placeholder="Nom du sentier">
      </label>
      <label>Date
        <input name="date" type="date" [(ngModel)]="date">
      </label>
      <label>Difficulté
        <select name="difficulte" [(ngModel)]="difficulte">
          <option value="">Toutes</option>
          @for (d of difficultes; track d) { <option [value]="d">{{ d }}</option> }
        </select>
      </label>
      @if (auth.randonneur()) {
        <label><input name="pourMoi" type="checkbox" [(ngModel)]="pourMoi"> Pour moi</label>
      }
      <button type="submit">Chercher</button>
    </form>

    @if (erreur()) { <p class="erreur">{{ erreur() }}</p> }

    @if (randonnees().length === 0) {
      <p>Aucune randonnée ouverte pour le moment.</p>
    } @else {
      <table>
        <tr>
          <th>Titre</th><th>Sentier</th><th>Date</th><th>Difficulté</th><th>Organisateur</th><th>Places</th>
        </tr>
        @for (r of randonnees(); track r.hikeId) {
          <tr>
            <td><a [routerLink]="['/randonnees', r.hikeId]">{{ r.title }}</a></td>
            <td>{{ r.trailName }}</td>
            <td>{{ r.startDateTime | date: 'yyyy-MM-dd HH:mm' }}</td>
            <td>{{ r.difficulty }}</td>
            <td>{{ r.organizerName }}</td>
            <td>
              @if (r.waitlistOnly) { <span class="etiquette complete">Liste d'attente</span> }
              @else { {{ r.remainingPlaces }} }
            </td>
          </tr>
        }
      </table>
    }
  `
})
export class Parcourir implements OnInit {
  private api = inject(ApiService);
  protected auth = inject(AuthService);

  protected difficultes = DIFFICULTES;
  protected sentier = '';
  protected date = '';
  protected difficulte = '';
  protected pourMoi = false;

  protected randonnees = signal<RandonneeResume[]>([]);
  protected erreur = signal('');

  ngOnInit() {
    this.chercher();
  }

  chercher() {
    this.erreur.set('');
    this.api.parcourir(this.sentier, this.date, this.difficulte, this.pourMoi).subscribe({
      next: liste => this.randonnees.set(liste),
      error: e => this.erreur.set(messageErreur(e))
    });
  }
}
