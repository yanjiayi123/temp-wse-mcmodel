package org.wse.modelcopilot.db.tables

import org.bson.codecs.pojo.annotations.BsonId
import org.bson.codecs.pojo.annotations.BsonProperty
import org.bson.types.ObjectId
import java.time.Instant

// 用户权限等级(用于后续可能实现的会员功能区分预留)
enum class UserLevel { NORMAL, VIP }
// 界面颜色主题
enum class ThemeMode { DARK, LIGHT }
// 界面显示语言
enum class InterfaceLang { EN, ZH }

/**
 * 代码语言及其版本
 * @property language 代码语言
 * @property version 版本
 */
data class ProgrammingLanguagePreference(
    val language: String,
    val version: String
)

/**
 * 用户默认图片节点是否展开表
 * @property element 节点类型
 * @property extend 是否展开
 */
data class ExtensionPreference(
    val element: String,
    val extend: Boolean
)

/**
 * 用户个性化属性
 * @property theme 界面颜色属性
 * @property programmingLang 默认代码语言版本
 * @property interfaceLang 界面显示语言
 * @property defaultExtensions 默认图片节点是否展开
 */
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
    val id: ObjectId = ObjectId(), // 数据库自行分配
    val name: String,
    val pwd: String,
    val email: String,
    val createdAt: Instant = Instant.now(),
    val level: UserLevel = UserLevel.NORMAL,
    val preferences: UserPreferences = UserPreferences()
)