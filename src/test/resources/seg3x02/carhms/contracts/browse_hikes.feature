# language: fr
Fonctionnalité: Parcourir les randonnées
  Commande: browseHikes(BrowseHikesQueryDto): List<HikeSummaryDto>
  Un visiteur ou un utilisateur enregistré consulte les randonnées ouvertes et complètes (H32).

  Contexte:
    Soit le sentier "Sentier des Pins" de difficulté "facile"
    Et le sentier "Mont Sugar" de difficulté "difficile"
    Et une randonnée ouverte "Balade A" sur "Sentier des Pins" le "2026-11-10" avec 5 places restantes
    Et une randonnée complète "Balade B" sur "Mont Sugar" le "2026-11-12"
    Et une randonnée annulée "Balade C" sur "Sentier des Pins" le "2026-11-11"

  Scénario: Un visiteur liste les randonnées triées par date
    Quand un visiteur parcourt les randonnées sans critère
    Alors la liste contient "Balade A" puis "Balade B"
    Et la liste ne contient pas "Balade C"

  Scénario: Les randonnées complètes sont affichées avec la mention liste d'attente (annexe A.2)
    Quand un visiteur parcourt les randonnées sans critère
    Alors "Balade B" est marquée "liste d'attente"
    Et "Balade A" affiche 5 places restantes

  Scénario: Recherche par nom de sentier
    Quand un visiteur parcourt les randonnées du sentier "Mont Sugar"
    Alors la liste contient seulement "Balade B"

  Scénario: Recherche par date
    Quand un visiteur parcourt les randonnées du "2026-11-10"
    Alors la liste contient seulement "Balade A"

  Scénario: Recherche par difficulté
    Quand un visiteur parcourt les randonnées de difficulté "difficile"
    Alors la liste contient seulement "Balade B"

  Scénario: Aucune randonnée ne correspond
    Quand un visiteur parcourt les randonnées du "2027-01-01"
    Alors la liste est vide et un message est affiché

  Scénario: Le nom de l'organisateur est affiché mais pas ses coordonnées (H30)
    Quand un visiteur parcourt les randonnées sans critère
    Alors chaque randonnée affiche le nom de son organisateur
    Et aucun courriel, téléphone ou adresse d'organisateur n'est affiché

  Scénario: Le filtre "Pour moi" d'un randonneur intermédiaire (H3, H2)
    Soit un randonneur connecté de niveau "intermédiaire" avec une adhésion active
    Quand il parcourt les randonnées avec le filtre "Pour moi"
    Alors la liste contient "Balade A" et "Balade B"

  Scénario: Le filtre "Pour moi" d'un randonneur débutant exclut les randonnées trop difficiles
    Soit un randonneur connecté de niveau "débutant" avec une adhésion active
    Quand il parcourt les randonnées avec le filtre "Pour moi"
    Alors la liste contient seulement "Balade A"
