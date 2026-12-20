# Déploiement

3 VM Ubuntu sur esx4 (dossier vSphere GymWay), reliées par le réseau privé `LAN PAAS GYMWAY sur ESX4` (vSwitch sans carte physique, isolé des autres groupes).

- gymway-gateway : IP EPISEN en DHCP + 192.168.50.1. NAT 443/8883 vers l'adresse virtuelle des VM app, sortie internet, DNS, rebond SSH.
- gymway-infra : 192.168.50.10. PostgreSQL, RabbitMQ, Keycloak (Docker).
- gymway-app : 192.168.50.20 et gymway-app2 : 192.168.50.21. Traefik, IHM, BFF, microservices (Docker). Elles se partagent l'adresse virtuelle 192.168.50.25.

## Accès

Seule la gateway est joignable depuis le réseau de l'école. On passe par elle pour les deux autres :

```bash
ssh gymway@<IP_GATEWAY>
ssh -J gymway@<IP_GATEWAY> gymway@192.168.50.10   # infra
ssh -J gymway@<IP_GATEWAY> gymway@192.168.50.20   # app
```

Pour envoyer les fichiers depuis le PC (exemple pour l'infra) :

```bash
scp -J gymway@<IP_GATEWAY> -r deploy/vm-infra gymway@192.168.50.10:~/
```

Sur la VM, enlever les fins de ligne Windows avant d'utiliser les fichiers :

```bash
find ~/vm-infra -type f -exec sed -i 's/\r$//' {} +
```

## Réseau (sur chaque VM, depuis la console vSphere)

À faire dans la console et pas en SSH : `netplan apply` peut couper la connexion.

```bash
sudo hostnamectl set-hostname gymway-infra            # ou gymway-gateway / gymway-app
echo 'network: {config: disabled}' | sudo tee /etc/cloud/cloud.cfg.d/99-disable-network-config.cfg
sudo mv /etc/netplan/*.yaml /root/                    # fichiers du template
sudo nano /etc/netplan/60-gymway.yaml                 # contenu : fichier 60-gymway.yaml de la VM
sudo chmod 600 /etc/netplan/60-gymway.yaml
sudo netplan apply
sudo dpkg-reconfigure openssh-server
```

Les fichiers réseau du template (`00-installer-config.yaml`, `50-cloud-init.yaml`) contiennent l'adresse MAC du template. Sur un clone, netplan ne trouve pas la carte et renvoie « Cannot find unique matching interface ». D'où le `mv`.

## Gateway

```bash
sudo cp gateway/99-gymway-routage.conf /etc/sysctl.d/ && sudo sysctl --system
 
sudo apt install -y nftables
sudo cp gateway/nftables.conf /etc/nftables.conf
sudo nft -c -f /etc/nftables.conf
sudo systemctl enable --now nftables
 
sudo mkdir -p /etc/systemd/resolved.conf.d
sudo cp gateway/gymway-dns.conf /etc/systemd/resolved.conf.d/
sudo systemctl restart systemd-resolved
```

L'IP de `ens160` est l'adresse publique du projet (`PUBLIC_URL`). Elle vient du DHCP, donc à revérifier si quelque chose ne marche plus.

## Infra

Depuis `~/vm-infra` :

```bash
sudo bash systeme/pare-feu.sh
 
# PostgreSQL
sudo apt install -y postgresql
PG_CONF=$(ls -d /etc/postgresql/*/main)
echo "listen_addresses = 'localhost,192.168.50.10'" | sudo tee $PG_CONF/conf.d/gymway.conf
cat postgres/pg_hba-gymway.conf | sudo tee -a $PG_CONF/pg_hba.conf
sudo systemctl restart postgresql
sudo -u postgres psql -c "CREATE USER gymway WITH PASSWORD '<mdp>';"
sudo -u postgres psql < postgres/init.sql
for db in keycloak_db user_db subscription_db planning_db gym_db access_db; do
  sudo -u postgres psql -c "ALTER DATABASE $db OWNER TO gymway;"
done
 
# RabbitMQ
sudo apt install -y rabbitmq-server
sudo cp rabbitmq/rabbitmq.conf rabbitmq/enabled_plugins /etc/rabbitmq/
sudo systemctl restart rabbitmq-server
sudo rabbitmqctl add_user gymway '<mdp>'
sudo rabbitmqctl set_user_tags gymway administrator
sudo rabbitmqctl set_permissions -p / gymway '.*' '.*' '.*'
sudo rabbitmqctl delete_user guest
 
# Keycloak
sudo apt install -y docker.io docker-compose-v2
sudo usermod -aG docker $USER      # se reconnecter ensuite
nano .env                          # voir la liste des variables plus bas
docker compose up -d
```

Une fois Keycloak démarré, régénérer le secret du client `user-service` (celui du fichier `gymway-realm.json` est public) : console Keycloak, realm `gymway`, Clients, `user-service`, onglet Credentials, Regenerate. Reporter la nouvelle valeur dans `USER_SERVICE_CLIENT_SECRET` du `.env` de la VM app.

Compte MQTT pour un scanner :

```bash
sudo rabbitmqctl add_user scanner-salle1 '<mdp>'
sudo rabbitmqctl set_permissions -p / scanner-salle1 '^(amq\.topic|mqtt-subscription-.*)$' '^(amq\.topic|mqtt-subscription-.*)$' '^(amq\.topic|mqtt-subscription-.*)$'
```

## App

Les images sont construites par GitHub Actions à chaque fusion dans `main` et publiées sur `ghcr.io`. La VM ne compile rien : elle télécharge les images toutes les 5 minutes et redémarre les services qui ont changé.

Depuis `~/gymway/deploy/vm-app` (il suffit de `docker-compose.yml`, `.env` et du dossier `traefik`) :

```bash
sudo apt install -y docker.io docker-compose-v2
sudo usermod -aG docker $USER      # se reconnecter ensuite
nano .env
docker compose pull && docker compose up -d
```

Mise à jour automatique : copier `gymway-deploy.service` et `gymway-deploy.timer` dans `/etc/systemd/system/`, puis :

```bash
sudo systemctl daemon-reload
sudo systemctl enable --now gymway-deploy.timer
journalctl -u gymway-deploy -n 20 --no-pager    # pour voir les derniers déploiements
```

## Redondance de la VM app

gymway-app2 est un clone de gymway-app. keepalived leur partage l'adresse 192.168.50.25 : gymway-app la porte, gymway-app2 la reprend si Traefik ou la VM tombe. La gateway envoie le trafic vers cette adresse.

Sur le clone : changer le nom (`hostnamectl`) et l'adresse (`60-gymway.yaml`), régénérer `/etc/machine-id` et les clés SSH. Puis sur les deux VM :

```bash
sudo apt install -y keepalived
sudo cp systeme/check_traefik.sh /etc/keepalived/
sudo cp systeme/keepalived-$(hostname).conf /etc/keepalived/keepalived.conf   # mettre le même auth_pass des deux côtés
sudo systemctl enable --now keepalived
```

Le pare-feu des VM app doit laisser passer VRRP (protocole 112) depuis l'autre VM, et la VM infra accepte les deux adresses.

## Fichiers .env

Pas versionnés. Mots de passe sans espace ni caractère spécial.

Sur les deux VM :

```
PUBLIC_URL=https://<IP_GATEWAY>
POSTGRES_USER=gymway
POSTGRES_PASSWORD=<mdp>
RABBITMQ_USER=gymway
RABBITMQ_PASSWORD=<mdp>
```

En plus sur l'infra :

```
KEYCLOAK_ADMIN=admin
KEYCLOAK_ADMIN_PASSWORD=<mdp>
```

En plus sur l'app :

```
INFRA_HOST=192.168.50.10
USER_SERVICE_CLIENT_SECRET=<secret du client user-service dans le realm>
```

Les identifiants PostgreSQL et RabbitMQ doivent être les mêmes des deux côtés.

## Vérifications

Depuis un poste de l'école :

- `https://<IP_GATEWAY>/` : page d'accueil (installer `deploy/pki/gymway-ca.crt` pour éviter l'alerte de certificat)
- `https://<IP_GATEWAY>/auth/admin` : console Keycloak
- `docker compose stop traefik` sur gymway-app : le site doit continuer de répondre