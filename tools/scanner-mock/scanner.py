"""Scanner QR simulé : publie un scan en MQTT et affiche la réponse (refus si rien sous 3 s)."""
import argparse
import json
import ssl
import sys
import threading
import uuid
from datetime import datetime, timezone

import paho.mqtt.client as mqtt


def main():
    p = argparse.ArgumentParser()
    p.add_argument("--host", default="172.31.249.34")
    p.add_argument("--port", type=int, default=8883)
    p.add_argument("--no-tls", action="store_true", help="en local, sans TLS (port 1883)")
    p.add_argument("--user", default="scanner")
    p.add_argument("--password", required=True)
    p.add_argument("--gym-id", required=True, help="UUID de la salle")
    p.add_argument("--scanner-id", default="entree-1")
    p.add_argument("--token", required=True, help="contenu du QR-Code")
    p.add_argument("--timeout", type=float, default=3.0)
    a = p.parse_args()

    scan_id = str(uuid.uuid4())
    base = f"gymway/scan/{a.gym_id}/{a.scanner_id}"
    done = threading.Event()
    answer = {}

    def on_connect(client, userdata, flags, reason_code, properties):
        if reason_code.is_failure:
            print(f"Connexion refusée : {reason_code}")
            done.set()
            return
        client.subscribe(f"{base}/reponse", qos=1)

    def on_subscribe(client, userdata, mid, reason_codes, properties):
        payload = {"scanId": scan_id, "token": a.token,
                   "scannedAt": datetime.now(timezone.utc).astimezone().isoformat(timespec="seconds")}
        client.publish(f"{base}/requete", json.dumps(payload), qos=1)
        print(f"Scan envoyé : {scan_id}")

    def on_message(client, userdata, msg):
        data = json.loads(msg.payload)
        if data.get("scanId") == scan_id:
            answer.update(data)
            done.set()

    client = mqtt.Client(mqtt.CallbackAPIVersion.VERSION2, client_id=f"scanner-{uuid.uuid4().hex[:8]}")
    client.username_pw_set(a.user, a.password)
    if not a.no_tls:
        client.tls_set(cert_reqs=ssl.CERT_NONE)   # certificat auto-signé
        client.tls_insecure_set(True)
    client.on_connect = on_connect
    client.on_subscribe = on_subscribe
    client.on_message = on_message

    port = 1883 if a.no_tls and a.port == 8883 else a.port
    client.connect(a.host, port)
    client.loop_start()
    done.wait(a.timeout)
    client.loop_stop()
    client.disconnect()

    if answer.get("result") == "GRANTED":
        print("PORTE OUVERTE (GRANTED)")
    elif answer:
        print(f"ACCES REFUSE ({answer.get('result')}) : {answer.get('reason')}")
    else:
        print("ACCES REFUSE : pas de réponse dans le délai")
        sys.exit(1)


if __name__ == "__main__":
    main()