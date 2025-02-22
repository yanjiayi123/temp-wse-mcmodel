package org.wse.modelcopilot.controller.text2modelparser.dto

/**
 * 图片接口的请求体
 * @property files 需要绘制的文件列表
 * @property targetPath 目标文件路径
 * @property format 图片格式(svg/png)
 */
class DrawDto (
    var files: List<TextModelDto> = listOf<TextModelDto>(),
    var targetPath: String? = null,
    var format: String? = null
)