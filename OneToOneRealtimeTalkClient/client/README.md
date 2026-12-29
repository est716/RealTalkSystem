# client

This template should help get you started developing with Vue 3 in Vite.

## Recommended IDE Setup

[VSCode](https://code.visualstudio.com/) + [Volar](https://marketplace.visualstudio.com/items?itemName=Vue.volar) (and disable Vetur).

## Customize configuration

See [Vite Configuration Reference](https://vite.dev/config/).

## Project Setup

```sh
npm install
```

### Compile and Hot-Reload for Development

```sh
npm run dev
```

### Compile and Minify for Production

```sh
npm run build
```

## 近期加入

在前端目錄執行 `npm ci` 與 `npm run dev`。Vite 會將 API 和 STOMP 請求代理到本機 8080。建置時使用 `npm run build -- --outDir dist`，避免覆寫後端的靜態檔案。

成功進入聊天室後，按「離開聊天室」或透過站內導覽離開時，分頁會把房間 ID 加到 sessionStorage。最近離開的排在最前面，重複離開只更新順序。重新整理保留紀錄，關閉分頁後清除。後端不儲存角色的瀏覽紀錄。

大廳與「近期加入」頁面在開啟、視窗重新取得焦點及每 30 秒查詢有效房間。只在取得有效回應後清除失效項目。進入已失效的房間收到 404 時也會移除該筆紀錄。以 `node --test tests/recent.test.js` 驗證排序、去重、失效與清除。

## 歷史訊息

首次進房顯示最新 50 筆。往上捲至頂端或按「載入更早的訊息」會保留目前閱讀位置並載入前一頁。連線中斷後若角色仍有效，會從最後一筆訊息逐頁向後補齊，合併同期的 STOMP 訊息並依 ID 去重。重新整理頁面則重新載入最新 50 筆。

執行 `node --test tests/*.test.js` 驗證歷史訊息與近期清單。

## 前端程式導覽

從 `src/App.vue` 開始，依使用流程閱讀以下頁面。

1. `RoleEntryPage.vue` 讓使用者取名並建立匿名角色。
2. `RoomLobbyPage.vue` 提供建立、加入聊天室及查看近期加入紀錄的入口。
3. `ChatRoomPage.vue` 顯示即時訊息，並在使用者往上捲動時載入較早的訊息。

## 興趣標籤

建立聊天室時選取 1 至 3 個興趣。展開「找不到興趣？申請新標籤」可匿名送審，核准後重新整理即可選取。大廳和近期加入頁面可展開「興趣篩選」，只顯示同時包含全部選取標籤且符合房名搜尋的房間。清除篩選不會刪除近期紀錄。

審核員直接開啟 `/admin/tag-reviews`。獨立入口不會建立或復用匿名角色的 WebSocket 連線。
