#!/usr/bin/env bash
set -euo pipefail

diagnostics_dir="artifacts/diagnostics"
mkdir -p "$diagnostics_dir"
log_file="${diagnostics_dir}/gradle-instrumented-tests.log"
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
for screenshot in \
  home-en.png home-fa.png \
  settings-dark-en.png settings-system-en.png \
  settings-dark-fa.png settings-system-fa.png \
  memory-en.png memory-fa.png \
  lesson-concept-en.png lesson-array-en.png \
  lesson-concept-fa.png lesson-array-fa.png; do
  adb exec-out run-as com.zarbiqo.app.debug cat "cache/${screenshot}" > "artifacts/screenshots/${screenshot}"
  test -s "artifacts/screenshots/${screenshot}"
done
