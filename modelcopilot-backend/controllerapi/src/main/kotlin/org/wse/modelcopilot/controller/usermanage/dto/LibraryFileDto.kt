package org.wse.modelcopilot.controller.usermanage.dto

/**
 * 库文件增删改接口请求体
 * @property action 操作类型add/delete/modify
 * @property id 库文件id
 * @property name 库文件名字
 * @property content 库文件内容
 * @property alive 库文件是否激活
 */
data class LibraryFileDto (
    val action: String? = "add",
    val id: String? = null,
    val name: String? = "name",
    val content: String? = "content",
    val alive: Boolean? = false
)