#!/usr/bin/env bash
# When a screen counts as ready by what its windows say of their changes (StillWatch), on a computer.
#   tools/stillwatch-test.sh     needs a JDK (javac and java, 8 or newer)
set -eu
cd "$(dirname "$0")/.."
out=$(mktemp -d)
trap 'rm -rf "$out"' EXIT
javac -encoding UTF-8 -d "$out" app/src/screen/java/app/buddy/assistant/StillWatch.java tools/StillWatchTest.java
java -cp "$out" app.buddy.assistant.StillWatchTest
