package org.wse.modelcopilot.user.tables

import org.bson.codecs.pojo.annotations.BsonId
import org.bson.codecs.pojo.annotations.BsonProperty
import org.bson.types.ObjectId
import java.time.Instant

enum class UserLevel { NORMAL, VIP }
enum class ThemeMode { DARK, LIGHT }
enum class InterfaceLang { EN, ZH }

data class ProgrammingLanguagePreference(
    val language: String,
    val version: String
)

data class ExtensionPreference(
    val element: String,
    val extend: Boolean
)

data class UserPreferences(
    val theme: ThemeMode = ThemeMode.DARK,
    val programmingLang: MutableList<ProgrammingLanguagePreference> = mutableListOf(),
    val interfaceLang: InterfaceLang = InterfaceLang.EN,
    val defaultExtensions: MutableList<ExtensionPreference> = mutableListOf() // 用户默认画图展开设置
)

/**
 * 用户数据类
 * @property id 用户唯一标识
 * @property name 登录用户名
 * @property pwd 加密后的密码
 * @property email 电子邮箱
 * @property createdAt 账户创建时间
 * @property level 账户权限等级
 * @property preferences 账户偏好设置
 */
data class User(
    @BsonId @BsonProperty("_id")
    val id: ObjectId? = null,
    val name: String,
    val pwd: String,
    val email: String,
    val createdAt: Instant = Instant.now(),
    val level: UserLevel = UserLevel.NORMAL,
    val preferences: UserPreferences = UserPreferences()
)