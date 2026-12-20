#!/usr/bin/env bash
set -euo pipefail

diagnostics_dir="${1:-artifacts/diagnostics}"
mkdir -p "$diagnostics_dir"
printf 'Captured at %s\n' "$(date -u +'%Y-%m-%dT%H:%M:%SZ')" > "$diagnostics_dir/capture.txt"

if command -v adb >/dev/null 2>&1; then
    adb devices -l > "$diagnostics_dir/adb-devices.txt" 2>&1 || true
    if adb get-state >/dev/null 2>&1; then
        adb logcat -d -t 1500 -v threadtime > "$diagnostics_dir/adb-logcat.txt" 2>&1 || true
    else
        echo "No ready emulator was available for logcat capture." > "$diagnostics_dir/adb-logcat.txt"
    fi
else
    echo "adb was not available on the runner." > "$diagnostics_dir/adb-devices.txt"
fi

for log_root in "$HOME/.android/avd" "${RUNNER_TEMP:-/tmp}"; do
    [[ -d "$log_root" ]] || continue
    find "$log_root" -maxdepth 3 -type f -name 'emulator*.log' -size -5M \
        -exec cp -n {} "$diagnostics_dir/" \; 2>/dev/null || true
done
