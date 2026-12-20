#!/usr/bin/env bash
set -euo pipefail

GATEWAY=192.168.50.1
KEYCLOAK_DOCKER=172.30.0.0/24

ufw --force reset
ufw default deny incoming
ufw default allow outgoing
ufw allow from "$GATEWAY" to any port 22 proto tcp comment 'SSH depuis la gateway'
ufw allow from "$KEYCLOAK_DOCKER" to any port 5432 proto tcp comment 'PostgreSQL depuis Keycloak'
ufw allow from "$GATEWAY" to any port 15672 proto tcp comment 'Admin RabbitMQ depuis la gateway'

for APP in 192.168.50.20 192.168.50.21; do
  ufw allow from "$APP" to any port 5432 proto tcp comment "PostgreSQL depuis $APP"
  ufw allow from "$APP" to any port 5672 proto tcp comment "AMQP depuis $APP"
  ufw allow from "$APP" to any port 1883 proto tcp comment "MQTT depuis $APP"
  ufw allow from "$APP" to any port 8080 proto tcp comment "Keycloak depuis $APP"
done

ufw --force enable
ufw status verbose