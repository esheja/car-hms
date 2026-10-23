# language: fr
Fonctionnalité: Terminer une randonnée
  Commande: completeHike(CompleteHikeDto)
  Passage de « fermée » à « terminée » par le planificateur, auteur « Système » (H4, H5, annexe A.3).

  Scénario: Une randonnée fermée dont la date est passée devient terminée
    Soit une randonnée "H1" avec le statut "fermée" dont la date est passée
    Quand le planificateur termine "H1"
    Alors "H1" a le statut "terminée"
    Et le changement de statut est enregistré avec "Système" comme auteur

  Scénario: La date n'est pas encore passée
    Soit une randonnée "H2" avec le statut "fermée" dont la date est dans le futur
    Quand le planificateur tente de terminer "H2"
    Alors "H2" garde le statut "fermée"

  Scénario: Une randonnée annulée ne devient jamais terminée
    Soit une randonnée "H3" avec le statut "annulée" dont la date est passée
    Quand le planificateur tente de terminer "H3"
    Alors "H3" garde le statut "annulée"

  Scénario: Une randonnée terminée est comptée par le rapport d'utilisation
    Soit une randonnée "H1" terminée sur le sentier "Sentier des Pins"
    Alors le rapport de ce sentier compte "H1" comme une randonnée tenue
