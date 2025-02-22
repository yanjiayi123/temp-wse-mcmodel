package org.wse.modelcopilot.controller.text2modelparser.dto

/**
 * 单个文件的数据结构
 * @property path 文件路径，包含完整的目录结构
 * @property content 文件内容
 */
class TextModelDto (
    var path: String? = null,
    var content: String? = null)