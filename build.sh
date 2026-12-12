#!/usr/bin/env sh
# Compila o assembler em out/
set -e
cd "$(dirname "$0")"
rm -rf out
javac -encoding UTF-8 -d out $(find src/main/java -name '*.java')
echo "Build concluido: out/"
