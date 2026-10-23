# language: fr
Fonctionnalité: Enregistrer un randonneur
  Commande: registerHiker(RegisterHikerDto)
  Un membre du club avec un code d'invitation valide crée son compte de randonneur.

  Contexte:
    Soit le code d'invitation "ABC123" valide et jamais utilisé
    Et aucun compte avec le courriel "ana@example.com"

  Scénario: Enregistrement réussi d'un adulte
    Quand le visiteur s'enregistre avec le code "ABC123", le courriel "ana@example.com", né le "1990-05-01", au niveau "intermédiaire", et accepte la décharge
    Alors le randonneur "ana@example.com" existe avec une adhésion "active"
    Et son niveau d'habileté est "intermédiaire"
    Et le code "ABC123" est marqué comme utilisé
    Et le randonneur peut se connecter

  Scénario: Enregistrement d'un mineur avec décharge acceptée par un tuteur (H14)
    Quand le visiteur né le "2012-03-15" s'enregistre avec le code "ABC123" et la décharge acceptée par le tuteur "Paul Martin"
    Alors le randonneur existe avec une adhésion "active"
    Et le nom du tuteur "Paul Martin" et la date d'acceptation sont enregistrés

  Scénario: Un mineur sans tuteur est refusé
    Quand le visiteur né le "2012-03-15" s'enregistre avec le code "ABC123" sans nom de tuteur
    Alors aucun compte n'est créé
    Et le système indique que le nom du tuteur légal est requis

  Scénario: Code d'invitation invalide
    Quand le visiteur s'enregistre avec le code "ZZZ999"
    Alors aucun compte n'est créé
    Et le système indique que le code est invalide

  Scénario: Code d'invitation déjà utilisé (H13)
    Soit le code "ABC123" déjà utilisé par un autre randonneur
    Quand le visiteur s'enregistre avec le code "ABC123"
    Alors aucun compte n'est créé
    Et le système indique que le code est déjà utilisé

  Scénario: Courriel déjà utilisé
    Soit un randonneur existant avec le courriel "ana@example.com"
    Quand le visiteur s'enregistre avec le code "ABC123" et le courriel "ana@example.com"
    Alors aucun compte n'est créé
    Et le code "ABC123" reste non utilisé

  Scénario: Décharge refusée
    Quand le visiteur s'enregistre avec le code "ABC123" mais refuse la décharge
    Alors aucun compte n'est créé

  Scénario: Information obligatoire manquante
    Quand le visiteur s'enregistre avec le code "ABC123" sans numéro de téléphone
    Alors aucun compte n'est créé
    Et le système indique l'information manquante
