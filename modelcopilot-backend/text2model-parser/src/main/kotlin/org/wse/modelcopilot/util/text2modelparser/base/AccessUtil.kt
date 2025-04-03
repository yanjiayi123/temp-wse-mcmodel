package org.wse.modelcopilot.util.text2modelparser.base

import org.wse.modelcopilot.metamodel.generated.kerml.elements.VisibilityKind

/**
 * 用于访问可见性控制的工具类
 */
object AccessUtil {
    /**
     * 判断是否有访问权限
     * @param visitorDecl 访问方元素
     * @param visitedDecl 被访问元素
     * @param visibility 访问可见性
     * @return 是否有访问权限
     */
    fun canAccess(visitorDecl: Decl, visitedDecl: Decl, visibility: VisibilityKind? = VisibilityKind.PUBLIC) : Boolean {
        return when (visibility) {
            VisibilityKind.PRIVATE -> {
                isOwner(visitorDecl, visitedDecl)
            }
            VisibilityKind.PROTECTED -> {
                isOwner(visitorDecl, visitedDecl) || isGeneral(visitorDecl, visitedDecl)
            }
            else -> { // public
                true
            }
        }
    }

    /**
     * 判断两个对象是否是泛化关系
     */
    private fun isGeneral(speDecl:Decl, genDecl: Decl) : Boolean {
        if (speDecl == genDecl) return true
        speDecl.generalDecl.forEach {
            if (isGeneral(it, genDecl)) {
                return true
            }
        }
        return false
    }

    /**
     * 判断两个对象是否是持有关系
     */
    private fun isOwner(ownedDecl:Decl, owningDecl: Decl) : Boolean {
        if (ownedDecl == owningDecl) return true
        ownedDecl.owningScope.owningDecl?.let {
            return isOwner(it, owningDecl)
        } ?: return false
    }
}