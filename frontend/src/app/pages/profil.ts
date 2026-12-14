import { Component, OnInit, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ApiService, messageErreur } from '../api.service';
import { AuthService } from '../auth.service';
import { Profil } from '../modeles';

// Mon profil, avec le cas d'utilisation Mettre à jour un randonneur (par lui-même).
// Le niveau d'habileté est affiché mais ne peut pas être changé ici (H24).
@Component({
  selector: 'app-profil',
  imports: [FormsModule],
  template: `
    <h1>Mon profil</h1>

    @if (profil(); as p) {
      <div class="boite">
        <p><b>Nom :</b> {{ p.fullName }}</p>
        <p><b>Courriel :</b> {{ p.email }}</p>
        <p><b>Niveau d'habileté :</b> {{ p.skillLevel }}</p>
        <p><b>Adhésion :</b> {{ p.membershipStatus }}</p>
        @if (p.organizer) {
          <p><b>Organisateur :</b> niveau {{ p.organizerLevel }}, certification valide jusqu'au {{ p.certificationExpiry }}</p>
        }
      </div>
    }

    <h2>Modifier mes informations</h2>
    <form class="boite" (ngSubmit)="enregistrer()">
      <label>Téléphone <input name="telephone" [(ngModel)]="telephone"></label>
      <label>Adresse <input name="adresse" [(ngModel)]="adresse"></label>
      <label>Contact d'urgence (nom) <input name="contactNom" [(ngModel)]="contactNom"></label>
      <label>Contact d'urgence (téléphone) <input name="contactTel" [(ngModel)]="contactTelephone"></label>
      <label>Nouveau courriel (laisser vide pour ne pas changer)
        <input name="courriel" type="email" [(ngModel)]="nouveauCourriel">
      </label>
      <label>Nouveau mot de passe (laisser vide pour ne pas changer)
        <input name="mdp" type="password" [(ngModel)]="nouveauMotDePasse">
      </label>
      @if (erreur()) { <p class="erreur">{{ erreur() }}</p> }
      @if (succes()) { <p class="succes">{{ succes() }}</p> }
      <button type="submit">Enregistrer</button>
    </form>
  `
})
export class MonProfil implements OnInit {
  private api = inject(ApiService);
  private auth = inject(AuthService);

  protected profil = signal<Profil | null>(null);
  protected telephone = '';
  protected adresse = '';
  protected contactNom = '';
  protected contactTelephone = '';
  protected nouveauCourriel = '';
  protected nouveauMotDePasse = '';

  protected erreur = signal('');
  protected succes = signal('');

  ngOnInit() {
    this.charger();
  }

  charger() {
    this.api.profil().subscribe({
      next: p => {
        this.profil.set(p);
        this.telephone = p.phone;
        this.adresse = p.address;
        this.contactNom = p.emergencyContactName;
        this.contactTelephone = p.emergencyContactPhone;
      },
      error: e => this.erreur.set(messageErreur(e))
    });
  }

  enregistrer() {
    this.erreur.set('');
    this.succes.set('');
    const courrielChange = this.nouveauCourriel.trim() !== '';
    this.api.modifierProfil({
      telephone: this.telephone,
      adresse: this.adresse,
      contactUrgence: { name: this.contactNom, phone: this.contactTelephone },
      nouveauCourriel: courrielChange ? this.nouveauCourriel.trim() : null,
      nouveauMotDePasse: this.nouveauMotDePasse || null
    }).subscribe({
      next: () => {
        if (courrielChange) {
          // Le courriel sert à se connecter : il faut se reconnecter avec le nouveau
          alert('Votre courriel a changé. Connectez-vous avec le nouveau courriel.');
          this.auth.deconnexion();
          return;
        }
        this.nouveauMotDePasse = '';
        this.succes.set('Profil mis à jour.');
        this.charger();
      },
      error: e => this.erreur.set(messageErreur(e))
    });
  }
}
