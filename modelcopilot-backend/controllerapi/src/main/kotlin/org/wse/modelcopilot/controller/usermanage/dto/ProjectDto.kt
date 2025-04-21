package org.wse.modelcopilot.controller.usermanage.dto

import org.wse.modelcopilot.controller.text2modelparser.dto.ImageDto
import org.wse.modelcopilot.controller.text2modelparser.dto.TextModelDto
import org.wse.modelcopilot.user.tables.Diagram

/**
 * 历史项目存储接口请求体/取出接口返回体
 * @property name 项目名称
 * @property createdAt 项目创建时间
 * @property files 项目文件
 * @property diagrams 项目结构图片
 * @property message 报错信息
 */
data class ProjectDto (
    var id: String? = null,
    var name: String = "name",
    var createdAt: Long = 0,
    var files: MutableList<ProjectFileDto> = mutableListOf(),
    var diagrams: MutableList<DiagramDto> = mutableListOf(),
    var message: String? = null
)