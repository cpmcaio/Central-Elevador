#!/usr/bin/env sh
# Compila e executa a simulação. Requer JDK 17+ no PATH.
set -e
cd "$(dirname "$0")"
rm -rf bin
javac -encoding UTF-8 -d bin -sourcepath src src/app/Main.java
java -Dfile.encoding=UTF-8 -Dstdout.encoding=UTF-8 -cp bin app.Main
