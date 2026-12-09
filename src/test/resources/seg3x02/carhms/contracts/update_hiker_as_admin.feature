# language: fr
Fonctionnalité: Mettre à jour un randonneur (administrateur)
  Commande: updateHikerAsAdmin(UpdateHikerAsAdminDto)
  Seul un administrateur peut changer le niveau, l'adhésion et la certification (H24, H12).

  Contexte:
    Soit un administrateur "admin@cairn.ca"
    Et un randonneur "ana@example.com" de niveau "intermédiaire" avec une adhésion "active"

  Scénario: Changement du niveau d'habileté (H24)
    Quand l'administrateur fixe le niveau d'"ana@example.com" à "avancé"
    Alors son niveau d'habileté est "avancé"

  Plan du scénario: Changement du statut d'adhésion
    Quand l'administrateur fixe l'adhésion d'"ana@example.com" à "<statut>"
    Alors son adhésion est "<statut>"
    Et ses inscriptions existantes ne sont pas annulées automatiquement (H15)

    Exemples:
      | statut    |
      | suspendue |
      | expirée   |
      | active    |

  Scénario: Enregistrer une certification et faire d'un randonneur un organisateur
    Quand l'administrateur enregistre pour "ana@example.com" la certification "CERT-77" délivrée le "2026-01-01" expirant le "2028-01-01" avec le niveau d'organisateur "difficile"
    Alors "ana@example.com" est un organisateur de randonnée
    Et son niveau d'organisateur est "difficile"

  Scénario: Date d'expiration avant la date de délivrance
    Quand l'administrateur enregistre une certification délivrée le "2026-01-01" expirant le "2025-01-01"
    Alors rien n'est modifié
    Et le système explique le problème de dates

  Scénario: Un non-administrateur ne peut pas utiliser cette commande
    Quand "ana@example.com" exécute la commande d'administration sur elle-même
    Alors la commande est refusée
    Et son niveau d'habileté reste "intermédiaire"

  Scénario: Randonneur inconnu
    Quand l'administrateur modifie le randonneur "inconnu@example.com"
    Alors la commande est refusée
