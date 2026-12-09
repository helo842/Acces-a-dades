#!/bin/bash
# Compila i executa la botiga. S'ha d'executar des de la carpeta botiga-sqlite.
cd "$(dirname "$0")"
javac -encoding UTF-8 -d bin $(find src -name "*.java") && java -cp "bin:lib/sqlite-jdbc.jar" App
