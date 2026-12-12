#!/usr/bin/env sh
# Uso: ./assembler.sh caminho/Xxx.asm  ->  gera caminho/Xxx.hack
set -e
DIR="$(cd "$(dirname "$0")" && pwd)"
[ -f "$DIR/out/assembler/main/Main.class" ] || "$DIR/build.sh"
exec java -cp "$DIR/out" assembler.main.Main "$@"
