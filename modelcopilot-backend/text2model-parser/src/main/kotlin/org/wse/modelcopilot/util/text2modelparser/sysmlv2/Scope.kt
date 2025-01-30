package org.wse.modelcopilot.util.text2modelparser.sysmlv2

import org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.Element

class Scope(val parent: Scope? = null) {
    val symbols = mutableMapOf<Element, Decl>() // 符号表

    var name : String? = null // 作用域的名称
    val children = mutableListOf<Scope>() // 子作用域
    var nameMap = mutableMapOf<String, MutableList<Decl>>()

    // 添加声明
    fun addSymbol(element: Element, decl: Decl) {
        symbols[element] = decl
    }

    // 建立按名索引的map
    fun createNameMap() {
        //nameMap = symbols.keys.filter { it.declaredName != null }.groupBy { it.declaredName!! }
        symbols.forEach{
            if (it.key.declaredName != null) {
                //TODO 有多个元素时warning
                nameMap.getOrPut(it.key.declaredName!!){ mutableListOf() }.add(it.value)
            }
        }
    }

    // 按名称查找所有元素
    fun lookup(name: String): List<Decl> {
        val currentResults = nameMap[name] ?: emptyList()
        val parentResults = parent?.lookup(name) ?: emptyList() // 如果有，递归查找父作用域

        return currentResults + parentResults
    }
}