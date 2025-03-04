package org.wse.modelcopilot.util.text2modelparser.base

import org.wse.modelcopilot.metamodel.generated.kerml.elements.Element
import org.wse.modelcopilot.util.text2modelparser.exceptions.ModelConstraintViolationException

/**
 * 作用域
 */
//TODO 实现namespace相关的派生属性和约束后需要重构
class Scope(val parent: Scope? = null, val element: Element? = null) {
    val symbols = mutableMapOf<Element, Decl>() // 符号表

    var name: String? = null // 作用域的名称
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
        symbols.forEach {
            if (it.key.declaredName != null) {
                //TODO 有多个元素时warning
                nameMap.getOrPut(it.key.declaredName!!) { mutableListOf() }.add(it.value)
            }
        }
    }

    /**
     * 按名称查找当前作用域能访问的元素 范围包含当前作用域及其所有父作用域，和它们的父类的作用域
     * @param name 要查找的元素的名称
     * @param symbolTable 全局符号表，用来获取可能找到的父类元素对应的decl，以获取父类元素的作用域
     * @param referenceAssignmentList 所有待赋值的引用，查找中遇到还未完成完成赋值的元素要先处理引用赋值
     * @return 所有符合条件的decl //TODO 对于重名元素怎么处理？ 目前允许重名元素所以返回列表
     */
    fun lookup(name: String, symbolTable: Map<Element, Decl>, referenceAssignmentList: List<ReferenceAssignment<*>>): List<Decl> {
        val names = name.split(NAMESPACE_OPERATOR) // 判断是否是qualified name
        if (names.size > 1) { // 是qualified
            val namespaceDecl = lookup(names[0], symbolTable, referenceAssignmentList).firstOrNull() ?: return emptyList()
            val namespaceScope = ParseUtil.findScopeForDeclWithParent(namespaceDecl, symbolTable, referenceAssignmentList) ?: return emptyList() // 找到第一层命名空间对应的scope
            return namespaceScope.lookup(names.drop(1).joinToString(NAMESPACE_OPERATOR), symbolTable, referenceAssignmentList) // 去掉第一层命名空间 递归查找
        } else { // 不是qualified
            val currentResults = lookupCur(name, symbolTable, referenceAssignmentList) // 先查找当前作用域直接持有或父类持有的元素
            val parentResults = parent?.lookup(name, symbolTable, referenceAssignmentList) ?: emptyList() // 如果有，递归查找父作用域

            return currentResults + parentResults
        }
    }

    /**
     * 在当前作用域查找
     * @note 在当前作用域及其所有的父类中查找，而不在父作用域查找
     * @param name 要查找的元素的名称
     * @param symbolTable 全局符号表，用来获取可能找到的父类元素对应的decl，以获取父类元素的作用域
     * @param referenceAssignmentList 所有待赋值的引用，查找中遇到还未完成完成赋值的元素要先处理引用赋值
     */
    fun lookupCur(name: String, symbolTable: Map<Element, Decl>, referenceAssignmentList: List<ReferenceAssignment<*>>) : List<Decl> {
        val results = nameMap[name] // 从当前作用域查找
            ?: element?.let {
                ParseUtil.getParentClassScope(it, symbolTable, referenceAssignmentList)?.lookupCur(name, symbolTable, referenceAssignmentList)} // 否则从当前作用域对应的元素的父类查找
            ?: emptyList()
        return results
    }

    /**
     * 按qualified name查找
     */
    fun lookupQualified(name: String): Decl? {
        val names = name.split(NAMESPACE_OPERATOR)
        if (names.size > 1) {
            val childScope = children.find { it.name == names[0] } ?: return parent?.lookupQualified(name)
            return childScope.lookupQualified(names.drop(1).joinToString(NAMESPACE_OPERATOR))
        } else {
            return nameMap[name]?.first() ?: parent?.lookupQualified(name)
        }
    }

    /**
     * 导入membership关联的单个元素
     */
    fun importMembership(decl: Decl, isRecursive: Boolean? = false) {
        symbols[decl.element] = decl
        nameMap.getOrPut(decl.element.declaredName!!) { mutableListOf() }.add(decl)
        if (isRecursive == true) {
            decl.scope.children.find { it.name == decl.element.declaredName }?.let { importedScope ->
                recursiveMerge(importedScope)
            }
        }
    }

    /**
     * 导入其他命名空间中的所有元素
     */
    fun importNamespace(decl: Decl, isRecursive: Boolean? = false) {
        decl.scope.children.find { it.name == decl.element.declaredName }?.let { importedScope ->
            if (isRecursive == true) {
                recursiveMerge(importedScope)
            } else {
                merge(importedScope)
            }
        } ?: run {
            throw ModelConstraintViolationException("can't find namespace ${decl.element.declaredName}", decl)
        }
    }

    /**
     * 合并其他作用域
     */
    fun merge(other: Scope) {
        symbols.putAll(other.symbols)
        createNameMap()
        //合并子作用域并去重
        val set = children.toHashSet()
        for (child in other.children) {
            if (child !in set) {
                children.add(child)
            }
        }
    }

    /**
     * 是否为空
     */
    fun isEmpty(): Boolean {
        return symbols.isEmpty() && children.isEmpty() && nameMap.isEmpty()
    }

    /**
     * 递归合并其他作用域
     */
    private fun recursiveMerge(other: Scope) {
        symbols.putAll(other.symbols)
        other.children.forEach { recursiveMerge(it) }
        createNameMap()
    }

    override fun equals(other: Any?): Boolean {
        if (other !is Scope) return false
        return symbols == other.symbols
    }

    override fun hashCode(): Int {
        return symbols.hashCode()
    }
}