import { Component, OnInit, inject, signal } from '@angular/core';
import { DatePipe } from '@angular/common';
import { RouterLink } from '@angular/router';
import { ApiService, messageErreur } from '../api.service';
import { RandonneeResume, classeStatut } from '../modeles';

// Les randonnées de l'organisateur, avec le cas d'utilisation Annuler une randonnée (motif obligatoire).
@Component({
  selector: 'app-mes-randonnees',
  imports: [RouterLink, DatePipe],
  template: `
    <h1>Mes randonnées</h1>
    <p><a routerLink="/creer">+ Créer une randonnée</a></p>

    @if (erreur()) { <p class="erreur">{{ erreur() }}</p> }
    @if (succes()) { <p class="succes">{{ succes() }}</p> }

    @if (randonnees().length === 0) {
      <p>Vous ne dirigez aucune randonnée.</p>
    } @else {
      <table>
        <tr><th>Titre</th><th>Sentier</th><th>Date</th><th>Places restantes</th><th>Statut</th><th></th></tr>
        @for (r of randonnees(); track r.hikeId) {
          <tr>
            <td>{{ r.title }}</td>
            <td>{{ r.trailName }}</td>
            <td>{{ r.startDateTime | date: 'yyyy-MM-dd HH:mm' }}</td>
            <td>{{ r.remainingPlaces }}</td>
            <td><span [class]="classeStatut(r.status)">{{ r.status }}</span></td>
            <td>
              @if (r.status !== 'annulée' && r.status !== 'terminée') {
                <button type="button" class="danger" (click)="annuler(r)">Annuler</button>
              }
            </td>
          </tr>
        }
      </table>
    }
  `
})
export class MesRandonnees implements OnInit {
  private api = inject(ApiService);
  protected classeStatut = classeStatut;

  protected randonnees = signal<RandonneeResume[]>([]);
  protected erreur = signal('');
  protected succes = signal('');

  ngOnInit() {
    this.charger();
  }

  charger() {
    this.api.mesRandonnees().subscribe({
      next: liste => this.randonnees.set(liste),
      error: e => this.erreur.set(messageErreur(e))
    });
  }

  annuler(r: RandonneeResume) {
    const motif = prompt(`Motif de l'annulation de « ${r.title} » :`);
    if (motif === null) return;
    this.erreur.set('');
    this.succes.set('');
    this.api.annulerRandonnee(r.hikeId, motif).subscribe({
      next: () => {
        this.succes.set('Randonnée annulée. Les personnes inscrites ont reçu un courriel.');
        this.charger();
      },
      error: e => this.erreur.set(messageErreur(e))
    });
  }
}
