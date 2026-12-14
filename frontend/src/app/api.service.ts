import { HttpClient, HttpErrorResponse, HttpParams } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import {
  Horloge, ModificationAdmin, ModificationProfil, MonInscription, NouveauRandonneur, NouvelleRandonnee,
  Profil, RandonneeDetails, RandonneeResume, Rapport, ResultatPlanificateur, Sentier, Utilisateur
} from './modeles';

// Tous les appels au backend. Les adresses commencent par /api :
// en développement, le proxy d'Angular les envoie au backend (proxy.conf.json) ; dans Docker, c'est nginx.
@Injectable({ providedIn: 'root' })
export class ApiService {
  private http = inject(HttpClient);

  // ---------- Connexion ----------
  connexion(courriel: string, motDePasse: string) {
    return this.http.post<Utilisateur>('/api/auth/login', { courriel, motDePasse });
  }
  deconnexion() {
    return this.http.post('/api/auth/logout', {});
  }
  moi() {
    return this.http.get<Utilisateur>('/api/auth/moi');
  }

  // ---------- Randonnées ----------
  parcourir(sentier: string, date: string, difficulte: string, pourMoi: boolean) {
    let params = new HttpParams();
    if (sentier) params = params.set('sentier', sentier);
    if (date) params = params.set('date', date);
    if (difficulte) params = params.set('difficulte', difficulte);
    if (pourMoi) params = params.set('pourMoi', 'true');
    return this.http.get<RandonneeResume[]>('/api/randonnees', { params });
  }
  details(id: string) {
    return this.http.get<RandonneeDetails>(`/api/randonnees/${id}`);
  }
  creerRandonnee(randonnee: NouvelleRandonnee) {
    return this.http.post<{ id: string }>('/api/randonnees', randonnee);
  }
  sInscrire(id: string) {
    return this.http.post(`/api/randonnees/${id}/inscriptions`, {});
  }
  annulerRandonnee(id: string, motif: string) {
    return this.http.post(`/api/randonnees/${id}/annulation`, { motif });
  }

  // ---------- Inscriptions ----------
  annulerInscription(id: string) {
    return this.http.delete(`/api/inscriptions/${id}`);
  }

  // ---------- Randonneurs ----------
  enregistrer(randonneur: NouveauRandonneur) {
    return this.http.post('/api/randonneurs', randonneur);
  }
  profil() {
    return this.http.get<Profil>('/api/moi/profil');
  }
  modifierProfil(modification: ModificationProfil) {
    return this.http.put('/api/moi/profil', modification);
  }
  mesInscriptions() {
    return this.http.get<MonInscription[]>('/api/moi/inscriptions');
  }
  mesRandonnees() {
    return this.http.get<RandonneeResume[]>('/api/moi/randonnees');
  }
  sentiers() {
    return this.http.get<Sentier[]>('/api/sentiers');
  }

  // ---------- Administration ----------
  modifierRandonneur(courriel: string, modification: ModificationAdmin) {
    return this.http.put(`/api/admin/randonneurs/${encodeURIComponent(courriel)}`, modification);
  }
  rapport(sentierId: string, debut: string, fin: string) {
    const params = new HttpParams().set('sentierId', sentierId).set('debut', debut).set('fin', fin);
    return this.http.get<Rapport>('/api/admin/rapports', { params });
  }
  horloge() {
    return this.http.get<Horloge>('/api/admin/horloge');
  }
  avancerHorloge(heures: number) {
    return this.http.post<Horloge>('/api/admin/horloge/avancer', {}, { params: { heures } });
  }
  reinitialiserHorloge() {
    return this.http.post<Horloge>('/api/admin/horloge/reinitialiser', {});
  }
  executerPlanificateur() {
    return this.http.post<ResultatPlanificateur>('/api/admin/planificateur/executer', {});
  }
}

// Message à afficher pour une erreur du backend.
// Pour une règle du club (400), le backend envoie déjà un message clair en français.
export function messageErreur(e: HttpErrorResponse): string {
  if (e.error?.message) return e.error.message;
  if (e.status === 401) return 'Vous devez être connecté.';
  if (e.status === 403) return "Vous n'avez pas accès à cette fonction.";
  if (e.status === 0) return 'Le serveur ne répond pas.';
  return 'Une erreur est survenue.';
}
