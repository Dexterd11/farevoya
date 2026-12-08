#!/usr/bin/env sh
set -eu

ENV_FILE="${ENV_FILE:-deployment/.env}"
docker compose --env-file "$ENV_FILE" -f deployment/docker-compose.prod.yml up -d --build
