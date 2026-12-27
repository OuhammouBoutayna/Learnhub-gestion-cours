# language: fr
@smoke
Fonctionnalité: Vérification rapide de l'application déployée

  Scénario: Un apprenant ajouté depuis l'interface apparaît dans la liste
    Soit je suis sur la page d'accueil
    Quand j'ajoute depuis l'interface un apprenant avec un email unique
    Alors l'apprenant ajouté apparaît dans la liste affichée
