package org.wse.modelcopilot.user.tables

import org.bson.codecs.pojo.annotations.BsonId
import org.bson.codecs.pojo.annotations.BsonProperty
import org.bson.types.ObjectId
import java.util.Date

// 用户反馈数据模型，图片存储为GridFS文件id

data class Feedback(
    @BsonId @BsonProperty("_id")
    val id: ObjectId = ObjectId(), // 数据库自行分配
    val userId: String,
    val email: String,
    val text: String,
    val image: ByteArray? = null,
    val createdAt: Date = Date()
) 