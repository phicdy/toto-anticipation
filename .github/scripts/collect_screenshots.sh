#!/usr/bin/env bash
# Copies the generated screenshots of every module to <destination>/<module>/.
# Usage: collect_screenshots.sh <android project dir> <destination>
set -euo pipefail

project_dir=$1
destination=$2

mkdir -p "$destination"
for reference in "$project_dir"/*/src/screenshotTestGooglePlayDebug/reference; do
  [ -d "$reference" ] || continue
  module=$(basename "$(dirname "$(dirname "$(dirname "$reference")")")")
  cp -r "$reference" "$destination/$module"
done
