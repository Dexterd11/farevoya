#!/usr/bin/env sh
set -eu

BACKUP_FILE="${1:?Usage: restore.sh path/to/backup.sql}"
cat "$BACKUP_FILE" | docker compose -f deployment/docker-compose.prod.yml exec -T postgres psql -U "${POSTGRES_USER:-farevoya}"
