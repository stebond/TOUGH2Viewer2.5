#!/bin/bash
# Read regression test of TOUGH2Viewer (Linux / Mac). Same usage as run_read_tests.bat:
#   ./run_read_tests.sh                 check all the cases (exit code 1 if something changed)
#   ./run_read_tests.sh check FILTER    only the cases whose name contains FILTER
#   ./run_read_tests.sh update [FILTER] write a new baseline (after a change that is wanted)
# Optional environment variables: T2V_EXAMPLES (folder of the examples), T2V_JAVA_OPTS (default -Xmx4g)
HERE="$(cd "$(dirname "$0")" && pwd)"
ROOT="$HERE/../.."
EXAMPLES="${T2V_EXAMPLES:-/c/Dev/T2V_Example_Data/TOUGH}"
JOPTS="${T2V_JAVA_OPTS:--Xmx4g}"
MODE="$1"; FILTER="$2"
CP="$ROOT/lib/*:$ROOT/lib_java3d162/*:$ROOT/lib_poi/*:$ROOT/Lib_expressionEvaluator/*"
mkdir -p "$HERE/build"
javac -encoding UTF-8 -source 1.8 -target 1.8 -nowarn -proc:none -cp "$CP" -sourcepath "$ROOT/src" -d "$HERE/build" \
  "$HERE/src/Tough2ViewerPRJ/ReadRegression.java" || { echo "The program does not compile: fix the errors above first."; exit 2; }
ARGS=("$EXAMPLES" "$HERE/baseline.txt" "$HERE/report.txt")
[ "$MODE" = "update" ] && ARGS+=(--update)
[ -n "$FILTER" ] && ARGS+=(--filter "$FILTER")
if [ -n "$MODE" ] && [ "$MODE" != "update" ] && [ "$MODE" != "check" ]; then ARGS+=(--filter "$MODE"); fi
java $JOPTS -Djava.awt.headless=true -cp "$HERE/build:$CP:$ROOT/src" Tough2ViewerPRJ.ReadRegression "${ARGS[@]}"
