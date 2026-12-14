import { Component, OnInit, inject, signal } from '@angular/core';
import { DatePipe } from '@angular/common';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { ApiService, messageErreur } from '../api.service';
import { AuthService } from '../auth.service';
import { RandonneeDetails, classeStatut } from '../modeles';

// Détails d'une randonnée et bouton « S'inscrire ».
@Component({
  selector: 'app-details',
  imports: [RouterLink, DatePipe],
  template: `
    <p><a routerLink="/">← Retour aux randonnées</a></p>

    @if (erreur()) { <p class="erreur">{{ erreur() }}</p> }
    @if (succes()) { <p class="succes">{{ succes() }}</p> }

    @if (randonnee(); as r) {
      <h1>{{ r.title }}</h1>
      <div class="boite">
        <p>{{ r.description }}</p>
        <p><b>Sentier :</b> {{ r.trailName }} ({{ r.difficulty }})</p>
        <p><b>Début :</b> {{ r.startDateTime | date: 'yyyy-MM-dd HH:mm' }}, durée prévue {{ r.expectedDurationMinutes }} minutes</p>
        <p><b>Date limite d'inscription :</b> {{ r.registrationDeadline | date: 'yyyy-MM-dd HH:mm' }}</p>
        <p><b>Organisateur :</b> {{ r.organizerName }}</p>
        <p><b>Places restantes :</b> {{ r.remainingPlaces }} sur {{ r.capacity }}
          <span [class]="classeStatut(r.status)">{{ r.status }}</span></p>
      </div>

      @if (auth.randonneur()) {
        <button type="button" (click)="sInscrire(r.hikeId)">
          {{ r.remainingPlaces > 0 ? "S'inscrire" : "S'inscrire sur la liste d'attente" }}
        </button>
      } @else if (!auth.connecte()) {
        <p><a routerLink="/connexion">Connectez-vous</a> pour vous inscrire.</p>
      }
    }
  `
})
export class Details implements OnInit {
  private api = inject(ApiService);
  private route = inject(ActivatedRoute);
  protected auth = inject(AuthService);
  protected classeStatut = classeStatut;

  protected randonnee = signal<RandonneeDetails | null>(null);
  protected erreur = signal('');
  protected succes = signal('');

  ngOnInit() {
    this.charger();
  }

  charger() {
    const id = this.route.snapshot.paramMap.get('id')!;
    this.api.details(id).subscribe({
      next: r => this.randonnee.set(r),
      error: e => this.erreur.set(messageErreur(e))
    });
  }

  sInscrire(id: string) {
    this.erreur.set('');
    this.succes.set('');
    this.api.sInscrire(id).subscribe({
      next: () => {
        this.succes.set('Inscription enregistrée. Un courriel de confirmation vous a été envoyé.');
        this.charger();
      },
      error: e => this.erreur.set(messageErreur(e))
    });
  }
}
