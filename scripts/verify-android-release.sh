#!/usr/bin/env bash
set -euo pipefail

apk_input="${1:?Usage: verify-android-release.sh <apk> <aab> <output-dir>}"
aab_input="${2:?Usage: verify-android-release.sh <apk> <aab> <output-dir>}"
output_dir="${3:?Usage: verify-android-release.sh <apk> <aab> <output-dir>}"
: "${EXPECTED_VERSION_NAME:?Set EXPECTED_VERSION_NAME}"
: "${EXPECTED_VERSION_CODE:?Set EXPECTED_VERSION_CODE}"
: "${EXPECTED_APPLICATION_ID:?Set EXPECTED_APPLICATION_ID}"
: "${ANDROID_KEYSTORE_PATH:?Set ANDROID_KEYSTORE_PATH}"
: "${ANDROID_KEYSTORE_PASSWORD:?Set ANDROID_KEYSTORE_PASSWORD}"
: "${ANDROID_KEY_ALIAS:?Set ANDROID_KEY_ALIAS}"
: "${ANDROID_KEY_PASSWORD:?Set ANDROID_KEY_PASSWORD}"
: "${BUNDLETOOL_JAR:?Set BUNDLETOOL_JAR}"
: "${ANDROID_HOME:?ANDROID_HOME is not set}"
: "${ANDROID_GRADLE_PLUGIN_VERSION:?Set ANDROID_GRADLE_PLUGIN_VERSION}"

build_tools="${ANDROID_HOME}/build-tools/36.0.0"
apksigner="${build_tools}/apksigner"
aapt="${build_tools}/aapt"
for tool in "$apksigner" "$aapt"; do
    [[ -x "$tool" ]] || { echo "Required Android build tool is missing: ${tool##*/}" >&2; exit 1; }
done
[[ -s "$apk_input" && -s "$aab_input" ]] || { echo "Release APK/AAB input is missing or empty" >&2; exit 1; }
[[ -s "$ANDROID_KEYSTORE_PATH" && -s "$BUNDLETOOL_JAR" ]] || { echo "Keystore or Bundletool input is missing or empty" >&2; exit 1; }

mkdir -p "$output_dir"
apk_name="Zarbiqo-v${EXPECTED_VERSION_NAME}.apk"
aab_name="Zarbiqo-v${EXPECTED_VERSION_NAME}.aab"
apk_path="${output_dir}/${apk_name}"
aab_path="${output_dir}/${aab_name}"
cp "$apk_input" "$apk_path"
cp "$aab_input" "$aab_path"
tmp_dir="$(mktemp -d "${RUNNER_TEMP:-${TMPDIR:-/tmp}}/zarbiqo-verify.XXXXXX")"
trap 'rm -rf "$tmp_dir"' EXIT

keytool -list -v \
    -keystore "$ANDROID_KEYSTORE_PATH" \
    -storepass:env ANDROID_KEYSTORE_PASSWORD \
    -alias "$ANDROID_KEY_ALIAS" > "$tmp_dir/keystore.txt"
grep -q 'Entry type: PrivateKeyEntry' "$tmp_dir/keystore.txt" || {
    echo "Configured keystore alias is not a private-key entry" >&2
    exit 1
}
expected_cert="$(sed -nE 's/^[[:space:]]*SHA256:[[:space:]]*([A-Fa-f0-9:]+).*$/\1/p' "$tmp_dir/keystore.txt" | head -n 1)"
[[ -n "$expected_cert" ]] || { echo "Could not read the signing certificate fingerprint" >&2; exit 1; }
normalize_fingerprint() { printf '%s' "$1" | sed 's/[:[:space:]]//g' | tr '[:upper:]' '[:lower:]'; }
expected_cert="$(normalize_fingerprint "$expected_cert")"

"$apksigner" verify --verbose --print-certs "$apk_path" > "$tmp_dir/apk-signature.txt" 2>&1
apk_cert="$(sed -n 's/^Signer #1 certificate SHA-256 digest:[[:space:]]*//p' "$tmp_dir/apk-signature.txt" | head -n 1)"
[[ -n "$apk_cert" ]] || { echo "APK signature verification did not report a signer fingerprint" >&2; exit 1; }
apk_cert="$(normalize_fingerprint "$apk_cert")"
[[ "$apk_cert" == "$expected_cert" ]] || { echo "APK was not signed by the configured release certificate" >&2; exit 1; }

jarsigner -verify -certs "$aab_path" > "$tmp_dir/aab-signature.txt" 2>&1
keytool -printcert -jarfile "$aab_path" > "$tmp_dir/aab-certificate.txt"
aab_cert="$(sed -nE 's/^[[:space:]]*SHA256:[[:space:]]*([A-Fa-f0-9:]+).*$/\1/p' "$tmp_dir/aab-certificate.txt" | head -n 1)"
[[ -n "$aab_cert" ]] || { echo "AAB signature verification did not report a signer fingerprint" >&2; exit 1; }
aab_cert="$(normalize_fingerprint "$aab_cert")"
[[ "$aab_cert" == "$expected_cert" ]] || { echo "AAB was not signed by the configured release certificate" >&2; exit 1; }

"$aapt" dump badging "$apk_path" > "$tmp_dir/apk-badging.txt"
package_line="$(grep '^package:' "$tmp_dir/apk-badging.txt" | head -n 1)"
[[ "$package_line" == *"name='${EXPECTED_APPLICATION_ID}'"* ]] || { echo "APK application ID does not match ${EXPECTED_APPLICATION_ID}" >&2; exit 1; }
[[ "$package_line" == *"versionCode='${EXPECTED_VERSION_CODE}'"* ]] || { echo "APK versionCode does not match ${EXPECTED_VERSION_CODE}" >&2; exit 1; }
[[ "$package_line" == *"versionName='${EXPECTED_VERSION_NAME}'"* ]] || { echo "APK versionName does not match ${EXPECTED_VERSION_NAME}" >&2; exit 1; }

java -jar "$BUNDLETOOL_JAR" validate --bundle="$aab_path"
java -jar "$BUNDLETOOL_JAR" dump manifest --bundle="$aab_path" --module=base > "$tmp_dir/aab-manifest.xml"
python3 - "$tmp_dir/aab-manifest.xml" "$EXPECTED_APPLICATION_ID" "$EXPECTED_VERSION_CODE" "$EXPECTED_VERSION_NAME" <<'PY'
import sys
import xml.etree.ElementTree as ET

manifest_path, expected_id, expected_code, expected_name = sys.argv[1:]
root = ET.parse(manifest_path).getroot()
android = "{http://schemas.android.com/apk/res/android}"
actual = (
    root.attrib.get("package"),
    root.attrib.get(android + "versionCode"),
    root.attrib.get(android + "versionName"),
)
expected = (expected_id, expected_code, expected_name)
if actual != expected:
    raise SystemExit(f"AAB manifest metadata mismatch: got {actual}, expected {expected}")
PY

(
    cd "$output_dir"
    sha256sum "$apk_name" "$aab_name" > SHA256SUMS.txt
)
jdk_version="$(java -version 2>&1 | head -n 1 | tr -d '"')"
gradle_version="$(./gradlew --version --no-daemon | sed -n 's/^Gradle //p' | head -n 1)"
{
    echo "Brand: Zarbiqo"
    echo "Version: ${EXPECTED_VERSION_NAME}"
    echo "Version code: ${EXPECTED_VERSION_CODE}"
    echo "Application ID: ${EXPECTED_APPLICATION_ID}"
    echo "Git commit SHA: ${GITHUB_SHA:-unknown}"
    echo "Build date/time UTC: $(date -u +'%Y-%m-%dT%H:%M:%SZ')"
    echo "JDK version: ${jdk_version}"
    echo "Android Gradle Plugin version: ${ANDROID_GRADLE_PLUGIN_VERSION}"
    echo "Gradle version: ${gradle_version}"
    echo "APK signing verification: PASS"
    echo "AAB signature verification: PASS"
    echo "AAB bundle validation: PASS (Bundletool)"
    echo "APK signer certificate SHA-256: ${apk_cert}"
    echo "AAB signer certificate SHA-256: ${aab_cert}"
} > "${output_dir}/build-info.txt"

echo "Signed APK and AAB verified for ${EXPECTED_APPLICATION_ID} ${EXPECTED_VERSION_NAME} (versionCode ${EXPECTED_VERSION_CODE})."
