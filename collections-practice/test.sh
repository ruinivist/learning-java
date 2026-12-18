#!/usr/bin/env bash
set -euo pipefail

ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
OUT_DIR="$ROOT_DIR/out"

rm -rf "$OUT_DIR"
mkdir -p "$OUT_DIR"

echo "Compiling with $(javac -version 2>&1)..."
find "$ROOT_DIR/src" -name '*.java' -print0 | xargs -0 javac -Xlint:all -d "$OUT_DIR"

TARGET="${1:-all}"

declare -A SUITES=(
  ["01"]="m01_arrays.ArraysMasteryTest"
  ["02"]="m02_lists.ListsMasteryTest"
  ["03"]="m03_sets.SetsMasteryTest"
  ["04"]="m04_maps.MapsMasteryTest"
  ["05"]="m05_queues.QueuesMasteryTest"
  ["06"]="m06_streams.StreamsMasteryTest"
  ["07"]="m07_capstone.SearchEngineTest"
)

if [[ "$TARGET" == "all" ]]; then
  FAILURES=0
  for key in 01 02 03 04 05 06 07; do
    if ! java -cp "$OUT_DIR" "${SUITES[$key]}"; then
      FAILURES=$((FAILURES + 1))
    fi
  done
  exit "$FAILURES"
elif [[ -n "${SUITES[$TARGET]:-}" ]]; then
  java -cp "$OUT_DIR" "${SUITES[$TARGET]}"
else
  echo "Unknown module '$TARGET'. Use: all, 01, 02, 03, 04, 05, 06, 07" >&2
  exit 2
fi
