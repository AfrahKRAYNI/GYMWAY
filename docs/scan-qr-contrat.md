# Contrat du scan QR-Code

| Sens                     | Topic MQTT                                | Clé AMQP (amq.topic)                      |
| ------------------------ | ----------------------------------------- | ----------------------------------------- |
| scanner vers bff-scanner | `gymway/scan/{gymId}/{scannerId}/requete` | `gymway.scan.{gymId}.{scannerId}.requete` |
| bff-scanner vers scanner | `gymway/scan/{gymId}/{scannerId}/reponse` | `gymway.scan.{gymId}.{scannerId}.reponse` |

File de bff-scanner : `bff-scanner.scans`, liée avec `gymway.scan.*.*.requete`.

## Requête

```json
{
  "scanId": "uuid",
  "token": "<contenu du QR>",
  "scannedAt": "2026-12-17T10:00:00+01:00"
}
```

## Réponse

```json
{ "scanId": "uuid", "result": "DENIED", "reason": "NO_CURRENT_BOOKING" }
```

`result` : `GRANTED` ou `DENIED`. `reason` : `null`, `QR_INVALID`, `QR_EXPIRED`,
`NO_ACTIVE_SUBSCRIPTION` ou `NO_CURRENT_BOOKING`.

## Étapes de bff-scanner (arrêt au premier refus)

1. `POST /qrcodes/verify` (access-service)
2. `GET /subscriptions/active?userId=&gymId=` (subscription-service)
3. `GET /bookings/current?userId=&gymId=&at=` (planning-service, 15 min avant le début jusqu'à la fin)
4. `POST /passages` (access-service)
5. Réponse sur le topic `reponse` (sans réponse sous 3 s, le scanner affiche un refus)
