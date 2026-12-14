import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';
import { AuthService } from './auth.service';

// Pages qui demandent d'être connecté
export const connecteGarde: CanActivateFn = () => {
  const auth = inject(AuthService);
  return auth.connecte() ? true : inject(Router).parseUrl('/connexion');
};

// Pages des randonneurs (pas l'administrateur, qui n'a pas de profil de randonneur)
export const randonneurGarde: CanActivateFn = () => {
  const auth = inject(AuthService);
  return auth.randonneur() ? true : inject(Router).parseUrl('/connexion');
};

// Pages des organisateurs (randonneur certifié)
export const organisateurGarde: CanActivateFn = () => {
  const auth = inject(AuthService);
  return auth.organisateur() ? true : inject(Router).parseUrl('/');
};

// Page d'administration
export const adminGarde: CanActivateFn = () => {
  const auth = inject(AuthService);
  return auth.admin() ? true : inject(Router).parseUrl('/');
};
