#!/usr/bin/env sh
set -eu

BACKUP_DIR="${BACKUP_DIR:-./backups}"
mkdir -p "$BACKUP_DIR"
docker compose -f deployment/docker-compose.prod.yml exec -T postgres pg_dumpall -U "${POSTGRES_USER:-farevoya}" > "$BACKUP_DIR/farevoya-$(date +%Y%m%d%H%M%S).sql"
