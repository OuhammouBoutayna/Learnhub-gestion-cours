# language: fr
@api
Fonctionnalité: Gestion des cours, des inscriptions et de la progression

  Contexte:
    Soit aucune donnée n'est enregistrée
    Et la catégorie "DevOps" existe

  Scénario: Créer un cours dans une catégorie
    Quand je crée le cours "Docker pour débutants" dans la catégorie "DevOps"
    Alors la réponse a le code 201

  Scénario: Refuser un cours dans une catégorie inexistante
    Quand je crée le cours "Cours perdu" dans une catégorie inexistante
    Alors la réponse a le code 404
    Et le message d'erreur est "Catégorie introuvable"

  Scénario: Rechercher les cours par titre
    Soit le cours "Docker pour débutants" de la catégorie "DevOps" existe
    Et le cours "Kubernetes" de la catégorie "DevOps" existe
    Quand je recherche les cours dont le titre contient "docker"
    Alors la réponse a le code 200
    Et la réponse contient 1 cours

  Scénario: Inscrire un apprenant à un cours
    Soit l'apprenant "Sara Alaoui" avec l'email "sara@univ.ma" existe
    Et le cours "Kubernetes" de la catégorie "DevOps" existe
    Quand j'inscris l'apprenant "Sara Alaoui" au cours "Kubernetes"
    Alors la réponse a le code 201

  Scénario: Refuser une double inscription
    Soit l'apprenant "Sara Alaoui" avec l'email "sara@univ.ma" existe
    Et le cours "Kubernetes" de la catégorie "DevOps" existe
    Et l'apprenant "Sara Alaoui" est inscrit au cours "Kubernetes"
    Quand j'inscris l'apprenant "Sara Alaoui" au cours "Kubernetes"
    Alors la réponse a le code 409
    Et le message d'erreur est "L'apprenant est déjà inscrit à ce cours"

  Scénario: Terminer un cours
    Soit l'apprenant "Sara Alaoui" avec l'email "sara@univ.ma" existe
    Et le cours "Kubernetes" de la catégorie "DevOps" existe
    Et l'apprenant "Sara Alaoui" est inscrit au cours "Kubernetes"
    Quand je mets la progression de "Sara Alaoui" sur le cours "Kubernetes" à 100
    Alors le cours est marqué comme terminé

  Scénario: Refuser une progression supérieure à 100
    Soit l'apprenant "Sara Alaoui" avec l'email "sara@univ.ma" existe
    Et le cours "Kubernetes" de la catégorie "DevOps" existe
    Et l'apprenant "Sara Alaoui" est inscrit au cours "Kubernetes"
    Quand je mets la progression de "Sara Alaoui" sur le cours "Kubernetes" à 120
    Alors la réponse a le code 400
    Et le message d'erreur est "La progression doit être comprise entre 0 et 100"
