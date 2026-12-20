#!/usr/bin/env bash
set -euo pipefail

apk="${1:?Usage: smoke-release-apk.sh <signed-apk>}"
[[ -s "$apk" ]] || { echo "Signed APK is missing or empty" >&2; exit 1; }
adb wait-for-device
adb install --no-streaming "$apk"
package="com.zarbiqo.app"
activity="${package}/.MainActivity"
start_output="$(adb shell am start -W -n "$activity" | tr -d '\r')"
printf '%s\n' "$start_output"
grep -q '^Status: ok$' <<< "$start_output"
adb shell pm path "$package" | grep -q '^package:'
adb shell dumpsys activity activities | grep -F "$package" | grep -Fq 'MainActivity'
echo "Signed release APK installed and MainActivity launched on $(adb shell getprop ro.build.version.sdk)."
