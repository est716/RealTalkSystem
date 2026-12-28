# 微觀世界（RealTalkSystem）修改報告 v1.1.0

**Spring Boot JAR 已內嵌新版前端。** 啟動 MongoDB 與 JAR 後，瀏覽器可透過同一個 8080 連接埠載入網頁、呼叫 API 和收發 STOMP 訊息。執行時無須啟動 Vite。

本版接續 [v1.0.0 功能報告](RealTalkSystem-Report-v1.0.0.md)，取代前版「後端既有靜態網頁未更新」的部署說明。版本號僅供報告追蹤。

## 本次變更

[比較 work 分支的 3354fab 與 e273afd](https://github.com/est716/RealTalkSystem/compare/3354fab...e273afd)。共變更 21 個檔案，新增 11 個、修改 5 個、移除 5 個，未計入本報告。

### 後端 · `OneToOneRealtimeTalk/demo/`

| 類型 | 檔案或目錄 | 用途 |
|---|---|---|
| 新增 | `src/main/java/com/example/demo/FrontendController.java` | 將首頁與 Vue 路由轉送至入口頁，支援直接開啟及 F5。API 與缺失的資源仍會回傳原本的錯誤狀態。 |
| 新增 | `src/test/java/com/example/demo/FrontendControllerTest.java` | 驗證路由轉送、中文標題、缺少資源時的 404 及未授權時的 401。 |
| 修改 | `src/main/resources/application.properties` | 靜態資源根目錄調整為 `classpath:/static/dist/`。 |
| 修改 | `src/main/resources/static/dist/index.html` | 更新繁體中文標題、圖示與 JS、CSS 入口。 |
| 新增 | `src/main/resources/static/dist/` | 加入 `orbit.svg`、`world.svg` 和 7 個新建置的 JS、CSS 檔。 |
| 移除 | `src/main/resources/static/dist/assets/` | 清除舊版入口、大廳與聊天室的 5 個 JS、CSS 檔。 |
| 修改 | `README.md` | 補充打包步驟及避免覆寫執行中 JAR 的注意事項。 |

### 前端 · `OneToOneRealtimeTalkClient/client/`

| 類型 | 檔案 | 用途 |
|---|---|---|
| 修改 | `package.json` | 新增 `npm run build:server`，先清空後端靜態輸出目錄，再產生新版網頁。 |
| 修改 | `vite.config.js` | 將資源基準路徑從 `./` 改為 `/`，避免從聊天室網址重新整理時載入錯誤的資源路徑。 |

## 打包與驗證

前端變更後，需在 Gradle 打包前執行前端建置。請只在靜態輸出目錄存放建置產物。以下指令從儲存庫根目錄執行，假設已備妥 Node.js、JDK 21 與 MongoDB。

```bash
cd OneToOneRealtimeTalkClient/client
npm ci
npm run build:server
cd ../../OneToOneRealtimeTalk/demo
bash gradlew clean build
java -jar build/libs/demo-0.0.1-SNAPSHOT.jar
```

| 驗證項目 | 結果 |
|---|---|
| 建置與自動化測試 | Vite 和 Gradle 建置成功，後端 4 項、前端 1 項測試均通過。 |
| 靜態資源 | 11 個檔案的建置輸出、JAR 內容及實際 HTTP 回應逐一比對相符。 |
| 直接開啟路由 | `/`、`/welcomePage`、`/startPage`、`/recent`、`/chatRoom/{roomId}` 均回傳新版入口頁。 |
| 雙人聊天 | 關閉 Vite，僅透過 8080 驗證建房、搜尋、加入、雙向傳訊、重新整理及從近期清單返回。 |

本次驗證採用網站根路徑與單一 Spring Boot 實例。若部署於子路徑，需另行調整前端資源、路由及 API 路徑。
