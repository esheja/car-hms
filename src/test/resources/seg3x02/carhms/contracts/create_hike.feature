# language: fr
Fonctionnalité: Créer une randonnée
  Commande: createHike(CreateHikeDto): String
  Un organisateur publie une randonnée en respectant les règles de sécurité du club.
  Correspondance : facile = débutant, modéré = intermédiaire, difficile = avancé, très difficile = expert (H1).

  Contexte:
    Soit un organisateur "oli@cairn.ca" avec une adhésion "active", une certification expirant le "2028-01-01" et le niveau d'organisateur "difficile"
    Et le sentier "Mont Sugar" de difficulté "difficile", ouvert "toute l'année", où la randonnée est permise
    Et la date et l'heure actuelles sont "2026-10-22 09:00"

  Scénario: Création réussie
    Quand "oli@cairn.ca" crée une randonnée sur "Mont Sugar" le "2026-11-20 09:00" avec la date limite "2026-11-13 09:00" et une capacité de 12
    Alors la randonnée existe avec un identifiant unique et le statut "ouverte"
    Et le changement de statut est enregistré avec "oli@cairn.ca" comme auteur
    Et la difficulté "difficile" est copiée du sentier (H25)
    Et la randonnée apparaît dans « Parcourir les randonnées »

  Scénario: La difficulté du sentier est figée à la création (H25)
    Soit la randonnée "H1" créée sur "Mont Sugar"
    Quand la CCN change la difficulté de "Mont Sugar" à "très difficile"
    Alors "H1" garde la difficulté "difficile"

  Scénario: Niveau d'organisateur égal à la difficulté (annexe A.1)
    Soit un sentier "Sentier des Pins" de difficulté "facile"
    Quand "oli@cairn.ca" crée une randonnée sur "Sentier des Pins"
    Alors la randonnée est créée

  Scénario: Niveau d'organisateur insuffisant (annexe A.1)
    Soit un sentier "Pic Blanc" de difficulté "très difficile"
    Quand "oli@cairn.ca" crée une randonnée sur "Pic Blanc"
    Alors la randonnée n'est pas créée
    Et le système indique que le niveau d'organisateur est insuffisant

  Scénario: Certification expirée avant la date de la randonnée (H16)
    Soit "oli@cairn.ca" avec une certification expirant le "2026-11-01"
    Quand "oli@cairn.ca" crée une randonnée sur "Mont Sugar" le "2026-11-20 09:00"
    Alors la randonnée n'est pas créée
    Et le système indique que la certification expire avant la randonnée

  Scénario: Adhésion suspendue (H29)
    Soit "oli@cairn.ca" avec une adhésion "suspendue"
    Quand "oli@cairn.ca" crée une randonnée sur "Mont Sugar"
    Alors la randonnée n'est pas créée

  Scénario: Sans certification de chef de randonnée
    Soit un randonneur "ana@example.com" sans certification
    Quand "ana@example.com" crée une randonnée sur "Mont Sugar"
    Alors la randonnée n'est pas créée

  Scénario: Sentier où la randonnée n'est pas permise (H17)
    Soit un sentier "Piste Cyclable" où la randonnée n'est pas permise
    Quand "oli@cairn.ca" crée une randonnée sur "Piste Cyclable"
    Alors la randonnée n'est pas créée

  Scénario: Sentier inconnu
    Quand "oli@cairn.ca" crée une randonnée sur un sentier qui n'existe pas
    Alors la randonnée n'est pas créée

  Plan du scénario: Date hors de la saison d'ouverture (H19)
    Soit un sentier "Ski Gatineau" de saison "hiver" ouvert du "2026-12-01" au "2027-03-31"
    Quand "oli@cairn.ca" crée une randonnée sur "Ski Gatineau" le "<date>"
    Alors la randonnée est "<résultat>"

    Exemples:
      | date             | résultat   |
      | 2026-11-20 09:00 | refusée    |
      | 2026-12-15 09:00 | créée      |
      | 2027-04-10 09:00 | refusée    |

  Scénario: Date limite plus de deux semaines avant la randonnée
    Quand "oli@cairn.ca" crée une randonnée le "2026-11-20 09:00" avec la date limite "2026-11-05 09:00"
    Alors la randonnée n'est pas créée
    Et le système indique que la date limite dépasse deux semaines

  Scénario: Date limite exactement deux semaines avant
    Quand "oli@cairn.ca" crée une randonnée le "2026-11-20 09:00" avec la date limite "2026-11-06 09:00"
    Alors la randonnée est créée

  Scénario: Date limite après le début de la randonnée (H7)
    Quand "oli@cairn.ca" crée une randonnée le "2026-11-20 09:00" avec la date limite "2026-11-21 09:00"
    Alors la randonnée n'est pas créée

  Scénario: Date limite dans le passé (H7)
    Quand "oli@cairn.ca" crée une randonnée le "2026-11-20 09:00" avec la date limite "2026-10-01 09:00"
    Alors la randonnée n'est pas créée

  Scénario: Randonnée en même temps qu'une autre dirigée par l'organisateur (H28)
    Soit "oli@cairn.ca" dirige une randonnée le "2026-11-20" de 9h à 12h
    Quand "oli@cairn.ca" crée une randonnée sur "Mont Sugar" le "2026-11-20 11:00" d'une durée de 120 minutes
    Alors la randonnée n'est pas créée
    Et le système indique le conflit d'horaire

  Scénario: Capacité invalide
    Quand "oli@cairn.ca" crée une randonnée avec une capacité de 0
    Alors la randonnée n'est pas créée

  Scénario: Champ obligatoire manquant
    Quand "oli@cairn.ca" crée une randonnée sans titre
    Alors la randonnée n'est pas créée
    Et le système indique la règle non respectée

  Scénario: Le site de la CCN est indisponible (H17)
    Soit le site de la CCN indisponible
    Quand "oli@cairn.ca" crée une randonnée sur "Mont Sugar" avec des valeurs valides
    Alors la randonnée est créée à partir de la dernière copie locale des sentiers

  Scénario: L'organisateur ne prend pas de place (H11)
    Quand "oli@cairn.ca" crée une randonnée avec une capacité de 12
    Alors la randonnée a 12 places restantes
    Et "oli@cairn.ca" n'a aucune inscription à cette randonnée
