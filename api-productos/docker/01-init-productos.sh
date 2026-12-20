#!/bin/sh
set -eu

psql -v ON_ERROR_STOP=1 \
  --username "$POSTGRES_USER" \
  --dbname "$POSTGRES_DB" \
  -v prod_user="$PRODUCTOS_DB_USER" \
  -v prod_pass="$PRODUCTOS_DB_PASSWORD" <<'EOSQL'
CREATE USER :"prod_user" WITH PASSWORD :'prod_pass';
CREATE SCHEMA :"prod_user" AUTHORIZATION :"prod_user";
GRANT USAGE, CREATE ON SCHEMA :"prod_user" TO :"prod_user";
EOSQL
