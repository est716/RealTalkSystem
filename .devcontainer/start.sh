#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."
root=$PWD
dist="$root/OneToOneRealtimeTalkClient/client/dist"
cd "$root/OneToOneRealtimeTalk/demo"
run="$PWD/build/codespaces"
mkdir -p "$run"
log="$run/server.log"
pidfile="$run/server.pid"
ready() {
  curl -fsS --max-time 3 http://127.0.0.1:8080/startPage 2>/dev/null | grep -q '微觀世界'
}

if [[ -f "$pidfile" ]] && kill -0 "$(cat "$pidfile")" 2>/dev/null && ready; then
  echo 'RealTalkSystem already running on port 8080'
  exit 0
fi
if (echo >/dev/tcp/127.0.0.1/8080) 2>/dev/null; then
  echo 'Port 8080 is occupied. Check the running process before restarting.' >&2
  exit 1
fi
[[ -s "$dist/index.html" ]] || { echo 'Run bash .devcontainer/setup.sh first.' >&2; exit 1; }
cp build/libs/demo-0.0.1-SNAPSHOT.jar "$run/app.jar"
export SPRING_DATA_MONGODB_URI=mongodb://127.0.0.1:27017/realtalk_codespaces
nohup java -jar "$run/app.jar" --spring.web.resources.static-locations="file:$dist/" >"$log" 2>&1 </dev/null &
pid=$!
echo "$pid" > "$pidfile"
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
