package org.wse.modelcopilot.util.text2modelparser.base

import org.wse.modelcopilot.metamodel.generated.kerml.elements.Element
import org.wse.modelcopilot.metamodel.generated.kerml.elements.Relationship
import org.wse.modelcopilot.util.text2modelparser.base.finder.ReferenceAssignment
import org.wse.modelcopilot.util.text2modelparser.exceptions.ModelConstraintViolationException
import java.util.*
import kotlin.reflect.jvm.internal.impl.load.kotlin.JvmType

/**
 * 作用域
 */
class Scope() {
    private val declList = mutableListOf<Decl>() // 持有的元素声明
    var owningDecl : Decl? = null // 作用域属于哪个元素

    var name: String? = null // 作用域的名称
    private val nameMap = mutableMapOf<String, Decl>() // 持有元素的按名称索引
    private val importedDecl = mutableListOf<Decl>() // import进来的元素

    fun addDecl(decl: Decl) {
        declList.add(decl)
        decl.element.declaredName?.let { name -> // 如果是有名字的元素 将它加入map方便查找
            nameMap[name]?.takeIf { it != decl }?.let { // 如果map中已存在同名的不同元素 抛出异常
                throw ModelConstraintViolationException("$name already exists", decl)
            }
            nameMap[name] = decl
        }
    }

    fun findDecl(name: String): Decl? {
        return nameMap[name] ?: importedDecl.find { it.element.declaredName == name }
    }

    fun findDeclExcept(name: String, exceptDecl: Decl): Decl? {
        return nameMap[name]?.takeIf { it != exceptDecl } ?: importedDecl.find { it.element.declaredName == name && it != exceptDecl }
    }

    fun findDecl(element: Element): Decl? {
        return declList.find { element == it.element } ?: importedDecl.find { it.element == element }
    }

    /**
     * 建立按名索引的map
     */
    fun createNameMap() {
        nameMap.clear()
        declList.forEach { decl ->
            decl.element.declaredName?.let { name ->
                nameMap[name] = decl
            }
        }
    }

    /**
     * 按名称查找当前作用域能访问的元素 范围包含当前作用域及其所有父作用域，和它们的父类的作用域
     * @param name 要查找的元素的名称
     * @param symbolTable 全局符号表，用来获取可能找到的父类元素对应的decl，以获取父类元素的作用域
     * @param referenceAssignmentList 所有待赋值的引用，查找中遇到还未完成完成赋值的元素要先处理引用赋值
     * @return 找到的decl
     */
    fun lookup(name: String, symbolTable: Map<Element, Decl>, referenceAssignmentList: List<ReferenceAssignment<*>>): Decl? {
        val names = name.split(NAMESPACE_OPERATOR) // 判断是否是qualified name
        if (names.size > 1) { // 是qualified
            // 找第一层命名空间对应的decl
            val namespaceDecl = lookup(names[0], symbolTable, referenceAssignmentList) ?: return null
            // 在第一层命名空间中查找剩余部分
            namespaceDecl.ownedScope.lookup(names.drop(1).joinToString(NAMESPACE_OPERATOR), symbolTable, referenceAssignmentList)?.let { return it } ?: return null
        } else { // 不是qualified
            // 在当前作用域查找
            lookupCur(name, symbolTable, referenceAssignmentList)?.let { return it }
            // 递归在父作用域查找
            owningDecl?.owningScope?.lookup(name, symbolTable, referenceAssignmentList)?.let { return it }
            return null
        }
    }

    /**
     * 在当前作用域查找
     * @note 在当前作用域及其所有的父类中查找，而不在父作用域查找
     * @param name 要查找的元素的名称
     * @param symbolTable 全局符号表，用来获取可能找到的父类元素对应的decl，以获取父类元素的作用域
     * @param referenceAssignmentList 所有待赋值的引用，查找中遇到还未完成完成赋值的元素要先处理引用赋值
     * @param visitedScopes 记录已经处理的作用域，避免作用域有循环而无限递归
     */
    fun lookupCur(
        name: String,
        symbolTable: Map<Element, Decl>,
        referenceAssignmentList: List<ReferenceAssignment<*>>,
        visitedScopes: MutableSet<Scope> = mutableSetOf() // 记录已处理的作用域
    ): Decl? {
        // 如果当前作用域已经处理过，直接返回 null，避免循环
        if (this in visitedScopes) return null
        visitedScopes.add(this)

        // 从作用域直接持有的元素中查找
        findDecl(name)?.let { return it }

        // 从作用域的父类元素的作用域中查找
        // 先确保所有父类元素都已找到
        owningDecl?.element?.let {
            referenceAssignmentList.filter { (it.element as? Relationship)?.owningRelatedElement == owningDecl?.element && !it.isProcessed }
                .forEach {
                    it.process(symbolTable, referenceAssignmentList)
                }
        }
        // 从所有父类元素的作用域中查找
        owningDecl?.let { decl ->
            ParseUtil.findParentClass(decl.element).forEach { parentElement ->
                symbolTable[parentElement]?.ownedScope?.lookupCur(
                    name,
                    symbolTable,
                    referenceAssignmentList,
                    visitedScopes
                )?.let { return it }
            }
        }

        // 找不到
        return null
    }

    /**
     * 搜索指定元素以外的元素
     */
    fun lookupExcept(name: String, symbolTable: Map<Element, Decl>, referenceAssignmentList: List<ReferenceAssignment<*>>, exceptDecl: Decl): Decl? {
        // 在当前作用域查找
        lookupCurExcept(name, symbolTable, referenceAssignmentList, exceptDecl)?.let { return it }
        // 递归在父作用域查找
        owningDecl?.owningScope?.lookupExcept(name, symbolTable, referenceAssignmentList, exceptDecl)?.let { return it }
        return null
    }

    private fun lookupCurExcept(
        name: String,
        symbolTable: Map<Element, Decl>,
        referenceAssignmentList: List<ReferenceAssignment<*>>,
        exceptDecl: Decl,
        visitedScopes: MutableSet<Scope> = mutableSetOf(),
    ): Decl? {
        // 如果当前作用域已经处理过，直接返回 null，避免循环
        if (this in visitedScopes) return null
        visitedScopes.add(this)

        // 从作用域直接持有的元素中查找
        findDeclExcept(name,exceptDecl)?.let { return it }

        // 从作用域的父类元素的作用域中查找
        // 先确保所有父类元素都已找到
        owningDecl?.element?.let {
            referenceAssignmentList.filter { (it.element as? Relationship)?.owningRelatedElement == owningDecl?.element && !it.isProcessed }
                .forEach {
                    it.process(symbolTable, referenceAssignmentList)
                }
        }
        // 从所有父类元素的作用域中查找
        owningDecl?.let { decl ->
            ParseUtil.findParentClass(decl.element).forEach { parentElement ->
                symbolTable[parentElement]?.ownedScope?.lookupCurExcept(
                    name,
                    symbolTable,
                    referenceAssignmentList,
                    exceptDecl,
                    visitedScopes
                )?.let { return it }
            }
        }

        // 找不到
        return null
    }

    /**
     * 按qualified name查找
     */
    fun lookupQualified(name: String): Decl? {
        val names = name.split(NAMESPACE_OPERATOR)
        if (names.size > 1) {
            findDecl(names[0])?.let { return it.ownedScope.lookupQualified(names.drop(1).joinToString(NAMESPACE_OPERATOR)) } ?: return owningDecl?.owningScope?.lookupQualified(name)
        } else {
            return findDecl(name) ?: owningDecl?.owningScope?.lookupQualified(name)
        }
    }

    /**
     * 导入单个元素
     */
    fun importMembership(decl: Decl, isRecursive: Boolean? = false) {
        importedDecl.add(decl)
        if (isRecursive == true) {
            decl.ownedScope.declList.forEach {
                importMembership(it, isRecursive)
            }
        }
    }

    /**
     * 导入其他命名空间中的所有元素
     */
    fun importNamespace(decl: Decl, isRecursive: Boolean? = false) {
        decl.ownedScope.declList.forEach {
            importMembership(it, isRecursive)
        }
    }

    /**
     * 合并其他作用域
     */
    fun merge(other: Scope) {
        other.declList.forEach {
            if (!declList.contains(it)) {
                addDecl(it)
            }
        }
    }

    /**
     * 是否为空
     */
    fun isEmpty(): Boolean {
        return declList.isEmpty()
    }

    override fun equals(other: Any?): Boolean {
        if (other !is Scope) return false
        return owningDecl == other.owningDecl && declList == other.declList
    }

    override fun hashCode(): Int {
        return Objects.hash(owningDecl, declList)
    }
}