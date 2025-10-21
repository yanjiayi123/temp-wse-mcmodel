package org.wse.modelcopilot.util.text2modelparser.backend.kerml.ir

import org.wse.modelcopilot.util.text2modelparser.base.QualifiedName
import org.wse.modelcopilot.util.text2modelparser.mcmodel.Visibility

/**
 * A Namespace is an Element that contains other Elements, known as its members, via Membership
 * Relationships with those Elements. The members of a Namespace may be owned by the Namespace, aliased
 * in the Namespace, or imported into the Namespace via Import Relationships.
 * A Namespace can provide names for its members via the memberNames and memberShortNames specified
 * by the Memberships in the Namespace. If a Membership specifies a memberName and/or memberShortName,
 * then those are names of the corresponding memberElement relative to the Namespace.
 * @property prefixes metadata prefix
 * @property memberships all Memberships in namespace（owned、imported、aliased）
 * @property imports all Imports in namespace
 * @property isRoot whether it is the RootNamespace
 * @property nameMap map from memberName to members
 */
sealed interface NamespaceIR : ElementIR {
    val prefixes: MutableList<OwningMembershipIR>
    val memberships: MutableList<MembershipIR>
    val imports: MutableList<ImportIR>
    val isRoot: Boolean
    val nameMap: MutableMap<String, ElementIR>

    /**
     * 为命名空间添加成员 可能是owningMembership alias 或import
     */
    fun addMembership(membership: RelationshipIR) {
        membership.source = this
        membership.setNamespace(this)

        if (membership is ImportIR) {
            imports.add(membership)
        } else if (membership is MembershipIR) {
            memberships.add(membership)

            // 加入nameMap
            membership.target?.let { member ->
                membership.memberIdentification?.declaredShortName?.let { shortName ->
                    if (nameMap.containsKey(shortName)) {
                        //TODO 命名冲突处理
                        parseContext.logger.warn ( "Member name \"$shortName\" in namespace \"${this.identification?.declaredShortName}\" already exists", this::class, membership.location )
                    }
                    nameMap[shortName] = member
                }
                membership.memberIdentification?.declaredName?.let { name ->
                    if (nameMap.containsKey(name)) {
                        //TODO 命名冲突处理
                        parseContext.logger.warn ( "Member name \"$name\" in namespace \"${this.identification?.declaredShortName}\" already exists", this::class, membership.location )
                    }
                    nameMap[name] = member
                }
            }
        } else {
            parseContext.logger.error ( "向命名空间添加的成员不是owningMembership,alias或import", this::class, membership.location )
        }
    }

    /**
     * 导入其他命名空间的Membership
     * @param membership 要加入本命名空间的membership 并非其他命名空间的原始membership
     */
    fun importMembership(membership: MembershipIR) {
        // 先判断是不是已import
        if (memberships.find { it.target == membership.target } != null) return

        membership.source = this
        membership.setNamespace(this)
        memberships.add(membership)
        membership.target?.let { member ->
            membership.memberIdentification?.declaredShortName?.let { shortName ->
                if (nameMap.containsKey(shortName)) {
                    parseContext.logger.warn ( "Import name conflict in namespace \"${this.identification}\", conflict name \"$shortName\"", this::class, membership.location )
                } else {
                    nameMap[shortName] = member
                }
            }
            membership.memberIdentification?.declaredName?.let { name ->
                if (nameMap.containsKey(name)) {
                    parseContext.logger.warn ( "Import name conflict in namespace \"${this.identification}\", conflict name \"$name\"", this::class, membership.location )
                } else {
                    nameMap[name] = member
                }
            }
        }
    }

    fun visibleMemberships(isRecursive: Boolean = false) : List<MembershipIR>{
        return memberships.toList().filter { it.visibility == Visibility.PUBLIC }
    }

    fun addPrefix(prefix: OwningMembershipIR) {
        prefixes.add(prefix)
    }

    /**
     * find root namespace
     */
    fun getGlobalNamespace() : NamespaceIR {
        if (isRoot) return this
        return owningNamespace.getGlobalNamespace()
    }

    /**
     * 在该命名空间中进行名称解析，找到符合qualifiedName的元素，返回其在命名空间中的membership
     * 不在此函数中修改ReferenceStack
     */
    fun nameResolution(name: QualifiedName, referenceStack: ReferenceStack = ReferenceStack()) : MembershipIR?{
        if (name.isGlobal()) { // 要查找的qualifiedName在全局命名空间
            return getGlobalNamespace().nameResolution(name.getNextTarget())
        }

        // 先处理该命名空间中的所有import
        imports.forEach { import: ImportIR ->
            if (import.isNeedResolveReference()) import.resolveReference(referenceStack)
        }

        val targetName = name.getTarget() // 要查找的名称
        // 在membership中查找
        memberships.find { it.memberIdentification!!.equals(targetName) }?.let { membership ->
            // 查找结果如果是未解析的引用，先进行解析
            if (membership.isNeedResolveReference()) {
                membership.resolveReference(referenceStack)
            }

            // 非限定名称直接返回结果
            if (name.isUnqualified()) {
                return membership
            } else { // 限定名称在结果中进行后续查找
                return (membership.target as NamespaceIR).nameResolution(name.getNextTarget())
            }
        }

        // membership中找不到
        if (isRoot) {
            return null
        } else {
            // 在父namespace中继续查找
            return  owningNamespace!!.nameResolution(name, referenceStack)
        }
    }

    /**
     * 使用reference的重载
     */
    fun nameResolution(reference: ReferenceIR, referenceStack: ReferenceStack = ReferenceStack()) : MembershipIR?{
        return nameResolution(reference.qualifiedName, referenceStack)
    }

    /**
     * 直接用字符串查询的重载
     */
    fun nameResolution(name: String) : MembershipIR?{
        return nameResolution(QualifiedName(name))
    }
}