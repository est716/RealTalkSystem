#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."
root=$PWD
export SPRING_DATA_MONGODB_URI=mongodb://127.0.0.1:27017/realtalk_codespaces

cd "$root/OneToOneRealtimeTalkClient/client"
npm ci --no-audit --no-fund
node --test tests/*.test.js
npm run build -- --outDir dist

cd "$root/OneToOneRealtimeTalk/demo"
bash gradlew --no-daemon --max-workers=2 test bootJar
