package org.wse.modelcopilot.controller.text2modelparser.dto

/**
 * 树图数据的节点
 * @property name 节点名称
 * @property type 节点类型 (sysml中的类别)
 * @property children 子节点列表
 * @property filePath 该节点所属文件的路径
 * @property lineNumber 行号
 * @property columnNumber 列号
 */
class SysMLV2ModelDto(
    var filePath: String,
    var name: String,
    var lineNumber: Int,
    var columnNumber: Int,
    var type: String,
    var children: MutableList<SysMLV2ModelDto> = mutableListOf() )