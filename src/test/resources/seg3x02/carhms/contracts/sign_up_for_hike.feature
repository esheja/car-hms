# language: fr
Fonctionnalité: S'inscrire à une randonnée
  Commande: signUpForHike(SignUpForHikeDto)
  Règles : adhésion active, difficulté au plus d'un niveau au-dessus du niveau du randonneur (H1, H2),
  une inscription active par randonnée (H27), pas de chevauchement (H28), l'organisateur ne s'inscrit pas (H11).
  Correspondance : débutant = facile, intermédiaire = modéré, avancé = difficile, expert = très difficile.

  Contexte:
    Soit un randonneur "ana@example.com" de niveau "intermédiaire" avec une adhésion "active"
    Et une randonnée ouverte "H1" de difficulté "modéré" avec 2 places restantes

  Scénario: Inscription confirmée
    Quand "ana@example.com" s'inscrit à "H1"
    Alors son inscription a le statut "confirmée" avec l'heure de l'inscription
    Et "H1" a 1 place restante
    Et un courriel de confirmation est envoyé à "ana@example.com"

  Scénario: La dernière place rend la randonnée complète
    Soit "H1" avec 1 place restante
    Quand "ana@example.com" s'inscrit à "H1"
    Alors "H1" a le statut "complète"
    Et le changement de statut est enregistré avec "ana@example.com" comme auteur

  Scénario: Inscription en liste d'attente à une randonnée complète (annexe A.2)
    Soit "H1" avec le statut "complète" et 1 personne déjà en liste d'attente
    Quand "ana@example.com" s'inscrit à "H1"
    Alors son inscription a le statut "en liste d'attente" en position 2
    Et le courriel envoyé indique la position 2

  Scénario: Inscription à une randonnée plus facile que son niveau (H2)
    Soit une randonnée ouverte "H2" de difficulté "facile"
    Quand "ana@example.com" s'inscrit à "H2"
    Alors son inscription a le statut "confirmée"

  Scénario: Inscription à une randonnée d'un niveau au-dessus (H2)
    Soit une randonnée ouverte "H3" de difficulté "difficile"
    Quand "ana@example.com" s'inscrit à "H3"
    Alors son inscription a le statut "confirmée"

  Scénario: Randonnée trop difficile (deux niveaux au-dessus) (H1, annexe A.1)
    Soit une randonnée ouverte "H4" de difficulté "très difficile"
    Quand "ana@example.com" s'inscrit à "H4"
    Alors l'inscription est refusée
    Et le système explique que la difficulté dépasse le niveau du randonneur plus un

  Scénario: Un expert peut s'inscrire à toutes les randonnées (H2)
    Soit un randonneur "eli@example.com" de niveau "expert" avec une adhésion "active"
    Et une randonnée ouverte "H5" de difficulté "facile"
    Quand "eli@example.com" s'inscrit à "H5"
    Alors son inscription a le statut "confirmée"

  Plan du scénario: Adhésion non active
    Soit "ana@example.com" avec une adhésion "<statut>"
    Quand "ana@example.com" s'inscrit à "H1"
    Alors l'inscription est refusée
    Et le système explique que l'adhésion doit être active

    Exemples:
      | statut    |
      | suspendue |
      | expirée   |

  Scénario: Randonnée fermée
    Soit "H1" avec le statut "fermée"
    Quand "ana@example.com" s'inscrit à "H1"
    Alors l'inscription est refusée

  Scénario: Déjà inscrit à cette randonnée (H27)
    Soit "ana@example.com" déjà inscrite à "H1" avec le statut "confirmée"
    Quand "ana@example.com" s'inscrit à "H1"
    Alors l'inscription est refusée
    Et il reste une seule inscription active

  Scénario: Une réinscription après annulation va à la fin de la liste d'attente (H27)
    Soit "ana@example.com" a annulé son inscription à "H1" complète avec 2 personnes en attente
    Quand "ana@example.com" s'inscrit de nouveau à "H1"
    Alors son inscription est "en liste d'attente" en position 3

  Scénario: Randonnée en même temps qu'une autre (H28)
    Soit "ana@example.com" inscrite à une randonnée de 9h à 12h le "2026-11-10"
    Et "H1" a lieu de 11h à 14h le "2026-11-10"
    Quand "ana@example.com" s'inscrit à "H1"
    Alors l'inscription est refusée
    Et le système explique le conflit d'horaire

  Scénario: L'organisateur ne peut pas s'inscrire à sa propre randonnée (H11)
    Soit "ana@example.com" l'organisateur de "H1"
    Quand "ana@example.com" s'inscrit à "H1"
    Alors l'inscription est refusée

  Scénario: Le courriel ne part pas mais l'inscription est enregistrée (H20)
    Soit le service de courriel indisponible
    Quand "ana@example.com" s'inscrit à "H1"
    Alors son inscription a le statut "confirmée"
    Et l'envoi du courriel est réessayé plus tard

  Scénario: Les échecs d'inscription ne modifient rien
    Soit une randonnée ouverte "H4" de difficulté "très difficile"
    Quand "ana@example.com" s'inscrit à "H4"
    Alors aucune inscription n'est créée pour "ana@example.com" à "H4"
