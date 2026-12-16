# UC2 : contrat MQTT du scan QR

| Élément               | Valeur                                                                                                    |
| --------------------- | --------------------------------------------------------------------------------------------------------- |
| Le scanner publie sur | `gymway/scanner/{scannerId}/scan` (QoS 1)                                                                 |
| Le scanner écoute sur | `gymway/scanner/{scannerId}/response` (QoS 1)                                                             |
| Côté RabbitMQ         | exchange `amq.topic`, routing key `gymway.scanner.{scannerId}.scan` (le plugin MQTT remplace `/` par `.`) |
| Corrélation           | `requestId` (UUID du scanner), recopié dans la réponse                                                    |
| Timeout côté scanner  | 3 s (à valider)                                                                                           |

## Requête

```json
{
  "requestId": "uuid",
  "scannerId": "salle1-entree",
  "qrCode": "<contenu>",
  "scannedAt": "2026-12-16T15:50:00Z"
}
```

## Réponse

```json
{
  "requestId": "uuid",
  "scannerId": "salle1-entree",
  "decision": "GRANTED",
  "slotType": "COURSE",
  "respondedAt": "2026-12-16T15:50:01Z"
}
```

`slotType` n'est présent que si `GRANTED`. `reason` n'est présent que si `DENIED`.

## Valeurs

- `slotType` : `FREE_ACCESS`, `COURSE`, `REHAB`, `REEDUCATION`
- `reason` : `INVALID_QR`, `UNKNOWN_USER`, `NO_SUBSCRIPTION`, `WRONG_GYM`, `NO_RESERVATION`, `SERVICE_UNAVAILABLE`

## Règles métier

- Réservation d'une heure obligatoire pour tous les types de créneau.
- Entrée autorisée jusqu'à 10 min avant le début (paramétrable), refusée après la fin du créneau.
- La souscription est rattachée à une salle.
