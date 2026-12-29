# RealTalkSystem 聊天室標籤設計 v1.0

基準為本地 work 分支 9f99772。實作分支為 feature/room-tags。

## 1. 使用規則

- 每間新聊天室必須有 1 至 3 個相異、已通過審核的標籤。
- 篩選採 AND。房間可以有額外標籤，但必須包含使用者選取的每一個標籤。
- 匿名角色可以提案。審核員只能查看待審提案、通過或駁回。通過後才寫入正式標籤集合。

## 2. 建房與篩選流程

```mermaid
flowchart TD
  A[開啟建立聊天室] --> B[讀取正式標籤]
  B --> C{有合適的標籤嗎}
  C -->|無| D[提交提案並保留建房表單]
  D --> E[審核通過後重新整理標籤]
  E --> B
  C -->|有| F[填寫房名並選取一至三個標籤]
  F --> G{後端驗證數量、唯一性與正式標籤 ID}
  G -->|不符| H[保留輸入並指出錯誤]
  H --> B
  G -->|符合| I[寫入房間與標籤 ID 並進入聊天室]
```

選滿三個時停用其他未選項，已選項仍可取消。後端一次批次核對所有 ID，拒絕空值、重複、未知或未核准的 ID。提案不會自動選取或建立聊天室。啟動時載入預先核准的基本標籤。

```mermaid
flowchart LR
  A[取得全部有效房間] --> B[以完整清單清除已失效的近期紀錄]
  B --> C[依頁面選擇全部或近期房間]
  C --> D[套用房名搜尋]
  D --> E[保留包含全部已選標籤的房間]
  E --> F[維持原排序並顯示結果]
```

沿用 RoomLobbyPage 的完整清單與 30 秒輪詢，前端以 ID 比對。切換篩選不寫入近期紀錄，也不影響 ChatRoomPage 的房間存活檢查。清空標籤後保留房名搜尋。篩選選滿三個後提示已達房間可容納的上限。

| 房間 | 標籤 | 選音樂 | 選音樂＋電影 |
|---|---|---|---|
| A | 音樂、電影、遊戲 | 顯示 | 顯示 |
| B | 音樂 | 顯示 | 隱藏 |
| C | 電影 | 隱藏 | 隱藏 |
| 舊房間 | 無 | 隱藏 | 隱藏 |

不選標籤時四間皆可見。既有無標籤房間照原生命週期運作，無須指定虛構標籤。超過 24 小時沒有新訊息仍清除房間和紀錄，正式標籤保留。篩選、提案、審核均不延長房間壽命。

## 3. 提案與審核流程

```mermaid
flowchart TD
  A[匿名角色提交標籤名稱] --> B[驗證角色、頻率與名稱格式]
  B --> C{已存在或待審中}
  C -->|是| D[提示使用既有標籤或等待審核]
  C -->|否| E[只寫入待審提案]
  E --> F[審核員登入專用頁面]
  F --> G{對待審項目提交決定}
  G -->|駁回| H[標為駁回且不發布]
  G -->|通過| I[原子更新為已核准待發布]
  I --> J[依唯一名稱寫入正式標籤]
  J -->|成功或已存在| K[記錄正式 ID 並完成提案]
  J -->|暫時失敗| L[保留核准決定並由系統重試]
  L --> J
```

- 名稱採 Unicode NFKC 正規化，去除首尾空白、合併連續空白，限制 1 至 20 個 Unicode 碼位，拒絕控制字元。顯示保留大小寫，比對忽略英文字母大小寫。前後台都以純文字呈現。
- 提案不保存角色 UUID、暱稱或房間 ID。角色關閉分頁後提案仍有效。以現有角色工作階段做短期頻率限制，駁回後允許重新提案。
- 審核頁獨立入口 /admin/tag-reviews，不經匿名角色建立畫面。使用獨立審核員登入、伺服器工作階段及 CSRF 防護。後端逐次檢查權限，匿名角色憑證無審核權。未登入回 401、無權限回 403。頁面只列名稱、提出時間及通過／駁回按鈕，沒有聊天紀錄、房間管理、直接新增或修改標籤功能。
- 僅待審狀態可被決定。兩人同時操作時由首個條件更新成功者生效，另一人收到 409 並重新整理。核准後先保存決定，再發布，避免單機 MongoDB 必須支援跨集合交易。重試使用相同名稱鍵，不能產生第二筆正式標籤。

## 4. Class Diagram

箭頭表示呼叫或依賴。聊天室只依賴正式標籤查詢，無須知道審核流程。

```mermaid
classDiagram
  class RoomController {
    +createRoom(request)
    +getRoomList()
  }
  class ChatRoomService {
    +createRoom(name, tagIds)
    +getRoomList()
  }
  class ChatRoom {
    +String id
    +String name
    +List~String~ tagIds
    +LocalDateTime lastActiveAt
  }
  class TagCatalogService {
    +listApproved()
    +requireApproved(tagIds)
  }
  class TagController {
    +listApproved()
    +propose(name)
  }
  class TagProposalService {
    +submit(name)
  }
  class TagReviewController {
    +listPending()
    +decide(proposalId, decision)
  }
  class TagReviewService {
    +listPending()
    +decide(proposalId, decision)
    +retryPublication()
  }
  class TagProposal {
    +String id
    +String displayName
    +String nameKey
    +ReviewStatus status
    +Instant submittedAt
    +Instant reviewedAt
    +String tagId
  }
  class Tag {
    +String id
    +String displayName
    +String nameKey
    +Instant approvedAt
  }
  RoomController --> ChatRoomService
  ChatRoomService --> ChatDatabaseFacade
  ChatDatabaseFacade --> RoomStorage
  RoomStorage --> ChatRoom
  ChatRoomService --> TagCatalogService
  ChatRoom "0..*" --> "1..3" Tag : 新房以 ID 引用
  RoleAccessInterceptor ..> TagController : 驗證匿名角色
  TagController --> TagCatalogService
  TagController --> TagProposalService
  TagCatalogService --> TagStorage
  TagSeedInitializer --> TagStorage : 初始化預先核准的標籤
  TagProposalService --> TagStorage : 查重
  TagProposalService --> TagProposalStorage
  ReviewerSecurityConfig ..> TagReviewController : 限審核員
  TagReviewController --> TagReviewService
  TagReviewService --> TagProposalStorage
  TagReviewService --> TagStorage : 核准後發布
  TagProposalStorage --> TagProposal
  TagStorage --> Tag
  TagProposal --> "0..1" Tag : 發布結果
```

| 類別／元件 | 變更與職責 |
|---|---|
| RoomController、ChatRoomService、ChatRoom | 修改建房請求、儲存與清單摘要 RoomSummary，新增 tagIds。原有閒置時間計算保留 |
| ChatDatabaseFacade、RoomStorage | 沿用房間讀寫，不負責提案與審核 |
| RoleAccessInterceptor | 現行僅保護房間 API，擴充至一般標籤 API |
| TagController、TagCatalogService、TagProposalService | 新增一般使用者入口、正式標籤查詢與提案驗證 |
| ReviewerSecurityConfig、TagReviewController、TagReviewService | 新增審核員權限邊界、審核入口、決策與發布重試 |
| TagStorage、TagProposalStorage | 分開處理正式集合與提案集合的查詢、唯一性及條件更新 |
| RoomLobbyPage、TagPicker、TagProposalForm | 修改大廳，新增共用多選元件與提案表單。建房選擇與篩選條件各自保存 |
| TagReviewPage | 新增獨立審核頁，使用專用 API 用戶端，避免沿用匿名角色憑證 |

## 5. 資料與 API 契約

| MongoDB 集合 | 設計 |
|---|---|
| chat_rooms | 新增 tagIds 陣列。舊文件缺欄位時讀為空陣列 |
| tag_proposals | 保存提案及審核狀態。待審及已核准待發布共用 activeKey 稀疏唯一索引，值取自 nameKey。依狀態及提交時間查詢 |
| tags | 只存已核准標籤。nameKey 唯一索引防止重複發布 |

| 方法與路徑 | 身分及行為 |
|---|---|
| GET /api/tags | 匿名角色取得正式 ID 與顯示名稱。開啟選單或重新整理時更新 |
| POST /api/tags/proposals | 匿名角色送出名稱。成功回 202，格式錯誤 400、重複 409、過於頻繁 429 |
| POST /api/rooms/createRoom | 原有 roomName 加必填 tagIds，無效時回 400 且不建立房間 |
| GET /api/rooms/getRoomList | 回傳完整有效房間及 tagIds。每次重新整理房間時同步取得標籤清單 |
| GET /api/admin/tag-reviews | 審核員取得分頁待審清單 |
| POST /api/admin/tag-reviews/{id}/decision | 審核員提交通過或駁回。已處理回 409，發布待重試回 202 |

建房契約有變動，前後端需同步部署，舊頁面未提供 tagIds 時回 400，需重新整理頁面。正式標籤首版不提供改名或刪除。

## 6. 驗收條件

1. 建房選 1、2、3 個有效標籤成功。0、4、重複、偽造或待審 ID 均拒絕，直接呼叫 API 也適用。
2. 對照第 2 節表格驗證 AND、清空篩選、房名搜尋與近期加入。篩選隱藏的房間清除條件後仍在近期清單。
3. 待審與駁回名稱不得出現在正式選單。核准後可選，同名併發提案、重複按通過、發布中斷再啟動均只產生一個正式標籤。
4. 一般角色直接呼叫審核 API 必須失敗。審核員沒有額外聊天室權限。
5. 房間過期連同訊息刪除，共用標籤及其他房間不受影響。

## 7. 已確認的五項決議

1. 後台採固定管理員帳號 RealTalkAdmin，暫不提供管理員申請或註冊。ReviewerSecurityConfig 在後端固定帳號與指定暫用密碼的 BCrypt 雜湊，前端與文件不保存明文。僅限測試，公開部署前須更換弱密碼。可登入、登出及審核標籤。
2. 由專案負責人預先核准基本標籤。TagSeedInitializer 在唯一索引就緒後依 nameKey 只補缺項，重啟不重複插入或變更既有 ID。一般使用者提出的新標籤仍須審核。
3. 舊房間維持無標籤，依最後活躍時間自然到期。
4. 標籤申請不保存申請者身分，後台不顯示申請者資訊。
5. 駁回後可同名重新申請，建立新提案並保留原決定。

## 8. 首批已核准興趣標籤

電影、影集、音樂、動漫、漫畫、遊戲、旅遊、登山、露營、球類、健身、跑步、攝影、繪畫、手作、美食、閱讀、寵物。

驗收時連續啟動兩次，檢查首批標籤數量與 ID 不變。建立首間聊天室時即可選用。確認一般角色不能登入後台，駁回後同名提案可重新送審且不帶身分欄位。
