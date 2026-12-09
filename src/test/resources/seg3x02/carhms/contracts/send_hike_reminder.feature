# language: fr
Fonctionnalité: Envoyer un rappel de randonnée
  Commande: sendHikeReminder(SendHikeReminderDto)
  Action automatique du planificateur, la veille de la randonnée (H5, H21, H31).

  Contexte:
    Soit une randonnée "H1" fermée, non annulée, qui commence dans 24 heures
    Et "ana@example.com" et "bob@example.com" avec des inscriptions "confirmées" à "H1"
    Et "cleo@example.com" avec une inscription "annulée" à "H1"

  Scénario: Rappel sans avertissement météo
    Soit le service météo prévoit du temps sec au point de départ
    Quand le planificateur envoie le rappel de "H1"
    Alors "ana@example.com" et "bob@example.com" reçoivent un courriel avec la date, l'heure, le sentier et le point de départ
    Et "cleo@example.com" ne reçoit rien
    Et le courriel ne contient aucun avertissement météo
    Et le rappel de "H1" est noté comme envoyé

  Plan du scénario: Rappel avec avertissement météo
    Soit le service météo prévoit "<prévision>" au point de départ
    Quand le planificateur envoie le rappel de "H1"
    Alors le courriel contient un avertissement météo

    Exemples:
      | prévision |
      | pluie     |
      | neige     |

  Scénario: Service météo indisponible
    Soit le service météo indisponible
    Quand le planificateur envoie le rappel de "H1"
    Alors le rappel est envoyé sans avertissement météo

  Scénario: Le rappel est envoyé une seule fois (H21)
    Soit le rappel de "H1" déjà envoyé
    Quand le planificateur envoie le rappel de "H1"
    Alors aucun courriel supplémentaire n'est envoyé

  Scénario: Randonnée créée moins de 24 heures à l'avance (H31)
    Soit une randonnée "H2" créée 10 heures avant son début, fermée à la date limite
    Quand le planificateur envoie le rappel de "H2"
    Alors le rappel est envoyé dès la fermeture des inscriptions

  Scénario: Randonnée annulée
    Soit "H1" avec le statut "annulée"
    Quand le planificateur envoie le rappel de "H1"
    Alors aucun courriel n'est envoyé

  Scénario: Le service de courriel est indisponible (H20)
    Soit le service de courriel indisponible
    Quand le planificateur envoie le rappel de "H1"
    Alors le rappel est noté comme à renvoyer plus tard
