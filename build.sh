#!/usr/bin/env bash
# Compiles the project. Needs a JDK 17+ (javac). Set JAVA_HOME if it is not on PATH.
set -euo pipefail
cd "$(dirname "$0")"
JAVAC="javac"
if [ -n "${JAVA_HOME:-}" ]; then JAVAC="$JAVA_HOME/bin/javac"; fi
CP="lib/objectdb.jar:lib/javax.persistence-api-2.2.jar"

rm -rf out/classes
mkdir -p out/classes
find src/main/java -name '*.java' > out/sources.txt
"$JAVAC" -encoding UTF-8 -cp "$CP" -d out/classes @out/sources.txt
cp -r src/main/resources/. out/classes/
echo "build OK -> out/classes ($(wc -l < out/sources.txt) source files)"
