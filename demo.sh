#!/bin/sh
set -eu
cd "$(dirname "$0")"
echo 'Recepción: opción 1, martina / Recep123!'
exec docker compose run --rm --build hotel
