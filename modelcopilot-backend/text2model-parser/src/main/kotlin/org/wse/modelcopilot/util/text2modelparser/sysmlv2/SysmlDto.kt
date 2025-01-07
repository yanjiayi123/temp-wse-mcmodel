package org.wse.modelcopilot.util.text2modelparser.sysmlv2

class SysmlDto {
    constructor(path: String, name: String, type: String, father: SysmlDto? = null) {
        this.name = name
        this.type = type
        this.father = father
        this.path = path
    }

    val name : String
    val type : String
    var father : SysmlDto?
    val children : MutableList<SysmlDto> = mutableListOf()
    val path : String
}