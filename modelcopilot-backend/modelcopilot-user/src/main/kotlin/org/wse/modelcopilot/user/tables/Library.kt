package org.wse.modelcopilot.user.tables

import org.bson.codecs.pojo.annotations.BsonId
import org.bson.codecs.pojo.annotations.BsonProperty
import org.bson.types.ObjectId

/**
 * 自定义库文件类
 * @property id 库文件唯一标识
 * @property userId 库文件所属用户
 * @property name 登录用户名
 * @property content 库文件内容
 * @property alive 是否使用库文件
 */
data class Library(
    @BsonId @BsonProperty("_id")
    val id: ObjectId = ObjectId(), // 数据库自行分配
    val userId: String,
    val name: String,
    val content: String = "",
    val alive: Boolean = true
)