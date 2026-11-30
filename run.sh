#!/bin/bash
# Builds the app into one jar file, then runs it.
# Stop at the first command that fails.
set -e
# Always work from the folder this script is in.
cd "$(dirname "$0")"
mkdir -p build
bash /snap/kotlin/current/bin/kotlinc src -include-runtime -d build/planner.jar
java -jar build/planner.jar
