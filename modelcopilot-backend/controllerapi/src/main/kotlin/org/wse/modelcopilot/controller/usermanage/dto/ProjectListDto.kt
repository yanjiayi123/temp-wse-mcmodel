package org.wse.modelcopilot.controller.usermanage.dto

/**
 * 历史项目列表元素
 * @property id 项目id
 * @property name 项目名
 * @property createdAt 项目创建时间
 */
data class ProjectListItem (
    val id: String = "id",
    val name: String = "name",
    val createdAt: Long = 0
)

/**
 * 历史项目接口返回体
 * @property projects 项目列表
 * @property message 报错信息
 */
data class ProjectListDto (
    var projects: MutableList<ProjectListItem> = mutableListOf(),
    var message: String? = null
)