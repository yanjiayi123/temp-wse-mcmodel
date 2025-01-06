package org.wse.modelcopilot.util.text2modelparser.sysmlv2.dto

import org.wse.modelcopilot.util.text2modelparser.sysmlv2.SysmlDto

/**
 * 树图数据的节点
 * @property name 节点名称 (根节点为总文件夹名/唯一文件名)
 * @property type 节点类型 (根节点为directory/其余为sysml中的类别)
 * @property father 父节点 (暂时没用)
 * @property children 子节点列表
 * @property filePath 所属文件从根目录的相对路径
 */
class SysMLV2ModelDto {
    constructor(filePath: String, name: String, type: String, father: SysMLV2ModelDto? = null) {
        this.name = name
        this.type = type
        this.father = father
        this.filePath = filePath
    }

    var name: String
    var type: String
    var father: SysMLV2ModelDto?
    var children: MutableList<SysMLV2ModelDto> = mutableListOf()
    var filePath: String
}