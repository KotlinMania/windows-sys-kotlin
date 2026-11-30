#!/usr/bin/env bash
set -euo pipefail

version=${1:?Maven version required}
check_registry=${2:-false}
[[ "$check_registry" == true || "$check_registry" == false ]]
root=$(git rev-parse --show-toplevel)
cd "$root"
runtime_tree=$(git rev-parse HEAD:src/js/node-windowssys)
helper="$root/.github/scripts/windowssys-node-package.mjs"
addon="$root/src/js/node-windowssys/dist/build/Release/windowssys_native.node"
staging=$(mktemp -d)
trap 'rm -rf "$staging"' EXIT
out="$root/build/windows-node-package"
mkdir -p "$out" "$staging/offline-consumer"
node "$helper" stage "$staging/package" "$version" "$runtime_tree" "$addon"
cp LICENSE "$staging/package/"
tarball="$out/kotlinmania-windowssys-native-bindings-$version.tgz"
npm pack "$staging/package" --ignore-scripts --pack-destination "$out" --json > "$out/npm-pack.json"
test -s "$tarball"

install_and_check() {
  local directory=$1 dependency=$2
  shift 2
  (
    cd "$directory"
    unset NODE_PATH
    printf '{"name":"windowssys-clean-consumer","version":"0.0.0","private":true}\n' > package.json
    npm install --ignore-scripts --no-audit --no-fund --no-package-lock \
      --cache "$staging/npm-cache" "$@" "$dependency"
    node "$helper" smoke "$directory" "$version" "$runtime_tree"
  )
}

install_and_check "$staging/offline-consumer" "$tarball" --offline
if [[ "$check_registry" == true ]]; then
  # A Maven upload must not strand consumers with an unpublished addon.
  mkdir -p "$staging/registry-consumer"
  install_and_check "$staging/registry-consumer" \
    "@kotlinmania/windowssys-native-bindings@$version" --registry https://registry.npmjs.org
fi
