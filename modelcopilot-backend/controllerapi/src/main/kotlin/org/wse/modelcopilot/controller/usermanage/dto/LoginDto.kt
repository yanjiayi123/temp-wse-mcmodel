package org.wse.modelcopilot.controller.usermanage.dto

/**
 * 登录接口的请求体
 * @property name 用户名
 * @property pwd 加密后的用户密码
 */
data class LoginDto (
    val name: String = "name",
    val pwd: String = "pwd"
)