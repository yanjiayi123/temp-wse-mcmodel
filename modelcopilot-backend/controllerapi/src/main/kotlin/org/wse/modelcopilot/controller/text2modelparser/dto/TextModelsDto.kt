package org.wse.modelcopilot.controller.text2modelparser.dto

import org.wse.modelcopilot.db.tables.ViewType

/**
 * 树图接口的请求体
 * @property files 文件列表，包含所有需要解析的文件(解析单个文件或部分结构时第一个文件为目标文件)
 * @property struPath 结构路径(仅在解析部分结构时使用，从上一次返回的结构树根节点开始到目标节点，使用'/'分割)
 * @property viewType 生成图片的视图类型(general,state,action,structure,all)
 */
class TextModelsDto (
    var files: List<TextModelDto> = listOf(),
    var struPath: String = "",
    var viewType: ViewType = ViewType.GENERAL)