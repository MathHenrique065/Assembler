#!/usr/bin/env sh
# Compila codigo + testes e executa todos os testes
set -e
cd "$(dirname "$0")"
rm -rf out-test
javac -encoding UTF-8 -d out-test $(find src/main/java src/test/java -name '*.java')
java -cp out-test assembler.AllTests
