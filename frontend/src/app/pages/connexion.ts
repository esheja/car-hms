import { Component, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { AuthService } from '../auth.service';

// Cas d'utilisation Connexion.
@Component({
  selector: 'app-connexion',
  imports: [FormsModule, RouterLink],
  template: `
    <h1>Connexion</h1>
    <form class="boite" (ngSubmit)="connexion()">
      <label>Courriel
        <input name="courriel" type="email" [(ngModel)]="courriel" required>
      </label>
      <label>Mot de passe
        <input name="motDePasse" type="password" [(ngModel)]="motDePasse" required>
      </label>
      @if (erreur()) { <p class="erreur">{{ erreur() }}</p> }
      <button type="submit">Se connecter</button>
    </form>
    <p>Pas encore de compte ? <a routerLink="/enregistrement">S'enregistrer avec un code d'invitation</a></p>
  `
})
export class Connexion {
  private auth = inject(AuthService);
  private router = inject(Router);

  protected courriel = '';
  protected motDePasse = '';
  protected erreur = signal('');

  async connexion() {
    this.erreur.set('');
    try {
      await this.auth.connexion(this.courriel, this.motDePasse);
      this.router.navigateByUrl(this.auth.admin() ? '/admin' : '/');
    } catch {
      this.erreur.set('Courriel ou mot de passe incorrect.');
    }
  }
}
