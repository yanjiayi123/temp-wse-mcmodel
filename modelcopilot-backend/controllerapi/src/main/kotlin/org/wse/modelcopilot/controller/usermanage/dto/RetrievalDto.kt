package org.wse.modelcopilot.controller.usermanage.dto

/**
 * 密码找回接口的请求体
 * @property name 用户名
 * @property pwd 加密后的新密码
 * @property email 用户邮箱
 */
data class RetrievalDto (
    val name: String = "name",
    val pwd: String = "pwd",
    val email: String = "email"
)