#!/bin/bash
# Builds the app and the tests, then runs every test.
# Stop at the first command that fails.
set -e
# Always work from the folder this script is in.
cd "$(dirname "$0")"
# Where the Kotlin snap keeps its compiler and test library.
# We call the compiler directly because the snap launcher fails on WSL.
KOTLIN=/snap/kotlin/current
JUNIT=lib/junit.jar
# Download the JUnit test runner the first time only.
if [ ! -f "$JUNIT" ]; then
    mkdir -p lib
    curl -fsSL -o "$JUNIT" https://repo1.maven.org/maven2/org/junit/platform/junit-platform-console-standalone/1.10.2/junit-platform-console-standalone-1.10.2.jar
fi
LIBS="$JUNIT:$KOTLIN/lib/kotlin-test.jar:$KOTLIN/lib/kotlin-test-junit5.jar"
# Compile the app code and the test code together.
rm -rf build/test
bash "$KOTLIN/bin/kotlinc" src tests -cp "$LIBS" -d build/test
# Run all the tests that were compiled.
java -jar "$JUNIT" execute --disable-banner --class-path "build/test:$LIBS:$KOTLIN/lib/kotlin-stdlib.jar" --scan-class-path build/test
