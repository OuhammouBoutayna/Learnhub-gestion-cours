# LearnHub – Gestion des cours, des inscriptions et suivi des apprenants


![CI](https://github.com/OuhammouBoutayna/learnhub-gestion-cours/actions/workflows/ci.yml/badge.svg)

Projet de synthèse DevOps (Ateliers 1 à 7) : une API Spring Boot qui gère des **catégories**, des **cours**, des **apprenants** et leurs **inscriptions** (avec suivi de la progression), une page web simple, des tests automatisés à tous les niveaux, une image Docker, Docker Compose, Kubernetes (Minikube) et une chaîne CI/CD GitHub Actions complète.

## Fonctionnalités

- Gérer les cours et leurs catégories (CRUD).
- Gérer les apprenants (CRUD, email unique).
- Inscrire des apprenants aux cours (pas de double inscription).
- Suivre la progression (0 à 100 %, un cours est terminé à 100 %).
- Rechercher les cours par titre ou catégorie, les apprenants par nom.
- Valider les données et renvoyer des erreurs HTTP claires (400, 404, 409).

## Modèle de données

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

## API REST

| Méthode | Chemin | Rôle |
|---|---|---|
| GET / POST | `/api/categories` | Lister / créer une catégorie |
| GET / PUT / DELETE | `/api/categories/{id}` | Consulter / modifier / supprimer |
| GET | `/api/cours?titre=docker&categorieId=1` | Lister et rechercher les cours |
| POST | `/api/cours` | Créer un cours `{"titre", "description", "categorieId"}` |
| GET / PUT / DELETE | `/api/cours/{id}` | Consulter / modifier / supprimer |
| GET | `/api/apprenants?nom=sara` | Lister et rechercher les apprenants |
| POST | `/api/apprenants` | Créer un apprenant `{"nom", "email"}` |
| GET / PUT / DELETE | `/api/apprenants/{id}` | Consulter / modifier / supprimer |
| GET | `/api/inscriptions?apprenantId=1` | Suivre les inscriptions d'un apprenant |
| POST | `/api/inscriptions` | Inscrire `{"apprenantId", "coursId"}` |
| PUT | `/api/inscriptions/{id}/progression` | Mettre à jour `{"progression": 80}` |
| DELETE | `/api/inscriptions/{id}` | Désinscrire |
| GET | `/actuator/health` | État de santé (liveness, readiness) |

Codes d'erreur : **400** données invalides, **404** ressource introuvable, **409** conflit (email déjà utilisé, double inscription, suppression d'une donnée utilisée). Chaque erreur renvoie `{"message": "..."}`.

## Prérequis

JDK 21, Docker Desktop, Node.js 22 (tests JavaScript), Google Chrome (tests Selenium), kubectl et Minikube.

## Lancer les tests

```bash
./mvnw test                                   # Windows : .\mvnw.cmd test
./mvnw test -Dtest='!RunCucumberTest'         # JUnit seulement
./mvnw test -Dtest=RunCucumberTest            # Cucumber (API + interface)
./mvnw test "-Dcucumber.filter.tags=@api"     # un sous-ensemble
npm test                                      # tests JavaScript (Node)
```

Rapport Cucumber : `target/cucumber-report/cucumber.html`.

## Lancer avec Docker Compose

```bash
cp .env.example .env          # puis choisir un mot de passe dans .env
docker compose up --build -d
docker compose ps
docker compose logs -f web
```

Application : http://localhost:8080 (si le port 8080 est occupé, changer `127.0.0.1:8080:8080` en `127.0.0.1:8090:8080` dans `compose.yaml`).

```bash
curl -i -X POST http://localhost:8080/api/categories -H "Content-Type: application/json" -d '{"nom":"DevOps"}'
curl -i -X POST http://localhost:8080/api/cours -H "Content-Type: application/json" -d '{"titre":"Docker","categorieId":1}'
curl http://localhost:8080/api/cours?titre=docker
docker compose down           # les données sont conservées dans le volume
docker compose down -v        # supprime aussi le volume (données perdues)
```

## Déployer sur Kubernetes (Minikube)

```bash
minikube start --driver=docker --cpus=2 --memory=4096
kubectl apply -f k8s/00-namespace.yaml
kubectl -n learnhub create secret generic db-credentials \
  --from-literal=POSTGRES_DB=learnhub \
  --from-literal=POSTGRES_USER=appuser \
  --from-literal=POSTGRES_PASSWORD='ChangerMoi_2026'
kubectl apply -f k8s/
kubectl -n learnhub get pods --watch
kubectl -n learnhub port-forward svc/web 8090:8080
```

Application : http://localhost:8090. Le Secret est créé avec kubectl et n'est jamais versionné ; il est seulement encodé en base64, pas chiffré.

## Chaîne CI/CD (`.github/workflows/ci.yml`)

`front` (Node) et `unit` (JUnit) → `acceptance` (Cucumber + Selenium) → `image` (publication GHCR, seulement depuis `main` ou un tag `v*`) → `deploy-k8s` (Minikube éphémère + smoke test).

## Structure

```
learnhub/
├── .github/workflows/ci.yml
├── k8s/ (00-namespace, 10-db, 20-web)
├── src/main/java/com/learnhub/ (model, repository, dto, controller)
├── src/main/resources/ (application.properties, static/index.html, static/validation.js)
├── src/test/java/com/learnhub/ (tests JUnit, Cucumber, Selenium)
├── src/test/resources/features/ (scénarios Gherkin)
├── tests/validation.test.js
├── Dockerfile, .dockerignore, compose.yaml, .env.example
├── package.json, pom.xml, mvnw
└── README.md
```
