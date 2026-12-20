#!/usr/bin/env bash
set -euo pipefail

log_file="${RUNNER_TEMP:-/tmp}/gradle-instrumented-tests.log"
if ./gradlew --no-daemon :app:connectedDebugAndroidTest --console=plain >"${log_file}" 2>&1; then
  cat "${log_file}"
else
  status=$?
  tail -n 100 "${log_file}"
  while IFS= read -r line; do
    line="${line//'%'/'%25'}"
    line="${line//$'\r'/'%0D'}"
    line="${line//$'\n'/'%0A'}"
    printf '::error title=Instrumented test output::%s\n' "${line}"
  done < <(grep -iE '^e:|^w:|error|fail|exception|what went wrong|execution failed|could not|caused by' "${log_file}" | tail -n 35)
  exit "${status}"
fi

mkdir -p artifacts/screenshots
adb exec-out run-as com.multiplywise.app.test cat files/multiplywise-screenshots/home-en.png > artifacts/screenshots/home-en.png
adb exec-out run-as com.multiplywise.app.test cat files/multiplywise-screenshots/home-fa.png > artifacts/screenshots/home-fa.png
