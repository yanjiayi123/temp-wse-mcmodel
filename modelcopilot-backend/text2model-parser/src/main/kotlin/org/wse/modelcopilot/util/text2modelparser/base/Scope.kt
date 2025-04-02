package org.wse.modelcopilot.util.text2modelparser.base

import org.wse.modelcopilot.metamodel.generated.kerml.elements.Element
import org.wse.modelcopilot.metamodel.generated.kerml.elements.VisibilityKind
import org.wse.modelcopilot.util.text2modelparser.base.finder.ReferenceAssignment
import org.wse.modelcopilot.util.text2modelparser.base.finder.ReferenceSubsettingAssignment
import org.wse.modelcopilot.util.text2modelparser.exceptions.ModelConstraintViolationException
import java.util.*

/**
 * 作用域
 * 用于进行命名空间管理
 */
//TODO 不支持shortname
//TODO 不支持alias
class Scope() {
    private val declList = mutableListOf<Decl>() // 持有的元素声明
    val symbolTable = mutableMapOf<Element, Decl>() // 用于找到作用域内元素对应的decl
    var owningDecl : Decl? = null // 作用域属于哪个元素

    var name: String? = null // 作用域的名称
    val nameMap = mutableMapOf<String, Decl>() // 持有元素的按名称索引
    private val importedDecl =
        mutableListOf<Pair<Decl, VisibilityKind>>() // import进来的元素 因为使用import语句的访问级别所以需要额外保存一个对应的VisibilityKind

    /**
     * 向作用域中添加元素
     */
    fun addDecl(decl: Decl) {
        declList.add(decl)
        symbolTable[decl.element] = decl
        decl.element.declaredName?.let { name -> // 如果是有名字的元素 将它加入map方便查找
            nameMap[name]?.takeIf { it != decl }?.let { // 如果map中已存在同名的不同元素 抛出异常
                throw ModelConstraintViolationException("$name already exists", decl) //TODO 不抛出异常而是保存错误信息
            }
            nameMap[name] = decl
        }
    }

    /**
     * 建立按元素名称索引的map 用于快速查找指定名称的元素 匿名元素不保存进map
     * @note 向作用域中添加元素时，元素的名称可能还没有赋值，因此在解析阶段退出作用域时调用此函数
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
     * @param resolvingStack 目前正在处理的ReferenceAssignment 需要作为处理其他ReferenceAssignment时的参数传递
     * @param visitorDecl 访问方元素 用于检查可访问性 为空表示不需要检查
     * @param exceptDecl 特定情况下 查找需要排除指定元素 为空表示不需要
     * @return 找到的decl 找不到则返回null
     */
    fun fullResolution(
        name: String,
        resolvingStack: Stack<ReferenceAssignment>,
        visitorDecl: Decl? = null,
        exceptDecl: Decl? = null
    ): Decl? {
        val segmentNames = name.split(NAMESPACE_OPERATOR)
        return when {
            segmentNames.size > 1 -> { // 多个段表示是限定名称
                fullResolution( // 先找到限定部分对应的作用域
                    name = segmentNames.dropLast(1).joinToString(NAMESPACE_OPERATOR),
                    resolvingStack = resolvingStack,
                    visitorDecl = visitorDecl,
                    exceptDecl = exceptDecl
                )?.ownedScope?.localResolution( // 在限定部分的作用域中查找最后的段名称
                    name = segmentNames.last(),
                    resolvingStack = resolvingStack,
                    visitorDecl = visitorDecl,
                    exceptDecl = exceptDecl
                )
            }

            else -> { // 是简单名称
                localResolution( // 在本作用域解析
                    name = name,
                    resolvingStack = resolvingStack,
                    visitorDecl = visitorDecl,
                    exceptDecl = exceptDecl
                )
                    ?: owningDecl?.owningScope?.fullResolution( // 否则去父作用域解析
                        name = name,
                        resolvingStack = resolvingStack,
                        visitorDecl = visitorDecl,
                        exceptDecl = exceptDecl
                    )
            }
        }
    }

    /**
     * 在当前作用域及其所有的父类中查找
     * @note 是在父类查找，不在父作用域查找
     * @param name 要查找的元素的名称
     * @param resolvingStack 目前正在处理的ReferenceAssignment
     * @param visitorDecl 访问方元素 用于检查可访问性 为空表示不需要检查
     * @param exceptDecl 特定情况下 查找需要排除指定元素 为空表示不需要
     * @param visitedScopes 记录已经处理的作用域，避免作用域有循环而无限递归
     * @return 找到的decl 找不到则返回null
     */
    fun localResolution(
        name: String,
        resolvingStack: Stack<ReferenceAssignment>,
        visitorDecl: Decl? = null,
        exceptDecl: Decl? = null,
        visitedScopes: MutableSet<Scope> = mutableSetOf()
    ): Decl? {
        // 如果当前作用域已经处理过，直接返回 null，避免父类循环
        if (this in visitedScopes) return null
        visitedScopes.add(this)

        // 先尝试查找所有依赖的reference
        owningDecl?.referenceAssignmentList?.forEach { referenceAssignment -> // owningElement的泛化
            if (referenceAssignment.resolveState == ResolveState.UNRESOLVED) {
                referenceAssignment.process(resolvingStack)
            }
        }
        declList.forEach { decl ->
            decl.referenceAssignmentList.forEach { referenceAssignment -> // ownedElement的ReferenceSubsetting
                if (referenceAssignment.resolveState == ResolveState.UNRESOLVED && referenceAssignment is ReferenceSubsettingAssignment) {
                    referenceAssignment.process(resolvingStack)
                }
            }
        }

        // 从该作用域的元素中查找
        if (exceptDecl == null) {
            findDecl(name, visitorDecl)?.let { return it }
        } else {
            findDecl(name, exceptDecl, excludeFilter = { it == exceptDecl })?.let { return it }
        }

        // 从作用域的父类元素的作用域中查找
        owningDecl?.let { decl ->
            decl.generalDecl.forEach { generalDecl ->
                generalDecl.ownedScope.localResolution(
                    name = name,
                    resolvingStack = resolvingStack,
                    visitorDecl = visitorDecl,
                    exceptDecl = exceptDecl,
                    visitedScopes = visitedScopes
                )?.let { return it }
            }
        }

        // 找不到
        return null
    }

    /**
     * 根据名称查找指定元素 可选的访问控制和排除条件
     * @param name 要查找的元素的名称
     * @param visitorDecl 访问方元素 用于访问级别控制 为空表示不需要访问级别控制
     * @param excludeFilter 查找的排除条件 返回true表示排除该元素（即不能返回，继续查找）
     */
    private fun findDecl(
        name: String,
        visitorDecl: Decl? = null,
        excludeFilter: (Decl) -> Boolean = { false } // 默认不排除任何元素
    ): Decl? {
        // 从直接持有的元素中查找
        nameMap[name]?.takeIf { decl ->
            !excludeFilter(decl) && // 非排除元素
                    (visitorDecl == null || AccessUtil.canAccess(visitorDecl, decl, decl.element.owningMembership?.visibility)) // 符合访问级别
        }?.let { return it }

        // 从import的元素中寻找符合访问级别的
        importedDecl.firstOrNull { (decl, visibilityKind) -> // first是import的元素 second是该import对应的访问级别
            !excludeFilter(decl) && // 非排除元素
                    decl.element.declaredName == name && // 名称符合
                    (visitorDecl == null || AccessUtil.canAccess( // 符合访问级别
                        visitorDecl,
                        this.owningDecl!!,
                        visibilityKind
                    ))
        }?.let { (decl, _) -> return decl }

        // 从持有的元素的referenceSubsetting中查找
        declList.firstOrNull { decl ->
            !excludeFilter(decl) && // 非排除元素
                    decl.element.declaredName == null && // 是匿名的referenceUsage
                    decl.generalDecl.any { // 从referenceSubsetting的元素中查找
                        it.element.declaredName == name && // 名称符合
                                (visitorDecl == null || AccessUtil.canAccess( // 访问级别符合
                                    visitorDecl,
                                    it,
                                    it.element.owningMembership?.visibility
                                ))
                    }
        }?.let { return it }

        // 找不到
        return null
    }

    /**
     * 按element查找元素 返回它的decl 查找范围是直接持有的元素和import的元素
     */
    fun findDecl(element: Element): Decl? =
        declList.firstOrNull { it.element == element }
            ?: importedDecl.firstOrNull { it.first.element == element }?.first

    /**
     * 导入单个元素
     * @param decl 要导入的元素的decl
     * @param visibilityKind import的访问可见性
     * @param isRecursive 是否递归导入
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
     * @param decl 要导入的Namespace的decl
     * @param visibility import的访问可见性
     * @param isRecursive 是否递归导入
     */
    fun importNamespace(decl: Decl, visibility: VisibilityKind? = VisibilityKind.PUBLIC, isRecursive: Boolean? = false) {
        decl.ownedScope.declList.forEach {
            importMembership(it, visibility, isRecursive)
        }
        decl.ownedScope.importedDecl.forEach {
            if (it.second == VisibilityKind.PUBLIC) {
                importMembership(it.first, visibility, false)
            }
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