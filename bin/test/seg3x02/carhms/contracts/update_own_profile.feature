# language: fr
Fonctionnalité: Mettre à jour son propre profil (randonneur)
  Commande: updateOwnProfile(UpdateOwnProfileDto)
  Le DTO ne contient pas le niveau d'habileté (H24, annexe A.5).

  Contexte:
    Soit un randonneur "ana@example.com" de niveau "intermédiaire"

  Scénario: Modification des coordonnées et du contact d'urgence
    Quand "ana@example.com" change son téléphone et son contact d'urgence
    Alors le profil d'"ana@example.com" contient les nouvelles valeurs

  Scénario: Changement de courriel
    Quand "ana@example.com" change son courriel pour "ana2@example.com"
    Alors le randonneur est identifié par "ana2@example.com"

  Scénario: Changement de mot de passe
    Quand "ana@example.com" change son mot de passe
    Alors elle peut se connecter avec le nouveau mot de passe seulement

  Scénario: Un randonneur ne peut pas modifier son niveau d'habileté (annexe A.5)
    Quand "ana@example.com" tente de fixer son niveau à "expert"
    Alors la modification est refusée
    Et son niveau d'habileté reste "intermédiaire"

  Scénario: Un randonneur ne peut pas modifier son adhésion ni sa certification
    Quand "ana@example.com" tente de modifier son statut d'adhésion ou sa certification
    Alors la modification est refusée

  Scénario: Courriel déjà utilisé
    Soit un autre randonneur "bob@example.com"
    Quand "ana@example.com" change son courriel pour "bob@example.com"
    Alors rien n'est modifié
    Et le système explique que le courriel est déjà utilisé

  Scénario: Information invalide
    Quand "ana@example.com" change son téléphone pour une valeur invalide
    Alors rien n'est modifié

  Scénario: Modifier le profil d'un autre randonneur
    Soit un autre randonneur "bob@example.com"
    Quand "ana@example.com" tente de modifier le profil de "bob@example.com"
    Alors la modification est refusée
