#!/usr/bin/env bash
set -uo pipefail
cd "$(dirname "$0")/.."
./gradlew connectedDebugAndroidTest --stacktrace 2>&1 | tee /tmp/android-tests.log
result=${PIPESTATUS[0]}
if [ "$result" -ne 0 ]; then
  adb logcat -d -v brief > /tmp/android-logcat.log || true
  grep -E '(^e: |^e: file:|error:|FAILED|FATAL EXCEPTION|AndroidRuntime:|Caused by:|Exception:)' /tmp/android-tests.log /tmp/android-logcat.log | head -n 30 | while IFS= read -r line; do
    printf '::error::%s\n' "${line//'%'/'%25'}"
  done
fi
exit "$result"
