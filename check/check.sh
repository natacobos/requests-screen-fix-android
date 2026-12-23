#!/bin/sh
# Checks the three fixes. Do not edit this folder. Run from the repository folder: sh check/check.sh
cd "$(dirname "$0")/.." || exit 1
mkdir -p .build
echo "Compiling (about 15 seconds)..."
if ! kotlinc Requests.kt check/Check.kt -include-runtime -d .build/check.jar 2>.build/check_errors.txt; then
  echo "Requests.kt does not compile:"
  grep -m 20 "error:" .build/check_errors.txt
  exit 1
fi
java -jar .build/check.jar
echo "Check file $(cat check/check.sh check/Check.kt | cksum | cut -d' ' -f1)"
