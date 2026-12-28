package com.example.demo.databaseconfig;

import com.example.demo.models.User;
import java.time.Instant;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.*;

/** 只暫存匿名角色的公開資料與清理時間，憑證驗證由 RoleSessionRegistry 負責。 */
@RequiredArgsConstructor
class UserStorage {
    private final MongoTemplate mongo;

    /** 以 UUID 作為文件識別碼，同名角色仍能分別運作。 */
    void create(User user, Instant deadline) {
        mongo.upsert(Query.query(Criteria.where("uuid").is(user.uuid())),
                Update.update("name", user.name()).set("expiresAt", deadline), User.class);
    }

    /** 只更新仍存在的角色，並刪除超過重連期限的角色資料。 */
    void maintain(List<String> live, List<String> gone, Instant deadline) {
        if (!live.isEmpty()) mongo.updateMulti(Query.query(Criteria.where("uuid").in(live)),
                Update.update("expiresAt", deadline), User.class);
        if (!gone.isEmpty()) mongo.remove(Query.query(Criteria.where("uuid").in(gone)), User.class);
    }
}
