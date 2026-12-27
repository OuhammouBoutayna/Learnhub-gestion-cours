# Déploiement Kubernetes (Minikube)

| Fichier | Objet |
|---|---|
| `namespace.yaml` | Espace de noms `learnhub` |
| `configmap.yaml` | `DB_URL` de l'application |
| `secret.yaml` | Identifiants PostgreSQL (TP uniquement, encodés en base64, non chiffrés) |
| `postgres-statefulset.yaml` | PostgreSQL 16 + volume persistant (volumeClaimTemplates) |
| `postgres-service.yaml` | Service `db` (interne au cluster) |
| `deployment.yaml` | API Spring Boot : 2 réplicas, rolling update, initContainer, probes |
| `service.yaml` | Service `web` qui expose l'API dans le cluster |

## Déployer

```bash
minikube start --driver=docker --cpus=2 --memory=4096
kubectl apply -f kubernetes/namespace.yaml
kubectl apply -f kubernetes/
kubectl -n learnhub get pods --watch
kubectl -n learnhub get pods,svc,deployments,statefulsets,pvc
kubectl -n learnhub port-forward svc/web 8090:8080
```

Application : http://localhost:8090 — documentation de l'API : http://localhost:8090/swagger-ui.html

## Démontrer

```bash
# Persistance : les données restent après la suppression du Pod de la base
kubectl -n learnhub delete pod db-0
# Auto-réparation et mise à l'échelle
kubectl -n learnhub delete pod -l app=web
kubectl -n learnhub scale deployment/web --replicas=3
# Mise à jour progressive et retour arrière
kubectl -n learnhub set image deployment/web web=ghcr.io/ouhammouboutayna/learnhub-gestion-cours:1.1.0
kubectl -n learnhub rollout status deployment/web
kubectl -n learnhub rollout history deployment/web
kubectl -n learnhub rollout undo deployment/web
# Pod en échec : image inexistante, puis diagnostic
kubectl -n learnhub set image deployment/web web=ghcr.io/ouhammouboutayna/learnhub-gestion-cours:inexistant
kubectl -n learnhub get pods
kubectl -n learnhub describe pod <nom-du-pod>
kubectl -n learnhub logs deployment/web
# Nettoyage
kubectl delete namespace learnhub
```

`kubectl apply -f kubernetes/` applique les fichiers par ordre alphabétique : il faut donc créer l'espace de noms d'abord.
