#!/usr/bin/env bash
set -uo pipefail
cd "$(dirname "$0")/.."
./gradlew connectedDebugAndroidTest --stacktrace 2>&1 | tee /tmp/android-tests.log
result=${PIPESTATUS[0]}
if [ "$result" -ne 0 ]; then
  python3 - <<'PYREPORT'
import glob, xml.etree.ElementTree as ET
for file in glob.glob('app/build/outputs/androidTest-results/connected/**/*.xml', recursive=True):
    try:
        root = ET.parse(file).getroot()
        for case in root.iter('testcase'):
            for failure in case.findall('failure'):
                message = (failure.get('message', '') + ' ' + (failure.text or ''))[:2500]
                message = message.replace('%', '%25').replace('\r', '%0D').replace('\n', '%0A')
                print('::error::' + case.get('name', '') + ': ' + message)
    except ET.ParseError:
        pass
PYREPORT
  adb logcat -d -v brief > /tmp/android-logcat.log || true
  grep -E '(^e: |^e: file:|error:|FAILED|FATAL EXCEPTION|AndroidRuntime:|Caused by:|Exception:)' /tmp/android-tests.log /tmp/android-logcat.log | head -n 30 | while IFS= read -r line; do
    printf '::error::%s\n' "${line//'%'/'%25'}"
  done
fi
exit "$result"
