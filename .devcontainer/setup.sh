#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."
root=$PWD
build_key=$(bash .devcontainer/build-key.sh)
# 明確選用本機測試資料庫，讓整合測試可辨識安全的測試環境。
export SPRING_DATA_MONGODB_URI=mongodb://127.0.0.1:27017/realtalk_codespaces

cd "$root/OneToOneRealtimeTalkClient/client"
# 依鎖定版本安裝前端相依套件，測試失敗時停止後續建置。
npm ci --no-audit --no-fund
node --test tests/*.test.js
# 輸出到前端自己的目錄，避免建立工作區時覆寫後端已追蹤的靜態資源。
npm run build -- --outDir dist

cd "$root/OneToOneRealtimeTalk/demo"
# 限制 Gradle 同時執行的工作數，降低小型工作區的記憶體負擔。
bash gradlew --no-daemon --max-workers=2 test bootJar

# 前後端皆成功才記錄版本，避免中途失敗後繼續使用不完整的產物。
mkdir -p build/codespaces
echo "$build_key" >build/codespaces/build.key
