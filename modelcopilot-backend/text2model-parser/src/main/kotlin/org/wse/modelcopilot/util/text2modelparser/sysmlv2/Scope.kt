package org.wse.modelcopilot.util.text2modelparser.sysmlv2

import org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.Element

class Scope(val parent: Scope? = null) {
    private val symbols = mutableMapOf<Element, Decl>() // 符号表

    var name : String? = null // 作用域的名称

    // 添加声明
    fun addSymbol(element: Element, decl: Decl) {
        symbols[element] = decl
    }

    // 按名称查找所有元素
    fun lookup(name: String): List<Decl> {
        // 查找当前层级的所有匹配结果
        val currentResults = symbols.entries
            .filter { it.key.declaredName == name } //TODO 修改为通过名称的map查找
            .map { it.value }

        // 如果有父级，递归查找父级的结果
        val parentResults = parent?.lookup(name) ?: emptyList()

        // 合并当前层级和父级的结果
        return currentResults + parentResults
    }
}