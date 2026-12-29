#!/usr/bin/env bash
# 只比對影響前後端建置的檔案；切換分支和未提交的原始碼修改都能被偵測。
set -euo pipefail
cd "$(dirname "$0")/.."
git ls-files -z --cached --others --exclude-standard -- \
  .devcontainer/{setup,build-key}.sh \
  OneToOneRealtimeTalkClient/client/{src,public,index.html,package.json,package-lock.json,vite.config.js} \
  OneToOneRealtimeTalk/demo/{src/main,build.gradle,settings.gradle,gradle} |
  sort -zu | xargs -0 -r sha256sum | sha256sum | cut -d' ' -f1
