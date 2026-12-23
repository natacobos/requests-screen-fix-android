#!/bin/sh
# Builds and runs the demo. Run from the repository folder: sh run.sh
cd "$(dirname "$0")" || exit 1
mkdir -p .build
echo "Compiling (about 15 seconds)..."
kotlinc Requests.kt demo/Demo.kt -include-runtime -d .build/demo.jar 2>.build/demo_errors.txt || { grep -m 20 "error:" .build/demo_errors.txt; exit 1; }
java -jar .build/demo.jar
