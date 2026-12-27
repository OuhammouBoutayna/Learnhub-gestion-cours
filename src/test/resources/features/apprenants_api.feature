# language: fr
@api
Fonctionnalité: Gestion des apprenants via l'API

  Contexte:
    Soit aucune donnée n'est enregistrée

  Scénario: Ajouter un apprenant
    Quand j'ajoute l'apprenant "Sara Alaoui" avec l'email "sara@univ.ma"
    Alors la réponse a le code 201
    Et la liste contient 1 apprenant

  Scénario: Refuser un email déjà utilisé
    Soit l'apprenant "Sara Alaoui" avec l'email "sara@univ.ma" existe
    Quand j'ajoute l'apprenant "Autre Nom" avec l'email "sara@univ.ma"
    Alors la réponse a le code 409
    Et le message d'erreur est "Cet email est déjà utilisé"

  Scénario: Refuser un apprenant sans nom
    Quand j'ajoute l'apprenant "" avec l'email "anonyme@univ.ma"
    Alors l'ajout est refusé
    Et le message d'erreur est "Le nom est obligatoire"

  Plan du Scénario: Refuser un email invalide
    Quand j'ajoute l'apprenant "Karim" avec l'email "<email>"
    Alors l'ajout est refusé

    Exemples:
      | email        |
      | pas-un-email |
      | karim@       |

  Scénario: Supprimer un apprenant
    Soit l'apprenant "Sara Alaoui" avec l'email "sara@univ.ma" existe
    Quand je supprime l'apprenant d'email "sara@univ.ma"
    Alors la réponse a le code 204
    Et la liste contient 0 apprenant
