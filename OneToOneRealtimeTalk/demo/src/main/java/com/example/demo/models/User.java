package com.example.demo.models;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

/** 供訊息與暫存角色共用的公開資料。UUID 對應 MongoDB 的 _id，私密憑證不寫入此模型。 */
@Document(collection = "users")
public record User(@Id String uuid, String name) {}
