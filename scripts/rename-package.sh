#!/usr/bin/env bash
set -euo pipefail

if [[ $# -ne 4 ]]; then
  echo "Usage: $0 <old.package> <new.package> <old.rootName> <new.rootName>"
  echo "Example: $0 com.example.umbrellatemplate com.acme.app UmbrellaTemplate AcmeApp"
  exit 1
fi

OLD_PACKAGE="$1"
NEW_PACKAGE="$2"
OLD_ROOT="$3"
NEW_ROOT="$4"

OLD_PATH="${OLD_PACKAGE//.//}"
NEW_PATH="${NEW_PACKAGE//.//}"

echo "Renaming package: $OLD_PACKAGE -> $NEW_PACKAGE"
echo "Renaming root name: $OLD_ROOT -> $NEW_ROOT"
echo "Review changes with git diff before committing."

export LC_ALL=C

while IFS= read -r -d '' file; do
  if grep -q "$OLD_PACKAGE\|$OLD_ROOT" "$file" 2>/dev/null; then
    sed -i '' \
      -e "s/${OLD_PACKAGE//./\\.}/${NEW_PACKAGE//./\\.}/g" \
      -e "s/${OLD_ROOT}/${NEW_ROOT}/g" \
      "$file"
  fi
done < <(find . -type f \( \
  -name '*.kt' -o -name '*.kts' -o -name '*.swift' -o -name '*.md' -o -name '*.toml' -o -name '*.properties' -o -name '*.json' -o -name '*.json.example' -o -name 'project.pbxproj' \
  \) \
  ! -path './.git/*' \
  ! -path './build/*' \
  ! -path './.gradle/*' \
  ! -path './iosApp/Pods/*' \
  ! -path './.swiftpm-locks/*' \
  -print0)

if [[ -d "shared" ]]; then
  while IFS= read -r -d '' dir; do
    new_dir="${dir//$OLD_PATH/$NEW_PATH}"
    if [[ "$dir" != "$new_dir" ]]; then
      mkdir -p "$(dirname "$new_dir")"
      git mv "$dir" "$new_dir" 2>/dev/null || mv "$dir" "$new_dir"
    fi
  done < <(find shared sharedUI platform-observability-firebase platform-observability-noop androidApp desktopApp webApp iosApp build-logic -type d -path "*/$OLD_PATH" -print0 2>/dev/null || true)
fi

echo ""
echo "Manual follow-ups:"
echo "  - Firebase console: update Android package and iOS bundle IDs"
echo "  - androidApp/google-services.json"
echo "  - Xcode signing / bundle identifiers"
echo "  - ./gradlew :platform-observability-firebase:fetchSyntheticImportProjectPackages"
echo "  - Re-run umbrella/firebase integrateLinkagePackage (see docs/TEMPLATE.md)"
