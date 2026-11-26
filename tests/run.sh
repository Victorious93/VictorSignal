#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."
OUT=$(mktemp -d)
trap 'rm -rf "$OUT"' EXIT
javac --release 17 -d "$OUT" app/src/main/java/com/victorious/victorsignal/RecoveryPolicy.java tests/RecoveryPolicyTest.java
java -cp "$OUT" com.victorious.victorsignal.RecoveryPolicyTest
