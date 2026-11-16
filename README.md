GymWay est le système d'information d'une marque nationale franchisée de salles de réhabilitation sportive. Il gère les franchises et leurs salles, les professionnels (coachs, préparateurs physiques, kinés), les souscriptions des usagers, les réservations de créneaux et l'accès aux salles par QR-Code.

Le projet repose sur une **architecture micro-services conteneurisée** (Docker, K3S), avec un IDP pour l'authentification et un bus de messages pour la communication asynchrone.

## Cas d'utilisation

1. **Création de compte** : l'usager crée son compte sur le portail web; Il est enrôlé dans l'IDP, son profil est créé, puis il est connecté.
2. **Accès à la salle par QR-Code** : l'usager présente son QR-Code au scanner. Le système vérifie son identité, sa souscription et sa réservation sur le créneau en cours, puis ouvre la porte.
3. **Notification du coach** : le coach reçoit en temps réel (bus de messages + WebSocket) chaque nouvelle inscription à ses cours, et une alerte 2 heures avant un cours sans inscrit.

## Équipe
- Afrah KRAYNI
- Rozalia GHOMRAS
- Emna OUELBANI
- Miryam MEL
