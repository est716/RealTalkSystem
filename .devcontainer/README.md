# 微觀世界 Codespaces 測試環境

[從 work 建立 Codespace](https://codespaces.new/est716/RealTalkSystem?ref=work)。確認分支為 `work`，選擇個人帳號與可用機型，再按 **Create codespace**。建立及保留環境會使用 GitHub 的運算與儲存額度。

1. 第一次建立時，Dev Container 會準備 Java 21、Node.js 22 和 MongoDB 8.0.12，執行 `setup.sh` 安裝依賴、測試並建置。
2. 每次啟動會執行 `start.sh`。看到「RealTalkSystem ready」後，在 **Ports** 將 **8080** 以瀏覽器開啟。保留 Private，使用自己的 GitHub 帳號。不要轉送 27017。
3. 在兩個獨立新分頁分別開啟同一個 8080 網址，建立兩個角色。用第一個角色建房，第二個角色重新整理清單後加入。雙向發言，再重新整理並從「近期加入」返回，確認訊息與角色保留。

## 更新與排查

- Codespace 使用建立當下的分支內容。同步新提交後，可執行 **Codespaces: Rebuild Container** 重新建置。單改前端可在 `OneToOneRealtimeTalkClient/client` 執行 `npm run build -- --outDir dist` 後重新整理。啟動腳本會讓 Spring Boot 直接提供此目錄的內容。
- 若初次建置中斷，在儲存庫根目錄執行 `bash .devcontainer/setup.sh && bash .devcontainer/start.sh`。若服務已啟動，重跑 start 不會另開程序。程式日誌位於 `OneToOneRealtimeTalk/demo/build/codespaces/server.log`。
- MongoDB 僅在共用網路命名空間的 127.0.0.1 監聽。資料庫 `realtalk_codespaces` 使用 Docker 具名磁碟區。停止後資料可能保留，重啟後排程會清除過期房間。請只使用測試資料。
- 測試結束後在 [Codespaces 清單](https://github.com/codespaces) 選 **Stop codespace** 停止運算。若不再需要，先確認變更已推送，再刪除環境以停止儲存用量。
