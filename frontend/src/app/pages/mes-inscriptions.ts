import { Component, OnInit, inject, signal } from '@angular/core';
import { DatePipe } from '@angular/common';
import { RouterLink } from '@angular/router';
import { ApiService, messageErreur } from '../api.service';
import { MonInscription, classeStatut } from '../modeles';

// Mes inscriptions, avec le cas d'utilisation Annuler une inscription.
@Component({
  selector: 'app-mes-inscriptions',
  imports: [RouterLink, DatePipe],
  template: `
    <h1>Mes inscriptions</h1>

    @if (erreur()) { <p class="erreur">{{ erreur() }}</p> }
    @if (succes()) { <p class="succes">{{ succes() }}</p> }

    @if (inscriptions().length === 0) {
      <p>Vous n'êtes inscrit à aucune randonnée. <a routerLink="/">Voir les randonnées</a></p>
    } @else {
      <table>
        <tr><th>Randonnée</th><th>Date</th><th>Mon inscription</th><th>Statut de la randonnée</th><th></th></tr>
        @for (i of inscriptions(); track i.registrationId) {
          <tr>
            <td><a [routerLink]="['/randonnees', i.hikeId]">{{ i.hikeTitle }}</a></td>
            <td>{{ i.startDateTime | date: 'yyyy-MM-dd HH:mm' }}</td>
            <td>
              <span [class]="classeStatut(i.status)">{{ i.status }}</span>
              @if (i.waitlistPosition) { (position {{ i.waitlistPosition }}) }
            </td>
            <td><span [class]="classeStatut(i.hikeStatus)">{{ i.hikeStatus }}</span></td>
            <td><button type="button" class="danger" (click)="annuler(i)">Annuler</button></td>
          </tr>
        }
      </table>
    }
  `
})
export class MesInscriptions implements OnInit {
  private api = inject(ApiService);
  protected classeStatut = classeStatut;

  protected inscriptions = signal<MonInscription[]>([]);
  protected erreur = signal('');
  protected succes = signal('');

  ngOnInit() {
    this.charger();
  }

  charger() {
    this.api.mesInscriptions().subscribe({
      next: liste => this.inscriptions.set(liste),
      error: e => this.erreur.set(messageErreur(e))
    });
  }

  annuler(i: MonInscription) {
    if (!confirm(`Annuler votre inscription à « ${i.hikeTitle} » ?`)) return;
    this.erreur.set('');
    this.succes.set('');
    this.api.annulerInscription(i.registrationId).subscribe({
      next: () => {
        this.succes.set('Inscription annulée.');
        this.charger();
      },
      error: e => this.erreur.set(messageErreur(e))
    });
  }
}
