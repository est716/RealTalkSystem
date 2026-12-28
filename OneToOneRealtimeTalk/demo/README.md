# 匿名聊天室後端

## 角色與連線

1. 以 POST /api/user/createUser 傳送 text/plain 名稱。回應包含 uuid、name、token。名稱可重複，公開 UUID 無法用來驗證身分。
2. 前端將回應保留在 sessionStorage。所有 /api/rooms/** 請求及 /chatroom 的 STOMP CONNECT frame 都要帶 Authorization: Bearer <token>。請勿把 token 放入網址。正式環境使用 HTTPS 和 WSS。
3. 建立角色後 60 秒內連線，停留大廳也要保持 STOMP 連線並啟用心跳。切換房間時只更換訂閱。重新整理後用原 token 重新連線。伺服器偵測到斷線後保留 60 秒，以容許重新整理。憑證失效或後端重啟後須重建角色。

## 房間與訊息

- POST /api/rooms/createRoom 傳送 {"roomName":"大廳"}。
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
