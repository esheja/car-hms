// Types des données échangées avec le backend (voir docs/api.md).

export interface Utilisateur {
  courriel: string;
  role: 'RANDONNEUR' | 'ADMINISTRATEUR';
}

export interface RandonneeResume {
  hikeId: string;
  title: string;
  trailName: string;
  startDateTime: string;
  difficulty: string;
  organizerName: string;
  remainingPlaces: number;
  waitlistOnly: boolean;
  status: string;
}

export interface RandonneeDetails {
  hikeId: string;
  title: string;
  description: string;
  trailId: string;
  trailName: string;
  startDateTime: string;
  expectedDurationMinutes: number;
  registrationDeadline: string;
  capacity: number;
  remainingPlaces: number;
  difficulty: string;
  organizerName: string;
  status: string;
}

export interface NouvelleRandonnee {
  titre: string;
  description: string;
  sentierId: string;
  debut: string;
  dureeMinutes: number;
  dateLimite: string;
  capacite: number;
}

export interface Sentier {
  trailId: string;
  name: string;
  difficulty: string;
  season: string;
  startLatitude: number;
  startLongitude: number;
}

export interface MonInscription {
  registrationId: string;
  hikeId: string;
  hikeTitle: string;
  startDateTime: string;
  status: string;
  waitlistPosition: number | null;
  hikeStatus: string;
}

export interface Profil {
  email: string;
  fullName: string;
  phone: string;
  address: string;
  emergencyContactName: string;
  emergencyContactPhone: string;
  skillLevel: string;
  membershipStatus: string;
  organizer: boolean;
  organizerLevel: string | null;
  certificationExpiry: string | null;
}

export interface ContactUrgence {
  name: string;
  phone: string;
}

export interface NouveauRandonneur {
  invitationCode: string;
  email: string;
  password: string;
  fullName: string;
  phone: string;
  address: string;
  birthDate: string;
  emergencyContact: ContactUrgence;
  skillLevel: string;
  waiverAccepted: boolean;
  legalGuardianName: string | null;
}

export interface ModificationProfil {
  nouveauCourriel?: string | null;
  nouveauMotDePasse?: string | null;
  telephone?: string | null;
  adresse?: string | null;
  contactUrgence?: ContactUrgence | null;
}

export interface Certification {
  certificateNumber: string;
  issueDate: string;
  expiryDate: string;
}

export interface ModificationAdmin {
  adhesion?: string | null;
  niveau?: string | null;
  certification?: Certification | null;
  niveauOrganisateur?: string | null;
}

export interface Rapport {
  trailId: string;
  trailName: string;
  startDate: string;
  endDate: string;
  hikesHeld: number;
  participants: number;
  hikesCancelled: number;
}

export interface Horloge {
  maintenant: string;
  decalageHeures: number;
}

export interface ResultatPlanificateur {
  fermees: number;
  rappels: number;
  terminees: number;
}

// Listes de choix (mêmes mots que le backend)
export const DIFFICULTES = ['facile', 'modéré', 'difficile', 'très difficile'];
export const NIVEAUX = ['débutant', 'intermédiaire', 'avancé', 'expert'];
export const ADHESIONS = ['active', 'expirée', 'suspendue'];

// Classe CSS de l'étiquette de couleur pour un statut
export function classeStatut(statut: string): string {
  switch (statut) {
    case 'ouverte': return 'etiquette ouverte';
    case 'complète': return 'etiquette complete';
    case 'annulée': return 'etiquette annulee';
    case 'confirmée': return 'etiquette confirmee';
    case "en liste d'attente": return 'etiquette attente';
    default: return 'etiquette';
  }
}
