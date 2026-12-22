#!/usr/bin/env bash
# Tests the shared code, builds every version and collects the jars in build/jars.
# Usage: ./build-all.sh [folder...]    (all folders without arguments)
set -euo pipefail
cd "$(dirname "$0")"

versions=("$@")
[ ${#versions[@]} -eq 0 ] && versions=(common forge-1.7.10 gtnh-1.7.10 forge-1.8.9 forge-1.12.2 forge-1.16.5)

mkdir -p build/jars
for version in "${versions[@]}"; do
	echo "== $version"
	if [ "$version" = common ]; then
		./gradlew -p common build
		continue
	fi
	(cd "$version" && ./gradlew build)
	find "$version/build/libs" -name "hhitmod-*.jar" ! -name "*-dev.jar" ! -name "*-sources.jar" -exec cp {} build/jars/ \;
done
ls -l build/jars
