package org.wse.modelcopilot.util.text2modelparser.sysmlv2

import org.wse.modelcopilot.metamodel.generated.kerml.elements.Element
import org.wse.modelcopilot.util.text2modelparser.exceptions.ModelConstraintViolationException

/**
 * 作用域
 */
class Scope(val parent: Scope? = null) {
    val symbols = mutableMapOf<Element, Decl>() // 符号表

    var name : String? = null // 作用域的名称
    val children = mutableListOf<Scope>() // 子作用域
    var nameMap = mutableMapOf<String, MutableList<Decl>>()

    /**
     * 添加声明
     * 用于visitor中创建元素时，element的名称还未赋值，因此只添加进symbols，不更新nameMap
     */
    fun addSymbol(element: Element, decl: Decl) {
        symbols[element] = decl
    }

    /**
     * 建立按名索引的map
     */
    fun createNameMap() {
        nameMap.clear()
        //nameMap = symbols.keys.filter { it.declaredName != null }.groupBy { it.declaredName!! }
        symbols.forEach{
            if (it.key.declaredName != null) {
                //TODO 有多个元素时warning
                nameMap.getOrPut(it.key.declaredName!!){ mutableListOf() }.add(it.value)
            }
        }
    }

    // 按名称查找所有元素
    //TODO 合并到lookupQualified
    fun lookup(name: String): List<Decl> {
        val currentResults = nameMap[name] ?: emptyList()
        val parentResults = parent?.lookup(name) ?: emptyList() // 如果有，递归查找父作用域

        return currentResults + parentResults
    }

    /**
     * 按qualified name查找
     */
    fun lookupQualified(name: String): Decl? {
        val names = name.split("::")
        if (names.size > 1) {
            val childScope = children.find {it.name == names[0]} ?: return parent?.lookupQualified(name)
            return childScope.lookupQualified(names.drop(1).joinToString("::"))
        } else {
            return nameMap[name]?.first() ?: parent?.lookupQualified(name)
        }
    }

    /**
     * 导入membership关联的单个元素
     */
    fun importMembership(decl: Decl) {
        symbols[decl.element] = decl
        nameMap.getOrPut(decl.element.declaredName!!){ mutableListOf() }.add(decl)
    }

    /**
     * 导入其他命名空间中的所有元素
     */
    fun importNamespace(decl: Decl) {
        decl.scope.children.find { it.name == decl.element.declaredName }?.let {
            merge(it)
        } ?: run {
            throw ModelConstraintViolationException("can't find namespace ${decl.element.declaredName}", decl)
        }
    }

    /**
     * 合并其他作用域
     */
    fun merge(other: Scope) {
        symbols.putAll(other.symbols)
        children.addAll(other.children)
        createNameMap()
    }
}