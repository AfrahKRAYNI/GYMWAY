"""Faux subscription-service et planning-service, sur un seul port, pour tester le cas 2 seule."""
import argparse
import json
from http.server import BaseHTTPRequestHandler, HTTPServer
from urllib.parse import urlparse


def main():
    p = argparse.ArgumentParser()
    p.add_argument("--port", type=int, default=9000)
    p.add_argument("--no-subscription", action="store_true", help="répond 404 NO_ACTIVE_SUBSCRIPTION")
    p.add_argument("--no-booking", action="store_true", help="répond 404 NO_CURRENT_BOOKING")
    a = p.parse_args()

    class Handler(BaseHTTPRequestHandler):
        def _send(self, status, body):
            data = json.dumps(body).encode()
            self.send_response(status)
            self.send_header("Content-Type", "application/json")
            self.send_header("Content-Length", str(len(data)))
            self.end_headers()
            self.wfile.write(data)

        def do_GET(self):
            path = urlparse(self.path).path
            if path == "/subscriptions/active":
                if a.no_subscription:
                    self._send(404, {"code": "NO_ACTIVE_SUBSCRIPTION", "message": "Aucun abonnement actif"})
                else:
                    self._send(200, {"status": "ACTIVE"})
            elif path == "/bookings/current":
                if a.no_booking:
                    self._send(404, {"code": "NO_CURRENT_BOOKING", "message": "Aucune réservation en cours"})
                else:
                    self._send(200, {"status": "CONFIRMED"})
            else:
                self._send(404, {"code": "NOT_FOUND", "message": path})

        def log_message(self, fmt, *args):
            print("fake-service :", fmt % args)

    print(f"Faux services sur http://localhost:{a.port}")
    HTTPServer(("0.0.0.0", a.port), Handler).serve_forever()


if __name__ == "__main__":
    main()