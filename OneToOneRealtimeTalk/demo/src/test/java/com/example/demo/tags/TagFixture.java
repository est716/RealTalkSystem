package com.example.demo.tags;

import java.time.Clock;
import java.util.List;
import org.springframework.data.mongodb.core.MongoTemplate;

/** 在整合測試自己的資料庫建立正式標籤，不依賴外部資料。 */
public class TagFixture {
    public final TagCatalogService catalog;
    public final List<String> ids;

    public TagFixture(MongoTemplate mongo) {
        var storage = new TagStorage(mongo);
        new TagSeedInitializer(storage, new TagProposalStorage(mongo), Clock.systemUTC()).initialize();
        catalog = new TagCatalogService(storage);
        ids = List.of(storage.list().getFirst().id());
    }
}
