GymWay est le système d'information d'une marque nationale franchisée de salles de réhabilitation sportive. Il gère les franchises et leurs salles, les professionnels (coachs, préparateurs physiques, kinés), les souscriptions des usagers, les réservations de créneaux et l'accès aux salles par QR-Code.

Le projet repose sur une **architecture micro-services conteneurisée** (Docker et Docker Compose), avec un IDP pour l'authentification et un bus de messages pour la communication asynchrone.

## Cas d'utilisation

1. **Création de compte** : l'usager crée son compte sur le portail web. Il est enrôlé dans l'IDP, son profil est créé, puis il est connecté.
2. **Accès à la salle par QR-Code** : l'usager présente son QR-Code au scanner. Le système vérifie son identité, sa souscription et sa réservation sur le créneau en cours, puis autorise ou refuse l'entrée.
3. **Notification du coach** : le coach reçoit en temps réel (bus de messages + WebSocket) chaque nouvelle inscription à ses cours, et une alerte 2 heures avant un cours sans inscrit.
4. **Inscription à un cours** : l'usager choisit une séance dans le planning de sa salle. Le système vérifie que sa formule couvre ce type de séance, puis enregistre la réservation.

## Architecture

- **Traefik** : API gateway, seule entrée HTTPS (443) et MQTT (8883).
- **3 BFF** : bff-usager (portail usager), bff-pro (portail des professionnels), bff-scanner (scanner QR). Seuls les BFF appellent les micro-services.
- **6 micro-services Spring Boot** : user, subscription, planning, gym, access, notification. Chacun a sa propre base PostgreSQL.
- **Keycloak** : identité et rôles (OAuth2 / OIDC).
- **RabbitMQ** : bus de messages (AMQP) et réception des scans (MQTT).
- **IHM React** : portail usager et portail pro.


## Organisation du dépôt

- `bff/` et `services/` : les BFF et les micro-services (Java 21, Spring Boot)
- `ihm/` : le front React
- `tools/scanner-mock/` : le scanner QR simulé
- `deploy/` : la configuration des VM et la procédure de déploiement

## Déploiement

L'application tourne sur l'infrastructure de l'EPISEN, sur 4 VM : une gateway, une VM infra (PostgreSQL, RabbitMQ, Keycloak) et deux VM app redondantes. À chaque fusion dans `main`, GitHub Actions teste le code et publie les images sur ghcr.io, puis les VM app se mettent à jour automatiquement.

La procédure complète est dans `deploy/README.md`.

## Équipe
- Afrah KRAYNI
- Rozalia GHOMRAS
- Emna OUELBANI
- Miryam MEL