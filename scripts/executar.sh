#!/usr/bin/env bash
# Executa a aplicacao.
set -e
cd "$(dirname "$0")/.."

if [ ! -d build/classes ]; then
    ./scripts/compilar.sh
fi

java -cp build/classes pcbuilder.Main
