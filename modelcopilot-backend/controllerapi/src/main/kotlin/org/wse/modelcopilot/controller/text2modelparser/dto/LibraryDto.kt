package org.wse.modelcopilot.controller.text2modelparser.dto

/**
 * 库函数格式
 * @property name 库函数节点名称
 * @property children 子节点
 */
class LibraryDto (
    var name: String,
    var children: MutableList<LibraryDto> = mutableListOf() )
