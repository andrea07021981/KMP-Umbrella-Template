#!/usr/bin/env bash
# Builds iosApp for CI (simulator or Designed-for-iPad/iPhone Mac destination).
# Called from fastlane ci_ios; keep in sync with historical GitHub Actions shell logic.
set -euo pipefail

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
IOS_APP_DIR="$(cd "${SCRIPT_DIR}/../../iosApp" && pwd)"

cd "${IOS_APP_DIR}"

DEST_LINE=$(xcodebuild -project iosApp.xcodeproj -scheme iosApp -showdestinations 2>/dev/null \
  | grep "platform:iOS Simulator, arch:arm64" \
  | head -1)

if [ -z "${DEST_LINE}" ]; then
  echo "No concrete iOS Simulator found, trying macOS 'My Mac' destination..."
  DEST_LINE=$(xcodebuild -project iosApp.xcodeproj -scheme iosApp -showdestinations 2>/dev/null \
    | grep "platform:macOS, arch:arm64, variant:Designed for \[iPad,iPhone\]" \
    | head -1)
fi

if [ -z "${DEST_LINE}" ]; then
  echo "No suitable destination (iOS Simulator or My Mac) found. Listing all destinations:"
  xcodebuild -project iosApp.xcodeproj -scheme iosApp -showdestinations || true
  exit 1
fi

if echo "${DEST_LINE}" | grep -q "platform:macOS"; then
  DEST="platform=macOS,name=My Mac"
else
  DEST=$(echo "${DEST_LINE}" \
    | sed 's/^[[:space:]]*{[[:space:]]*//; s/[[:space:]]*}[[:space:]]*$//; s/:[[:space:]]*/=/g; s/,[[:space:]]*/,/g' \
    | sed 's/,arch=[^,]*//g; s/arch=[^,]*,//g' \
    | sed 's/,id=[^,]*//g; s/id=[^,]*,//g')
fi

echo "Using destination: ${DEST}"

xcodebuild -project iosApp.xcodeproj \
  -scheme iosApp \
  -destination "${DEST}" \
  -configuration Debug \
  -derivedDataPath build \
  CODE_SIGN_IDENTITY="" \
  CODE_SIGNING_REQUIRED=NO \
  CODE_SIGNING_ALLOWED=NO \
  build
