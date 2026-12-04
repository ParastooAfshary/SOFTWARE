#!/bin/sh
set -eu
cd "$(dirname "$0")"
mkdir -p build/classes
find src/main/java -name '*.java' -print | sed 's/.*/"&"/' > build/sources.txt
javac --release 17 -encoding UTF-8 -d build/classes @build/sources.txt
jar --create --file build/OnlineStorePhase2.jar --main-class com.onlinestore.Main -C build/classes .
exec java -jar build/OnlineStorePhase2.jar
