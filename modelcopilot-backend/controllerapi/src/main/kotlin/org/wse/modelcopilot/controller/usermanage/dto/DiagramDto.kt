package org.wse.modelcopilot.controller.usermanage.dto

import org.wse.modelcopilot.db.tables.ViewType

/**
 * 项目图片增删改接口请求体
 * @property action 操作类型add/delete/modify
 * @property projectId 项目id
 * @property diagramId 图片id
 * @property filePath 图片所属文件路径
 * @property struPath 图片所属文件内结构
 * @property createdAt 图片创建时间
 * @property data 图片svg字符串
 * @property viewType 图片视图类型
 */
data class DiagramDto (
    val action: String? = null,
    val projectId: String? = null,
    val diagramId: String? = null,
    val filePath: String? = null,
    val struPath: String? = null,
    val createdAt: Long? = null,
    val data: String? = null,
    val viewType: ViewType = ViewType.GENERAL
)