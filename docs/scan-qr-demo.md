# démo de l'accès par QR-Code

## Scénario

1. L'usager affiche son QR-Code : `POST /qrcodes` (via bff-usager) renvoie un jeton valable 5 min,
   que le portail dessine en QR-Code.
2. Le scanner simulé publie le jeton en MQTT sur `gymway/scan/{gymId}/{scannerId}/requete`.
3. bff-scanner vérifie le QR, l'abonnement actif et la réservation en cours, puis journalise le passage.
4. Le scanner reçoit la réponse sur `.../reponse` : `GRANTED` (porte ouverte) ou `DENIED` avec le motif.

## Refus possibles

| reason                   | Cause                                                      |
| ------------------------ | ---------------------------------------------------------- |
| `QR_INVALID`             | jeton inconnu                                              |
| `QR_EXPIRED`             | jeton de plus de 5 min                                     |
| `NO_ACTIVE_SUBSCRIPTION` | pas d'abonnement actif dans la salle                       |
| `NO_CURRENT_BOOKING`     | pas de réservation en cours                                |
| `null`                   | un service ne répond pas dans le délai (refus de sécurité) |

## Lancer la démo en local

1. PostgreSQL et RabbitMQ (plugin MQTT) en Docker.
2. `access-service` (port 8081), `fake_services.py` (port 9000), `bff-scanner` (port 8082).
3. `python tools/scanner-mock/scanner.py --host localhost --no-tls --user gymway --password <mdp> --gym-id <uuid> --token <jeton>`

## Sur les VM

`python scanner.py --host 172.31.249.34 --user scanner --password <mdp> --gym-id <uuid> --token <jeton>`

## Journal

`GET /passages` sur access-service liste les 20 dernières entrées et refus.
