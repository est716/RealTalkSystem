# 微觀世界（RealTalkSystem）修改報告 v1.0.0

本次將匿名角色、房間大廳與即時聊天串接成完整流程。使用者可以同名加入、離房後從近期清單返回。房間建立者沒有管理權，只有系統能清除過期房間。

| 比對項目 | 內容 |
|---|---|
| 基準 | main · [ed3319a](https://github.com/est716/RealTalkSystem/commit/ed3319aabe7938f5581f10ad88a7adf0d0339508) |
| 交付 | work · [527dd50](https://github.com/est716/RealTalkSystem/commit/527dd50878a5481f88a5fa225252c7feec149a43) |
| [完整差異](https://github.com/est716/RealTalkSystem/compare/ed3319aabe7938f5581f10ad88a7adf0d0339508...527dd50878a5481f88a5fa225252c7feec149a43) | 31 個檔案，新增 901 行、移除 434 行 |
| 報告版本 | v1.0.0（初版）。後端仍為 0.0.1-SNAPSHOT，前端仍為 0.0.0，未建立發行標籤。 |

| 範圍 | 新增檔案 | 修改檔案 | 刪除檔案 |
|---|---:|---:|---:|
| Spring Boot 後端 | 6 | 9 | 0 |
| Vue 前端 | 6 | 10 | 0 |
| **合計** | **12** | **19** | **0** |

## 介面與行為變更

| 項目 | 原有行為 | 本次變更 |
|---|---|---|
| 角色 | 後端回傳 UUID 與名稱，未維護有效狀態 | 建立後 60 秒內須連線。伺服器偵測斷線後保留 60 秒供 F5 重連。關閉分頁會清除本頁的角色與近期清單，已發訊息仍隨房間保留。 |
| 聊天 | 前端使用 /socket，後端已使用 STOMP | 前端改連 /chatroom，傳送至 /app/chat/{roomId}，訂閱 /topic/{roomId}。後端依連線決定發送者。 |
| 近期加入 | 無此頁面 | 成功進房後離開才記錄。只在 sessionStorage 保存房間 ID，清單在開啟、視窗取得焦點及每 30 秒更新。 |
| 房間生命週期 | 可呼叫刪除 API，未排程清理 | 建立時初始化活躍時間，之後只有有效訊息延長期限。超過 24 小時即拒絕讀寫，排程先刪聊天紀錄，再刪房間。在線、閱讀及離房不延長期限。 |

**既有客戶端需調整。** 以純文字暱稱呼叫 `POST /api/user/createUser`，取得 `token`。對 `/api/rooms/**` 的 HTTP 請求與 STOMP CONNECT 訊框都要帶上 `Authorization: Bearer <token>`。移除對 `POST /api/rooms/deleteRoom` 的呼叫。

## 逐檔變更

以下路徑相對於各模組根目錄，點選可查看提交當時的檔案。

### 後端 · `OneToOneRealtimeTalk/demo/`

#### 新增檔案

| 路徑 | 變更內容 |
|---|---|
| [`README.md`](https://github.com/est716/RealTalkSystem/blob/527dd50878a5481f88a5fa225252c7feec149a43/OneToOneRealtimeTalk/demo/README.md) | 記錄角色憑證、STOMP 連線、房間規則與本機測試方式。 |
| [`src/main/java/com/example/demo/RoleAccess.java`](https://github.com/est716/RealTalkSystem/blob/527dd50878a5481f88a5fa225252c7feec149a43/OneToOneRealtimeTalk/demo/src/main/java/com/example/demo/RoleAccess.java) | 攔截房間 HTTP 請求與 STOMP 指令，驗證憑證並限制發送及訂閱目的地。 |
| [`src/main/java/com/example/demo/RoleSessions.java`](https://github.com/est716/RealTalkSystem/blob/527dd50878a5481f88a5fa225252c7feec149a43/OneToOneRealtimeTalk/demo/src/main/java/com/example/demo/RoleSessions.java) | 在記憶體管理角色、私密憑證與連線對應。支援重新整理後重連，定期清除失效角色。 |
| [`src/main/java/com/example/demo/RoomCleanup.java`](https://github.com/est716/RealTalkSystem/blob/527dd50878a5481f88a5fa225252c7feec149a43/OneToOneRealtimeTalk/demo/src/main/java/com/example/demo/RoomCleanup.java) | 每輪清理結束 60 秒後再執行，委派房間服務刪除過期房間及紀錄。 |
| [`src/test/java/com/example/demo/RoleSessionsTest.java`](https://github.com/est716/RealTalkSystem/blob/527dd50878a5481f88a5fa225252c7feec149a43/OneToOneRealtimeTalk/demo/src/test/java/com/example/demo/RoleSessionsTest.java) | 涵蓋同名角色、UUID 無法作為憑證、舊連線延遲斷開、重連與期限。 |
| [`src/test/java/com/example/demo/RoomLifecycleTest.java`](https://github.com/est716/RealTalkSystem/blob/527dd50878a5481f88a5fa225252c7feec149a43/OneToOneRealtimeTalk/demo/src/test/java/com/example/demo/RoomLifecycleTest.java) | 使用獨立 MongoDB 資料庫驗證 24 小時邊界、有效發言、過期拒寫與歷史清除。 |

#### 修改檔案

| 路徑 | 變更內容 |
|---|---|
| [`src/main/java/com/example/demo/ChatController.java`](https://github.com/est716/RealTalkSystem/blob/527dd50878a5481f88a5fa225252c7feec149a43/OneToOneRealtimeTalk/demo/src/main/java/com/example/demo/ChatController.java) | 從連線取得發送者，將訊息交由服務儲存後廣播，移除訊息內容的主控台輸出。 |
| [`src/main/java/com/example/demo/ChatRoomService.java`](https://github.com/est716/RealTalkSystem/blob/527dd50878a5481f88a5fa225252c7feec149a43/OneToOneRealtimeTalk/demo/src/main/java/com/example/demo/ChatRoomService.java) | 移除 10 秒更新間隔，改為每次寫入訊息後更新活躍時間。查詢排除過期房間，發言與清理共用房間鎖。 |
| [`src/main/java/com/example/demo/RealTalkApplication.java`](https://github.com/est716/RealTalkSystem/blob/527dd50878a5481f88a5fa225252c7feec149a43/OneToOneRealtimeTalk/demo/src/main/java/com/example/demo/RealTalkApplication.java) | 啟用排程並注入可替換的時鐘，讓測試能控制時間。 |
| [`src/main/java/com/example/demo/RoomController.java`](https://github.com/est716/RealTalkSystem/blob/527dd50878a5481f88a5fa225252c7feec149a43/OneToOneRealtimeTalk/demo/src/main/java/com/example/demo/RoomController.java) | 移除公開的刪除房間端點及請求物件，保留建立、列表與歷史查詢。 |
| [`src/main/java/com/example/demo/UserController.java`](https://github.com/est716/RealTalkSystem/blob/527dd50878a5481f88a5fa225252c7feec149a43/OneToOneRealtimeTalk/demo/src/main/java/com/example/demo/UserController.java) | 建立角色改由角色服務處理，回傳 UUID、暱稱與私密憑證。 |
| [`src/main/java/com/example/demo/WebSocketConfig.java`](https://github.com/est716/RealTalkSystem/blob/527dd50878a5481f88a5fa225252c7feec149a43/OneToOneRealtimeTalk/demo/src/main/java/com/example/demo/WebSocketConfig.java) | 註冊 STOMP 入站攔截器，保留原有連線端點與心跳設定。 |
| [`src/main/java/com/example/demo/models/ChatMessage.java`](https://github.com/est716/RealTalkSystem/blob/527dd50878a5481f88a5fa225252c7feec149a43/OneToOneRealtimeTalk/demo/src/main/java/com/example/demo/models/ChatMessage.java) | 移除沿用客戶端身分與訊息 ID 的複製方法。 |
| [`src/main/java/com/example/demo/models/User.java`](https://github.com/est716/RealTalkSystem/blob/527dd50878a5481f88a5fa225252c7feec149a43/OneToOneRealtimeTalk/demo/src/main/java/com/example/demo/models/User.java) | 改用 Java record 表示公開的 UUID 與暱稱。 |
| [`src/test/java/com/example/demo/DemoApplicationTests.java`](https://github.com/est716/RealTalkSystem/blob/527dd50878a5481f88a5fa225252c7feec149a43/OneToOneRealtimeTalk/demo/src/test/java/com/example/demo/DemoApplicationTests.java) | 在啟動測試中關閉房間清理，避免影響既有資料。 |

### 前端 · `OneToOneRealtimeTalkClient/client/`

#### 新增檔案

| 路徑 | 變更內容 |
|---|---|
| [`public/orbit.svg`](https://github.com/est716/RealTalkSystem/blob/527dd50878a5481f88a5fa225252c7feec149a43/OneToOneRealtimeTalkClient/client/public/orbit.svg) | 新增星球標誌及網站圖示。 |
| [`public/world.svg`](https://github.com/est716/RealTalkSystem/blob/527dd50878a5481f88a5fa225252c7feec149a43/OneToOneRealtimeTalkClient/client/public/world.svg) | 新增歡迎頁的星球與角色插圖。 |
| [`src/recent.js`](https://github.com/est716/RealTalkSystem/blob/527dd50878a5481f88a5fa225252c7feec149a43/OneToOneRealtimeTalkClient/client/src/recent.js) | 在分頁內保存房間 ID，依最近離開順序去重，排除無效房間。 |
| [`src/session.js`](https://github.com/est716/RealTalkSystem/blob/527dd50878a5481f88a5fa225252c7feec149a43/OneToOneRealtimeTalkClient/client/src/session.js) | 集中管理角色憑證、HTTP 驗證、STOMP 連線、重連與訊息收發。 |
| [`src/theme.css`](https://github.com/est716/RealTalkSystem/blob/527dd50878a5481f88a5fa225252c7feec149a43/OneToOneRealtimeTalkClient/client/src/theme.css) | 統一配色、表單、對話框與手機版配置。 |
| [`tests/recent.test.js`](https://github.com/est716/RealTalkSystem/blob/527dd50878a5481f88a5fa225252c7feec149a43/OneToOneRealtimeTalkClient/client/tests/recent.test.js) | 驗證近期清單的排序、去重、失效移除及分頁儲存清空。 |

#### 修改檔案

| 路徑 | 變更內容 |
|---|---|
| [`README.md`](https://github.com/est716/RealTalkSystem/blob/527dd50878a5481f88a5fa225252c7feec149a43/OneToOneRealtimeTalkClient/client/README.md) | 補充前端啟動、建置、近期加入及測試方法。 |
| [`index.html`](https://github.com/est716/RealTalkSystem/blob/527dd50878a5481f88a5fa225252c7feec149a43/OneToOneRealtimeTalkClient/client/index.html) | 設定繁體中文、頁面標題與星球圖示。 |
| [`package-lock.json`](https://github.com/est716/RealTalkSystem/blob/527dd50878a5481f88a5fa225252c7feec149a43/OneToOneRealtimeTalkClient/client/package-lock.json) | 鎖定新增依賴的版本及完整性資訊。 |
| [`package.json`](https://github.com/est716/RealTalkSystem/blob/527dd50878a5481f88a5fa225252c7feec149a43/OneToOneRealtimeTalkClient/client/package.json) | 加入 @stomp/stompjs 和 @lucide/vue，支援即時通訊與介面圖示。 |
| [`src/MainPage.vue`](https://github.com/est716/RealTalkSystem/blob/527dd50878a5481f88a5fa225252c7feec149a43/OneToOneRealtimeTalkClient/client/src/MainPage.vue) | 依角色狀態顯示入口或功能頁，加入連線狀態及使用說明。 |
| [`src/RoomPage.vue`](https://github.com/est716/RealTalkSystem/blob/527dd50878a5481f88a5fa225252c7feec149a43/OneToOneRealtimeTalkClient/client/src/RoomPage.vue) | 改用 STOMP 收發、合併歷史訊息並去重，加入發言者短碼、新訊息提示及過期離房處理。 |
| [`src/StartPage.vue`](https://github.com/est716/RealTalkSystem/blob/527dd50878a5481f88a5fa225252c7feec149a43/OneToOneRealtimeTalkClient/client/src/StartPage.vue) | 將單一加入按鈕改為大廳，提供搜尋、建立房間、依活躍時間排序及近期加入分頁。 |
| [`src/WelComePage.vue`](https://github.com/est716/RealTalkSystem/blob/527dd50878a5481f88a5fa225252c7feec149a43/OneToOneRealtimeTalkClient/client/src/WelComePage.vue) | 整合匿名角色表單，支援自訂及隨機暱稱。 |
| [`src/router/index.js`](https://github.com/est716/RealTalkSystem/blob/527dd50878a5481f88a5fa225252c7feec149a43/OneToOneRealtimeTalkClient/client/src/router/index.js) | 入口導向 /startPage，新增 /recent，進入聊天室時要求提供房間 ID。 |
| [`vite.config.js`](https://github.com/est716/RealTalkSystem/blob/527dd50878a5481f88a5fa225252c7feec149a43/OneToOneRealtimeTalkClient/client/vite.config.js) | 代理 HTTP 與 WebSocket 到後端 8080，改由環境變數控制 Vue DevTools。 |

## 提交前驗證紀錄

| 項目 | 結果 |
|---|---|
| 建置與自動化測試 | Gradle 與 Vite 建置成功。後端 3 項、前端 1 項測試全數通過。 |
| 瀏覽器通訊 | 兩個同名角色完成建房、搜尋、雙向收發、重新整理、離房與重新加入。短暫斷線後補回測試訊息。 |
| 權限 | 未提供憑證時房間列表回傳 401。帶有效憑證呼叫舊刪除端點回傳 404。偽造的發送者欄位未被採用。 |
| 歷史紀錄 | 連續發送 52 筆，查詢取得最新 50 筆且順序正確。 |
| 過期清理 | 在獨立資料庫把最後活躍時間調至 25 小時前，確認房間從大廳與近期清單消失、在線角色離房、排程刪除房間與訊息集合。 |

## 部署與限制

- 驗證採用 Vite 開發代理。後端既有靜態網頁未更新，正式部署須另行建置並提供新版前端，配置 API、WebSocket 及前端路由轉送。
- 角色與房間鎖保存在單一後端實例。後端重啟會使角色失效。訊息寫入與活躍時間更新分兩次執行，未保證兩者同時成功。
- 前述瀏覽器與整合驗證為提交前實測，未納入此提交的自動化套件。尚未驗證多人高負載、長時間運行或正式部署環境。
