package org.wse.modelcopilot.util.text2modelparser.sysmlv2.dto

/**
 * 图片接口的请求体
 * @property files 需要绘制的文件列表
 * @property targetPath 目标文件路径
 * @property format 图片格式(svg/png)
 */
class DrawDto {
    var files: List<TextModelDto> = listOf()
    var targetPath: String = ""
    var format: String = ""
}