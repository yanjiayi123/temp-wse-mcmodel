package org.wse.modelcopilot.controller.usermanage.dto

import org.wse.modelcopilot.user.tables.UserLevel
import org.wse.modelcopilot.user.tables.UserPreferences

/**
 * 用户登录接口的返回体/信息修改接口的请求体
 * @property id 用户id(加密为token)
 * @property email 用户邮箱
 * @property level 用户等级
 * @property preferences 用户个性设置
 * @property message 报错信息
 */
data class UserDto (
    var id: String? = "id",
    var email: String? = "email",
    var level: UserLevel = UserLevel.NORMAL,
    var preferences: UserPreferences? = UserPreferences(),
    var message: String? = null
)