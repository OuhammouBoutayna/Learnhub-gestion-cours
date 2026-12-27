# Backlog LearnHub

Chaque histoire utilisateur correspond à une branche `feature/LH-<numéro>-...` et à une Pull Request.

| ID | Histoire utilisateur | Critères d'acceptation | Priorité |
|---|---|---|---|
| LH-1 | En tant qu'administrateur, je veux créer, modifier, consulter et supprimer une catégorie. | Nom obligatoire et unique (409 sinon) ; suppression refusée si la catégorie contient des cours. | Haute |
| LH-2 | En tant qu'administrateur, je veux gérer les cours d'une catégorie. | Titre obligatoire ; catégorie existante (404 sinon) ; CRUD complet. | Haute |
| LH-3 | En tant qu'utilisateur, je veux rechercher les cours par titre ou par catégorie. | `GET /api/cours?titre=…&categorieId=…`, sans tenir compte des majuscules. | Haute |
| LH-4 | En tant qu'administrateur, je veux gérer les apprenants. | Nom obligatoire ; email valide et unique (400 / 409) ; recherche par nom. | Haute |
| LH-5 | En tant qu'apprenant, je veux m'inscrire à un cours. | Apprenant et cours existants (404) ; pas de double inscription (409). | Haute |
| LH-6 | En tant qu'apprenant, je veux suivre ma progression. | Progression de 0 à 100 (400 sinon) ; le cours est terminé à 100 %. | Moyenne |
| LH-7 | En tant que développeur, je veux une API documentée. | Swagger UI sur `/swagger-ui.html`, description sur `/v3/api-docs`. | Moyenne |
| LH-8 | En tant qu'équipe, je veux que chaque modification soit testée automatiquement. | Pipeline vert obligatoire avant fusion (protection de branche). | Haute |
| LH-9 | En tant qu'équipe, je veux lancer l'application avec Docker Compose. | `docker compose up --build` ; données conservées après redémarrage. | Haute |
| LH-10 | En tant qu'équipe, je veux déployer sur Kubernetes. | Pods prêts, persistance testée, mise à l'échelle, rolling update, rollback. | Haute |

## Diagramme de données

```mermaid
erDiagram
    CATEGORIE ||--o{ COURS : contient
    COURS ||--o{ INSCRIPTION : reçoit
    APPRENANT ||--o{ INSCRIPTION : possède
    CATEGORIE { Long id  String nom }
    COURS { Long id  String titre  String description }
    APPRENANT { Long id  String nom  String email }
    INSCRIPTION { Long id  int progression  LocalDate dateInscription }
```

Contraintes : `categories.nom` unique, `apprenants.email` unique, couple (`apprenant_id`, `cours_id`) unique dans `inscriptions`.
