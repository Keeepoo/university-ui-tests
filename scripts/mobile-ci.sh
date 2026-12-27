#!/usr/bin/env bash
set -euo pipefail
adb wait-for-device
adb install -r "$RUNNER_TEMP/wikipedia.apk"
appium --address 127.0.0.1 --port 4723 > appium.log 2>&1 &
appium_pid=$!
trap 'adb logcat -d > android-logcat.txt; kill "$appium_pid" 2>/dev/null || true' EXIT
for attempt in $(seq 1 60); do
  if curl -fsS http://127.0.0.1:4723/status >/dev/null; then break; fi
  sleep 1
done
curl -fsS http://127.0.0.1:4723/status
mvn -B test -Pmobile
# A second complete run checks that tests do not depend on prior app state.
cp -R target/surefire-reports target/mobile-first-run
mvn -B test -Pmobile
