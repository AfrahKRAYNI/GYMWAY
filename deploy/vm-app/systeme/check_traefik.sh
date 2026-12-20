#!/bin/sh
docker inspect -f "{{.State.Running}}" vm-app-traefik-1 2>/dev/null | grep -q true