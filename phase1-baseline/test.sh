#!/bin/sh
set -eu
cd "$(dirname "$0")"
mkdir -p build/test-classes
find src -name '*.java' -print | sed 's/.*/"&"/' > build/test-sources.txt
javac --release 17 -encoding UTF-8 -d build/test-classes @build/test-sources.txt
java -cp build/test-classes com.onlinestore.SmokeTest
java -cp build/test-classes com.onlinestore.SolidContractTest
