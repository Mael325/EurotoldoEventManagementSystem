#!/bin/sh
set -eu
dir=$(CDPATH= cd -- "$(dirname -- "$0")" && pwd -P)
cd "$dir"
exec java -Deurotoldo.api.url=https://eurotoldo-api-demo.onrender.com -jar "$dir/Eurotoldo.jar"
