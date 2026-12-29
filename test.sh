#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")"
bash tests/local.sh
bash build.sh
