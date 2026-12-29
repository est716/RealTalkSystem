#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."
root=$PWD
# 使用 setup.sh 產生的網頁，與後端共用 8080 連接埠。
dist="$root/OneToOneRealtimeTalkClient/client/dist"
cd "$root/OneToOneRealtimeTalk/demo"
run="$PWD/build/codespaces"
mkdir -p "$run"
log="$run/server.log"
pidfile="$run/server.pid"
# 以大廳路徑與網頁標題確認服務可用，避免只根據程序存在判定啟動成功。
ready() {
  curl -fsS --max-time 3 http://127.0.0.1:8080/startPage 2>/dev/null | grep -q '微觀世界'
}

# 舊版服務仍在執行時不直接終止，避免中斷正在使用的聊天室。
key=$(bash "$root/.devcontainer/build-key.sh")
jar=build/libs/demo-0.0.1-SNAPSHOT.jar
current() {
  [[ -s "$dist/index.html" && -s "$jar" && -s "$run/build.key" && $(cat "$run/build.key") == "$key" ]]
}
if [[ -f "$pidfile" ]] && kill -0 "$(cat "$pidfile")" 2>/dev/null && ready; then
  if ! current || ! cmp -s "$jar" "$run/app.jar"; then
    echo '程式版本已變更，請停止並重新啟動 Codespace，以重新建置並載入新版。' >&2
    exit 1
  fi
  echo 'RealTalkSystem already running on port 8080'
  exit 0
fi
# 若其他程序占用連接埠，保留現場供使用者檢查。
if (echo >/dev/tcp/127.0.0.1/8080) 2>/dev/null; then
  echo 'Port 8080 is occupied. Check the running process before restarting.' >&2
  exit 1
fi
if ! current; then
  echo '首次啟動或程式已更新，重新建置前後端。'
  bash "$root/.devcontainer/setup.sh"
fi
# 使用獨立副本，避免重新打包時覆寫執行中的 JAR。
cp "$jar" "$run/app.jar"
export SPRING_DATA_MONGODB_URI=mongodb://127.0.0.1:27017/realtalk_codespaces
# 將伺服器留在背景，日誌與程序編號存入後端建置目錄。
nohup java -jar "$run/app.jar" --spring.web.resources.static-locations="file:$dist/" >"$log" 2>&1 </dev/null &
pid=$!
echo "$pid" > "$pidfile"
# 若程序提早結束就停止輪詢，避免持續等待已失敗的服務。
for i in {1..90}; do
  if ready; then
    echo 'RealTalkSystem ready. Open port 8080 in the Ports tab.'
    exit 0
  fi
  kill -0 "$pid" 2>/dev/null || break
  sleep 1
done
echo "Startup failed. See $log" >&2
exit 1
