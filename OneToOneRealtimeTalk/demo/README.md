# 匿名聊天室後端

## 角色與連線

1. 以 POST /api/user/createUser 傳送 text/plain 名稱。回應包含 uuid、name、token。名稱可重複，公開 UUID 無法用來驗證身分。
2. 前端將回應保留在 sessionStorage。所有 /api/rooms/**、/api/tags 及 /api/tags/** 請求及 /chatroom 的 STOMP CONNECT frame 都要帶 Authorization: Bearer <token>。請勿把 token 放入網址。正式環境使用 HTTPS 和 WSS。
3. 建立角色後 60 秒內連線，停留大廳也要保持 STOMP 連線並啟用心跳。切換房間時只更換訂閱。重新整理後用原 token 重新連線。伺服器偵測到斷線後保留 60 秒，以容許重新整理。憑證失效或後端重啟後須重建角色。

## 房間與訊息

- GET /api/tags 取得正式標籤。POST /api/tags/proposals 傳送 `{"name":"桌遊"}` 匿名送審，通過後才可選用。
- POST /api/rooms/createRoom 傳送 `{"roomName":"大廳","tagIds":["正式標籤的 UUID"]}`。必須有 1 至 3 個不同的正式標籤 ID。
- GET /api/rooms/getRoomList 取得有效房間。
- GET /api/rooms/getChatRoomRecord/{roomId} 取得最新 50 則訊息，最新在前。
- 訂閱 /topic/{roomId}，向 /app/chat/{roomId} 發送 application/json 格式的 {"content":"你好"}。伺服器決定發送者、訊息 ID 與時間。
- 超過 24 小時未發言的房間無法讀寫。每分鐘清理過期房間及紀錄，沒有手動刪除 API。角色消失後，歷史訊息仍含當時的名稱和 UUID。

目前採單一後端實例，角色與房間鎖保存在記憶體。MongoDB 寫入訊息與更新活躍時間分兩步執行。請使用專用資料庫，啟動前確認清理範圍。

## 測試

使用 JDK 21，先啟動本機 MongoDB，再執行以下指令。房間生命週期測試使用獨立隨機資料庫並於結束後清除。

```bash
SPRING_DATA_MONGODB_URI=mongodb://127.0.0.1:27017/realtalk_test bash gradlew test
```

## 將新版網頁打包進 Spring Boot

從儲存庫根目錄執行下列步驟。前端更新時先重新產生靜態檔，並將後端的 `src/main/resources/static/dist/` 變更一起提交。這個目錄只放建置產物，`build:server` 會清空目錄後重新輸出。

```bash
cd OneToOneRealtimeTalkClient/client
npm ci
npm run build:server
cd ../../OneToOneRealtimeTalk/demo
bash gradlew clean build
java -jar build/libs/demo-0.0.1-SNAPSHOT.jar
```

MongoDB 須先啟動。啟動後由同一個 Spring Boot 服務提供網頁、API 和 STOMP，不需要另外啟動 Vite。重新打包前請先停止使用同一路徑 JAR 的程序，或將 JAR 複製到獨立位置後再執行。

## 歷史訊息與資料庫升級

`GET /api/rooms/{roomId}/messages` 使用原有 Bearer 憑證，每頁至多 50 筆，回傳 `{ "messages": [...], "hasMore": true }`。以時間、MongoDB ObjectId 作為複合排序鍵。游標只需帶該房間的訊息 ID，伺服器會查出完整時間。

| 查詢 | 回傳順序 |
|---|---|
| 無參數 | 最新一頁，新到舊 |
| `?before=最舊訊息ID` | 嚴格早於該筆，新到舊 |
| `?after=最新訊息ID` | 嚴格晚於該筆，舊到新 |
| `?after=start` | 原本空房斷線重連時，從第一筆開始，舊到新 |

若 hasMore 為 true，使用回應末筆 ID 繼續同方向查詢。兩個參數互斥。無效或跨房間游標回傳 400，過期房間回傳 404。舊的 getChatRoomRecord 仍回傳陣列。

### MongoDB

- `chat_rooms` 保存房間與活躍時間。所有新訊息寫入 `chat_messages`，索引為 `roomId ASC, timestamp DESC, _id DESC`。過期清理依房間 ID 移除訊息。
- `users` 僅保存 UUID、暱稱與 expiresAt。每 30 秒更新存活角色並清理失效角色。若程序異常停止，MongoDB TTL 會在租期到期後清理，實際時間取決於背景掃描。token 僅在伺服器記憶體與瀏覽器分頁內。舊 main 沒有 expiresAt 的文件不會被 TTL 清除。
- 更新前請備份並停止舊版寫入。啟動時掃描舊版 `chat_messages_{UUID}`，透過 MongoDB $merge 匯入 roomId 相符的訊息，保留原有 _id，遇到相同 _id 保留目標資料。舊集合保留到房間過期一併清除。重啟會重新掃描，需預留空間及索引建立、讀寫和列舉集合的權限。
- 舊集合不會收到新版訊息。若要回退至舊版，須先處理切換後新增的歷史紀錄。

## 後端程式導覽

- `RoleController` 處理角色請求，`RoleSessionRegistry` 保存角色工作階段，`RoleAccessInterceptor` 檢查請求的角色身分。
- `RoomController` 與 `ChatMessageController` 分別處理聊天室和訊息請求。追查歷史訊息分頁時，可搭配 `ChatRoomService` 和 `MessageHistoryIntegrationTest` 閱讀。
- `RoomExpirationScheduler` 定期觸發過期清理。`RoomSubscriptionCounter` 統計訂閱數，同一角色的多筆訂閱可能分別計入。

## 標籤審核

直接開啟 `/admin/tag-reviews`，使用獨立帳號 `RealTalkAdmin` 登入。後台僅能審核標籤，無管理員註冊或聊天室管理功能。一般角色的 Bearer 憑證不適用於審核 API。

預設暫用密碼僅供本機測試。公開服務前請透過部署平台的機密設定，將 `REVIEWER_PASSWORD_HASH` 設為強密碼的 BCrypt 雜湊並重新啟動，勿將明文放入版本庫。後端使用 Spring Security 工作階段和 CSRF 防護。

啟動時自動補齊 18 個基本標籤。已核准但尚未發布的提案會每 30 秒重試。舊房間沒有標籤仍可使用至自然過期。請同步部署新版前後端。
