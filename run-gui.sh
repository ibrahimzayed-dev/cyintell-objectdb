#!/usr/bin/env bash
# Builds if needed, then opens the Swing application.
set -euo pipefail
cd "$(dirname "$0")"
JAVA="java"
if [ -n "${JAVA_HOME:-}" ]; then JAVA="$JAVA_HOME/bin/java"; fi
CP="out/classes:lib/objectdb.jar:lib/javax.persistence-api-2.2.jar"
if [ ! -f out/classes/eg/cyintell/is421/Main.class ]; then ./build.sh; fi
mkdir -p db
"$JAVA" -cp "$CP" -Dcyintell.db.url=db/cyintell.odb eg.cyintell.is421.Main
