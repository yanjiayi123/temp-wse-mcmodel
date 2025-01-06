package org.wse.modelcopilot.util.text2modelparser.sysmlv2.dto

/**
 * 树图接口的请求体
 * @property files 文件列表，包含所有需要解析的文件
 */
class TextModelsDto {
    var files: List<TextModelDto> = listOf()
    var root: String = "root"
}