package org.wse.modelcopilot.controller.usermanage.dto

import org.bson.types.ObjectId
import org.wse.modelcopilot.user.tables.ExtensionPreference

/**
 * 项目文件增删改接口请求体
 * @property action 操作类型add/delete/modify
 * @property projectId 项目id
 * @property fileId 文件节点id
 * @property type 节点类型file/folder
 * @property parents 父节点id
 * @property children 子节点id
 * @property filePath 文件路径
 * @property content 文件内容
 * @property language 文件编程语言
 * @property version 编程语言版本
 * @property extensions 画图扩展选项
 */
data class ProjectFileDto (
    val action: String? = null,
    val projectId: String? = null,
    val fileId: String? = null,
    val type: String? = null,
    val parents: MutableList<String> = mutableListOf(),
    val children: MutableList<String> = mutableListOf(),
    val filePath: String? = null,
    val content: String? = null,
    val language: String? = null,
    val version: String? = null,
    val extensions: MutableList<ExtensionPreference> = mutableListOf()
)