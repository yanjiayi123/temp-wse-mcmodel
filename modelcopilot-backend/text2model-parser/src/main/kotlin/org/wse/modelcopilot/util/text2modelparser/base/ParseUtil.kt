package org.wse.modelcopilot.util.text2modelparser.base

import com.ibm.icu.text.SymbolTable
import org.wse.modelcopilot.metamodel.generated.kerml.elements.*

object ParseUtil {
    /**
     * Establish bidirectional relationship between a Relationship and its ownedRelatedElement
     */
    fun addRelatedElement(relationship: Relationship, element: Element) {
        relationship.ownedRelatedElement.add(element)
        element.owningRelationship = relationship
    }

    /**
     * Establish bidirectional relationship between a Element and its ownedRelationship
     */
    fun addRelationship(element: Element, relationship: Relationship) {
        element.ownedRelationship.add(relationship)

    }

    /**
     * Find the decl corresponding to the scope
     */
    fun findDeclForScope(scope: Scope) : Decl? {
        return scope.parent?.nameMap?.get(scope.name)?.firstOrNull()
    }

    /**
     * Find the scope corresponding to the decl
     */
    fun findScopeForDecl(decl: Decl): Scope? {
        return decl.scope.children.firstOrNull{it.name == decl.element.declaredName}
    }

    /**
     * Find the scope corresponding to the decl, and merge scope of all parent class of the decl
     * 返回包含所有父类的作用域 不是父作用域
     */
    fun findScopeForDeclWithParent(decl: Decl, symbolTable: Map<Element, Decl>): Scope? {
        val scope = decl.scope.children.firstOrNull{it.name == decl.element.declaredName} ?: Scope()
        val parentClassScope = getParentClassScope(decl.element, symbolTable)
        if (parentClassScope != null) { // 存在父类作用域
            scope.merge(parentClassScope)
        }
        if (scope.isEmpty()) return null
        return scope
    }

    /**
     * Get the scope of all parent class of an element
     */
    fun getParentClassScope(element: Element, symbolTable: Map<Element, Decl>) : Scope? {
        val scope = Scope()
        element.ownedRelationship.forEach { relationShip ->
            val targetElement = when (relationShip) {
                is FeatureTyping -> relationShip.type
                is Subclassification -> relationShip.superclassifier
                is Subsetting -> relationShip.subsettedFeature
                is Redefinition -> relationShip.redefinedFeature //TODO Redefinition是Subsetting的子类 不知道怎么处理
                else -> null
            }
            targetElement?.let { element -> // 存在父类元素
                symbolTable[element]?.let { targetDecl -> // 从符号表得到父类元素的decl
                    findScopeForDecl(targetDecl)?.let { scope.merge(it) }
                    getParentClassScope(targetDecl.element, symbolTable)?.let { scope.merge(it) } // 如果找到的父类还有父类，递归把它们都加入
                }
            }
        }
        if (scope.isEmpty()) return null
        return scope
    }

}