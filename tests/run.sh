#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."
OUT=$(mktemp -d)
trap 'rm -rf "$OUT"' EXIT
javac --release 17 -d "$OUT" app/src/main/java/com/victorious/victorsignal/RecoveryPolicy.java tests/RecoveryPolicyTest.java app/src/main/java/com/victorious/victorsignal/QualityStats.java tests/QualityStatsTest.java app/src/main/java/com/victorious/victorsignal/RecoveryGate.java tests/RecoveryGateTest.java app/src/main/java/com/victorious/victorsignal/PerformanceMath.java tests/PerformanceMathTest.java app/src/main/java/com/victorious/victorsignal/SignalPolicy.java tests/SignalPolicyTest.java app/src/main/java/com/victorious/victorsignal/CellSecurityPolicy.java tests/CellSecurityPolicyTest.java app/src/main/java/com/victorious/victorsignal/BandInventory.java tests/BandInventoryTest.java app/src/main/java/com/victorious/victorsignal/RadioProfile.java tests/RadioProfileTest.java app/src/main/java/com/victorious/victorsignal/RadioPolicyRead.java tests/RadioPolicyReadTest.java
java -cp "$OUT" com.victorious.victorsignal.RecoveryPolicyTest

java -cp "$OUT" com.victorious.victorsignal.QualityStatsTest

java -cp "$OUT" com.victorious.victorsignal.RecoveryGateTest

java -cp "$OUT" com.victorious.victorsignal.PerformanceMathTest

java -cp "$OUT" com.victorious.victorsignal.SignalPolicyTest

java -cp "$OUT" com.victorious.victorsignal.CellSecurityPolicyTest

java -cp "$OUT" com.victorious.victorsignal.BandInventoryTest

java -cp "$OUT" com.victorious.victorsignal.RadioProfileTest

java -cp "$OUT" com.victorious.victorsignal.RadioPolicyReadTest
