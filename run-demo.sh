#!/usr/bin/env bash
# Builds if needed, then runs the console demo against a fresh ObjectDB file.
set -euo pipefail
cd "$(dirname "$0")"
JAVA="java"
if [ -n "${JAVA_HOME:-}" ]; then JAVA="$JAVA_HOME/bin/java"; fi
CP="out/classes:lib/objectdb.jar:lib/javax.persistence-api-2.2.jar"
if [ ! -f out/classes/eg/cyintell/is421/Demo.class ]; then ./build.sh; fi
mkdir -p db
rm -f db/*.odb
"$JAVA" -cp "$CP" -Dcyintell.db.url=db/cyintell.odb eg.cyintell.is421.Demo
