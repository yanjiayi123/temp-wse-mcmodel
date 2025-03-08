package org.wse.modelcopilot.util.text2modelparser.base

import org.wse.modelcopilot.metamodel.generated.kerml.elements.Element
import org.wse.modelcopilot.metamodel.generated.kerml.elements.VisibilityKind
import org.wse.modelcopilot.util.text2modelparser.base.finder.ReferenceAssignment
import org.wse.modelcopilot.util.text2modelparser.exceptions.ModelConstraintViolationException
import java.util.*

/**
 * 作用域
 */
class Scope() {
    private val declList = mutableListOf<Decl>() // 持有的元素声明
    val symbolTable = mutableMapOf<Element, Decl>()
    var owningDecl : Decl? = null // 作用域属于哪个元素

    var name: String? = null // 作用域的名称
    val nameMap = mutableMapOf<String, Decl>() // 持有元素的按名称索引
    private val importedDecl = mutableListOf<Pair<Decl, VisibilityKind>>() // import进来的元素

    fun addDecl(decl: Decl) {
        declList.add(decl)
        symbolTable[decl.element] = decl
        decl.element.declaredName?.let { name -> // 如果是有名字的元素 将它加入map方便查找
            nameMap[name]?.takeIf { it != decl }?.let { // 如果map中已存在同名的不同元素 抛出异常
                throw ModelConstraintViolationException("$name already exists", decl)
            }
            nameMap[name] = decl
        }
    }

    fun findDecl(name: String): Decl? {
        return nameMap[name] ?: importedDecl.find { it.first.element.declaredName == name }?.first
    }

    /**
     * @param name 要查找的元素名称
     * @param visitorDecl 访问方
     */
    fun findDecl(name: String, visitorDecl: Decl? = null): Decl? {
        if (visitorDecl == null) return findDecl(name)
        nameMap[name]?.takeIf {
            it.element.owningMembership?.visibility?.let { it1 ->
                AccessUtil.canAccess(visitorDecl, it, it1)
            } ?: true // 没有设置访问级别视为public
        }?.let { return it } // 直接持有的元素中有符合访问级别的
            ?: return importedDecl.find { // 从import的元素中寻找符合访问级别的
                it.first.element.declaredName == name && AccessUtil.canAccess(
                    visitorDecl,
                    this.owningDecl!!,
                    it.second
                )
            }?.first
    }

    fun findDeclExcept(name: String, exceptDecl: Decl): Decl? {
        return nameMap[name]?.takeIf { it != exceptDecl } ?: importedDecl.find { it.first.element.declaredName == name && it.first != exceptDecl }?.first
    }

    fun findDecl(element: Element): Decl? {
        return declList.find { element == it.element } ?: importedDecl.find { it.first.element == element }?.first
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
     * @param referenceAssignmentList 所有待赋值的引用，查找中遇到还未完成完成赋值的元素要先处理引用赋值
     * @param visitorDecl 访问方元素 用于检查可访问性
     * @return 找到的decl
     */
    fun lookup(name: String, referenceAssignmentList: List<ReferenceAssignment>, visitorDecl: Decl? = null): Decl? {
        val names = name.split(NAMESPACE_OPERATOR) // 判断是否是qualified name
        if (names.size > 1) { // 是qualified
            // 找第一层命名空间对应的decl
            val namespaceDecl = lookup(names[0], referenceAssignmentList, visitorDecl) ?: return null
            // 在第一层命名空间中查找剩余部分//TODO 下面这行应该用lookupCur
            namespaceDecl.ownedScope.lookup(names.drop(1).joinToString(NAMESPACE_OPERATOR), referenceAssignmentList, visitorDecl)?.let { return it } ?: return null
        } else { // 不是qualified
            // 在当前作用域查找
            lookupCur(name, referenceAssignmentList, visitorDecl)?.let { return it }
            // 递归在父作用域查找
            owningDecl?.owningScope?.lookup(name, referenceAssignmentList, visitorDecl)?.let { return it }
            return null
        }
    }

    /**
     * 在当前作用域查找
     * @note 在当前作用域及其所有的父类中查找，而不在父作用域查找
     * @param name 要查找的元素的名称
     * @param referenceAssignmentList 所有待赋值的引用，查找中遇到还未完成完成赋值的元素要先处理引用赋值
     * @param visitorDecl 访问方元素 用于检查可访问性
     * @param visitedScopes 记录已经处理的作用域，避免作用域有循环而无限递归
     */
    //TODO 支持qualified name
    fun lookupCur(
        name: String,
        referenceAssignmentList: List<ReferenceAssignment>,
        visitorDecl: Decl? = null, // 访问方元素
        visitedScopes: MutableSet<Scope> = mutableSetOf() // 记录已处理的作用域
    ): Decl? {
        // 如果当前作用域已经处理过，直接返回 null，避免循环
        if (this in visitedScopes) return null
        visitedScopes.add(this)

        // 从作用域直接持有的元素中查找
        findDecl(name, visitorDecl)?.let { return it }

        // 从作用域的父类元素的作用域中查找
        // 先确保所有父类元素都已找到
        owningDecl?.element?.let {
            referenceAssignmentList.filter { it.owningElementDecl == owningDecl && !it.isProcessed }
                .forEach {
                    it.process(referenceAssignmentList)
                }
        }
        // 从所有父类元素的作用域中查找
        owningDecl?.let { decl ->
            decl.generalDecl.forEach { generalDecl ->
                generalDecl.ownedScope.lookupCur(
                    name,
                    referenceAssignmentList,
                    visitorDecl,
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
    fun lookupExcept(name: String, referenceAssignmentList: List<ReferenceAssignment>, exceptDecl: Decl): Decl? {
        // 在当前作用域查找
        lookupCurExcept(name, referenceAssignmentList, exceptDecl)?.let { return it }
        // 递归在父作用域查找
        owningDecl?.owningScope?.lookupExcept(name, referenceAssignmentList, exceptDecl)?.let { return it }
        return null
    }

    private fun lookupCurExcept(
        name: String,
        referenceAssignmentList: List<ReferenceAssignment>,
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
            referenceAssignmentList.filter { it.owningElementDecl?.element == owningDecl?.element && !it.isProcessed }
                .forEach {
                    it.process(referenceAssignmentList)
                }
        }
        // 从所有父类元素的作用域中查找
        owningDecl?.let { decl ->
            decl.generalDecl.forEach { generalDecl ->
                generalDecl.ownedScope.lookupCurExcept(
                    name,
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
     * 查找import的qualified name
     */
    fun lookupImport(name: String): Decl? {
        val names = name.split(NAMESPACE_OPERATOR)
        if (names.size > 1) {
            findDecl(names[0])?.let { return it.ownedScope.lookupImport(names.drop(1).joinToString(NAMESPACE_OPERATOR)) } ?: return owningDecl?.owningScope?.lookupImport(name)
        } else {
            return findDecl(name) ?: owningDecl?.owningScope?.lookupImport(name)
        }
    }

    /**
     * 导入单个元素
     */
    fun importMembership(decl: Decl, visibilityKind: VisibilityKind? = VisibilityKind.PUBLIC, isRecursive: Boolean? = false) {
        val visibility = visibilityKind ?: VisibilityKind.PUBLIC
        importedDecl.add((decl to visibility))
        if (isRecursive == true) {
            decl.ownedScope.declList.forEach {
                importMembership(it, visibility, isRecursive)
            }
        }
    }

    /**
     * 导入其他命名空间中的所有元素
     */
    fun importNamespace(decl: Decl, visibility: VisibilityKind? = VisibilityKind.PUBLIC, isRecursive: Boolean? = false) {
        decl.ownedScope.declList.forEach {
            importMembership(it, visibility, isRecursive)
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