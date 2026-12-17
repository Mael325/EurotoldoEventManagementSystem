#!/bin/sh
set -eu
cd "$(dirname "$0")"
exec java -Deurotoldo.api.url=https://eurotoldo-api-demo.onrender.com -jar Eurotoldo.jar
