# language: fr
@ui
Fonctionnalité: Gestion des apprenants depuis l'interface web

  Contexte:
    Soit aucune donnée n'est enregistrée

  Scénario: Ajouter un apprenant depuis l'interface
    Soit je suis sur la page d'accueil
    Quand j'ajoute depuis l'interface l'apprenant "Sara Alaoui" avec l'email "sara@univ.ma"
    Alors l'apprenant "Sara Alaoui" apparaît dans la liste affichée

  Scénario: Afficher une erreur pour un email déjà utilisé
    Soit l'apprenant "Sara Alaoui" avec l'email "sara@univ.ma" existe
    Et je suis sur la page d'accueil
    Quand j'ajoute depuis l'interface l'apprenant "Autre Nom" avec l'email "sara@univ.ma"
    Alors le message affiché est "Cet email est déjà utilisé"

  Scénario: Afficher une erreur pour un nom vide
    Soit je suis sur la page d'accueil
    Quand j'ajoute depuis l'interface l'apprenant "" avec l'email "anonyme@univ.ma"
    Alors le message affiché est "Le nom est obligatoire"

  Scénario: Un apprenant ajouté reste affiché après rechargement
    Soit je suis sur la page d'accueil
    Quand j'ajoute depuis l'interface l'apprenant "Sara Alaoui" avec l'email "sara@univ.ma"
    Alors l'apprenant "Sara Alaoui" apparaît dans la liste affichée
    Quand je recharge la page
    Alors l'apprenant "Sara Alaoui" apparaît dans la liste affichée
