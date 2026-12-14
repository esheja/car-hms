import { Injectable, computed, inject, signal } from '@angular/core';
import { Router } from '@angular/router';
import { firstValueFrom } from 'rxjs';
import { ApiService } from './api.service';
import { Utilisateur } from './modeles';

// Garde l'utilisateur connecté pour toute l'application.
@Injectable({ providedIn: 'root' })
export class AuthService {
  private api = inject(ApiService);
  private router = inject(Router);

  readonly utilisateur = signal<Utilisateur | null>(null);
  readonly organisateur = signal(false);

  readonly connecte = computed(() => this.utilisateur() !== null);
  readonly admin = computed(() => this.utilisateur()?.role === 'ADMINISTRATEUR');
  readonly randonneur = computed(() => this.utilisateur()?.role === 'RANDONNEUR');

  // Au démarrage : la session existe peut-être déjà (cookie)
  async charger() {
    try {
      this.utilisateur.set(await firstValueFrom(this.api.moi()));
      await this.chargerOrganisateur();
    } catch {
      this.utilisateur.set(null);
    }
  }

  async connexion(courriel: string, motDePasse: string) {
    this.utilisateur.set(await firstValueFrom(this.api.connexion(courriel, motDePasse)));
    await this.chargerOrganisateur();
  }

  async deconnexion() {
    try {
      await firstValueFrom(this.api.deconnexion());
    } finally {
      this.utilisateur.set(null);
      this.organisateur.set(false);
      this.router.navigateByUrl('/connexion');
    }
  }

  // Organisateur n'est pas un rôle : on le lit dans le profil (certification)
  private async chargerOrganisateur() {
    if (!this.randonneur()) {
      this.organisateur.set(false);
      return;
    }
    const profil = await firstValueFrom(this.api.profil());
    this.organisateur.set(profil.organizer);
  }
}
