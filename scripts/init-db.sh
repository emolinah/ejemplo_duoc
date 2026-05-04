#!/bin/bash
# Crea múltiples bases de datos en PostgreSQL al iniciar el contenedor.
set -e

psql -v ON_ERROR_STOP=1 --username "$POSTGRES_USER" <<-EOSQL
    CREATE DATABASE rifas_db;
    CREATE DATABASE users_db;
    GRANT ALL PRIVILEGES ON DATABASE rifas_db TO $POSTGRES_USER;
    GRANT ALL PRIVILEGES ON DATABASE users_db TO $POSTGRES_USER;
EOSQL
