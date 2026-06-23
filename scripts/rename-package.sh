#!/usr/bin/env bash
# Renames the template package, Kotlin source directories, and project display name.
#
# Usage:
#   ./scripts/rename-package.sh <old.package> <new.package> <old.rootName> <new.rootName>
#   ./scripts/rename-package.sh --dry-run <old.package> <new.package> <old.rootName> <new.rootName>
#
# Example:
#   ./scripts/rename-package.sh \
#     com.example.umbrellatemplate com.yourcompany.yourapp \
#     UmbrellaTemplate YourApp
#
# <old.rootName> must match settings.gradle.kts rootProject.name (used by SwiftPM import paths).
set -euo pipefail

DRY_RUN=false
if [[ "${1:-}" == "--dry-run" ]]; then
  DRY_RUN=true
  shift
fi

if [[ $# -ne 4 ]]; then
  echo "Usage: $0 [--dry-run] <old.package> <new.package> <old.rootName> <new.rootName>" >&2
  echo "Example: $0 com.example.umbrellatemplate com.acme.app UmbrellaTemplate AcmeApp" >&2
  exit 1
fi

OLD_PACKAGE="$1"
NEW_PACKAGE="$2"
OLD_ROOT="$3"
NEW_ROOT="$4"

if [[ "$OLD_PACKAGE" == "$NEW_PACKAGE" && "$OLD_ROOT" == "$NEW_ROOT" ]]; then
  echo "Nothing to do: old and new package/root name are identical." >&2
  exit 1
fi

if [[ ! -f "settings.gradle.kts" || ! -d "shared" ]]; then
  echo "Error: run this script from the repository root (expected settings.gradle.kts and shared/)." >&2
  exit 1
fi

OLD_PATH="${OLD_PACKAGE//.//}"
NEW_PATH="${NEW_PACKAGE//.//}"

OLD_PACKAGE_RE="${OLD_PACKAGE//./\\.}"
NEW_PACKAGE_RE="${NEW_PACKAGE//./\\.}"

echo "Renaming package: $OLD_PACKAGE -> $NEW_PACKAGE"
echo "Renaming root name: $OLD_ROOT -> $NEW_ROOT"
if $DRY_RUN; then
  echo "DRY RUN — no files will be modified."
fi
echo "Review changes with git diff before committing."
echo ""

export LC_ALL=C

sed_inplace() {
  local file=$1
  shift
  if [[ "$(uname -s)" == "Darwin" ]]; then
    sed -i '' "$@" "$file"
  else
    sed -i "$@" "$file"
  fi
}

file_needs_rename() {
  local file=$1
  grep -qE "${OLD_PACKAGE_RE}|${OLD_ROOT}" "$file" 2>/dev/null
}

replace_in_file() {
  local file=$1
  if $DRY_RUN; then
    echo "  [dry-run] would update: $file"
    return 0
  fi
  sed_inplace "$file" \
    -e "s/${OLD_PACKAGE_RE}/${NEW_PACKAGE_RE}/g" \
    -e "s/${OLD_ROOT}/${NEW_ROOT}/g"
}

# Text files that may contain package names, namespaces, bundle IDs, or project labels.
TEXT_FILE_NAMES=(
  '*.kt'
  '*.kts'
  '*.swift'
  '*.md'
  '*.toml'
  '*.properties'
  '*.json'
  '*.json.example'
  '*.xml'
  '*.html'
  '*.xcconfig'
  '*.yml'
  '*.yaml'
  '*.css'
  '*.plist'
  'project.pbxproj'
  'Fastfile'
)

FIND_NAME_ARGS=()
for pattern in "${TEXT_FILE_NAMES[@]}"; do
  FIND_NAME_ARGS+=(-o -name "$pattern")
done
FIND_NAME_ARGS=("${FIND_NAME_ARGS[@]:1}") # drop leading -o

echo "Updating text files…"
while IFS= read -r -d '' file; do
  if file_needs_rename "$file"; then
    replace_in_file "$file"
  fi
done < <(
  find . -type f \( "${FIND_NAME_ARGS[@]}" \) \
    ! -path './.git/*' \
    ! -path '*/build/*' \
    ! -path './.gradle/*' \
    ! -path './iosApp/Pods/*' \
    ! -path './.swiftpm-locks/*' \
    ! -path './kotlin-js-store/*' \
    -print0
)

SOURCE_ROOTS=(
  shared
  sharedUI
  platform-observability-firebase
  platform-observability-noop
  androidApp
  desktopApp
  webApp
  build-logic
)

move_package_dirs() {
  local dirs=()
  while IFS= read -r -d '' dir; do
    dirs+=("$dir")
  done < <(
    for root in "${SOURCE_ROOTS[@]}"; do
      [[ -d "$root" ]] || continue
      find "$root" -type d -path "*/src/*/kotlin/${OLD_PATH}" ! -path '*/build/*' -print0 2>/dev/null || true
    done
  )

  if [[ ${#dirs[@]} -eq 0 ]]; then
    echo "No Kotlin source directories matched */${OLD_PATH}"
    return 0
  fi

  # Deepest paths first so parent renames do not break child paths.
  local sorted_dirs
  sorted_dirs="$(
    printf '%s\n' "${dirs[@]}" | awk '{ print length, $0 }' | sort -rn | cut -d' ' -f2-
  )"

  echo "Moving Kotlin package directories…"
  while IFS= read -r dir; do
    [[ -n "$dir" ]] || continue
    new_dir="${dir//$OLD_PATH/$NEW_PATH}"
    if [[ "$dir" == "$new_dir" ]]; then
      continue
    fi
    if $DRY_RUN; then
      echo "  [dry-run] would move: $dir -> $new_dir"
      continue
    fi
    mkdir -p "$(dirname "$new_dir")"
    if git rev-parse --is-inside-work-tree >/dev/null 2>&1; then
      git mv "$dir" "$new_dir" 2>/dev/null || mv "$dir" "$new_dir"
    else
      mv "$dir" "$new_dir"
    fi
  done <<< "$sorted_dirs"
}

prune_empty_package_parents() {
  local kotlin_roots=()
  while IFS= read -r -d '' dir; do
    kotlin_roots+=("$dir")
  done < <(find . -type d -path '*/src/*/kotlin' ! -path './.git/*' ! -path '*/build/*' -print0 2>/dev/null || true)

  IFS='/' read -ra segments <<< "$OLD_PATH"
  echo "Pruning empty directories along old package path (${OLD_PATH})…"
  for kotlin_root in "${kotlin_roots[@]}"; do
    local ancestor="$kotlin_root"
    for segment in "${segments[@]}"; do
      ancestor="$ancestor/$segment"
      [[ -d "$ancestor" ]] || break
      if [[ -z "$(ls -A "$ancestor" 2>/dev/null)" ]]; then
        if $DRY_RUN; then
          echo "  [dry-run] would remove empty dir: $ancestor"
        else
          rmdir "$ancestor" 2>/dev/null || true
        fi
      else
        break
      fi
    done
  done
}

move_package_dirs
prune_empty_package_parents

echo ""
echo "Manual follow-ups (required):"
echo "  - Firebase console: register Android package + iOS bundle ID for $NEW_PACKAGE"
echo "  - androidApp/google-services.json (copy from google-services.json.example)"
echo "  - Xcode: signing, bundle identifiers (iosApp/Configuration/Config.xcconfig)"
echo "  - SwiftPM / Kotlin iOS (root name drives swiftPMImport.<RootName>.*):"
echo "      ./gradlew :platform-observability-firebase:fetchSyntheticImportProjectPackages"
echo "      XCODEPROJ_PATH=\"\$PWD/iosApp/iosApp.xcodeproj\" GRADLE_PROJECT_PATH=\":shared:umbrella\" \\"
echo "        ./gradlew :shared:umbrella:integrateEmbedAndSign"
echo "      XCODEPROJ_PATH=\"\$PWD/iosApp/iosApp.xcodeproj\" GRADLE_PROJECT_PATH=\":platform-observability-firebase\" \\"
echo "        ./gradlew :platform-observability-firebase:integrateLinkagePackage"
echo "  - Refresh .swiftpm-locks/ if you use lockfile serialization (see docs/TEMPLATE.md)"
echo "  - Optional: rename SharedUmbrella.framework baseName in shared/umbrella/build.gradle.kts"
echo "  - Run: ./gradlew :shared:di:jvmTest && bundle exec fastlane ci_android (or ci_all on macOS)"
echo ""
if $DRY_RUN; then
  echo "Dry run complete. Re-run without --dry-run to apply changes."
fi
