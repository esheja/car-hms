import { Routes } from '@angular/router';
import { adminGarde, organisateurGarde, randonneurGarde } from './gardes';
import { Parcourir } from './pages/parcourir';
import { Details } from './pages/details';
import { Connexion } from './pages/connexion';
import { Enregistrement } from './pages/enregistrement';
import { MesInscriptions } from './pages/mes-inscriptions';
import { MonProfil } from './pages/profil';
import { CreerRandonnee } from './pages/creer-randonnee';
import { MesRandonnees } from './pages/mes-randonnees';
import { Admin } from './pages/admin';

export const routes: Routes = [
  { path: '', component: Parcourir },
  { path: 'randonnees/:id', component: Details },
  { path: 'connexion', component: Connexion },
  { path: 'enregistrement', component: Enregistrement },
  { path: 'mes-inscriptions', component: MesInscriptions, canActivate: [randonneurGarde] },
  { path: 'profil', component: MonProfil, canActivate: [randonneurGarde] },
  { path: 'creer', component: CreerRandonnee, canActivate: [organisateurGarde] },
  { path: 'mes-randonnees', component: MesRandonnees, canActivate: [organisateurGarde] },
  { path: 'admin', component: Admin, canActivate: [adminGarde] },
  { path: '**', redirectTo: '' }
];
