package org.wse.modelcopilot.user

import org.jetbrains.exposed.dao.id.EntityID
import org.jetbrains.exposed.sql.javatime.datetime
import java.time.LocalDateTime
import org.jetbrains.exposed.dao.id.LongIdTable

/**
 * 用户表结构定义
 * 使用Exposed DSL定义数据库表结构
 */
object UserTable : LongIdTable("users") {
    // 用户ID（主键，自增长）由父类 LongIdTable 自动提供
    // 用户名（唯一索引，最大50字符）
    val username = varchar("username", 50).uniqueIndex()
    // 密码（加密存储，最大100字符）
    val password = varchar("password", 100)
    // 电子邮箱（可为空，最大100字符）
    val email = varchar("email", 100).nullable()
    // 创建时间（自动设置当前时间）
    val createdAt = datetime("created_at").clientDefault { LocalDateTime.now() }
}

/**
 * 用户数据类
 * @property id 用户唯一标识
 * @property username 登录用户名
 * @property password 加密后的密码
 * @property email 可选电子邮箱
 * @property createdAt 账户创建时间
 */
data class User(
    val id: EntityID<Long>,
    val username: String,
    val password: String,
    val email: String?,
    val createdAt: LocalDateTime
)