package org.wse.modelcopilot.controller.text2modelparser.dto

/**
 * 树图数据的返回体
 * @property name 节点名称
 * @property type 节点类型 (directory/structure)
 * @property children 子节点列表
 * @property message 处理结果消息，仅在顶层使用，如果为空则表示处理成功
 * @property filePath 文件路径，用于定位文件内容
 */
class SysMLV2ModelDto {
    var name: String = "name"
    var type: String = "type"
    var children: List<SysMLV2ModelDto> = listOf()
    var message: String? = null
    var filePath: String = "path"
}