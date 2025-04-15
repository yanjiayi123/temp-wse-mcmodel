package org.wse.modelcopilot.controller.usermanage.dto

import org.wse.modelcopilot.user.tables.ExtensionPreference

/**
 * 项目文件增删改接口请求体
 * @property action 操作类型add/delete/modify
 * @property projectId 项目id
 * @property filePath 文件路径
 * @property content 文件内容
 * @property language 文件编程语言
 * @property version 编程语言版本
 * @property extensions 画图扩展选项
 */
data class ProjectFileDto (
    val action: String,
    val projectId: String?,
    val filePath: String?,
    val content: String?,
    val language: String?,
    val version: String?,
    val extensions: MutableList<ExtensionPreference>?
)