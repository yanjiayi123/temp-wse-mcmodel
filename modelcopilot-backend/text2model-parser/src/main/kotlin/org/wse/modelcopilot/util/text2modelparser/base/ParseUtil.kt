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
        relationship.owningRelatedElement = element
    }

    /**
     * Find the decl corresponding to the scope
     */
    fun findDeclForScope(scope: Scope, symbolTable: Map<Element, Decl>) : Decl? {
        return symbolTable[scope.element]
    }

    /**
     * Find the scope corresponding to the decl
     */
    fun findScopeForDecl(decl: Decl): Scope? {
        return decl.scope.children.firstOrNull{it.element == decl.element}
    }

    /**
     * Find the scope corresponding to the decl, and merge scope of all parent class of the decl
     * 返回包含所有父类的作用域 不是父作用域
     */
    fun findScopeForDeclWithParent(decl: Decl, symbolTable: Map<Element, Decl>, referenceAssignmentList: List<ReferenceAssignment<*>>): Scope? {
        val scope = decl.scope.children.firstOrNull{it.name == decl.element.declaredName} ?: Scope()
        val parentClassScope = getParentClassScope(decl.element, symbolTable, referenceAssignmentList)
        if (parentClassScope != null) { // 存在父类作用域
            scope.merge(parentClassScope)
        }
        if (scope.isEmpty()) return null
        return scope
    }

    /**
     * Get the scope of all parent class of an element
     */
    fun getParentClassScope(element: Element, symbolTable: Map<Element, Decl>, referenceAssignmentList: List<ReferenceAssignment<*>>) : Scope? {
        // 如果element有相关的referenceAssignment 先为它处理
        referenceAssignmentList.filter { (it.element as? Relationship)?.owningRelatedElement == element && !it.processed }
            .forEach { it.setProperty(symbolTable, referenceAssignmentList) }

        val scope = Scope()
        element.ownedRelationship.forEach { relationShip ->
            val targetElement = when (relationShip) {
                is FeatureTyping -> relationShip.type
                is Subclassification -> relationShip.superclassifier
                is Redefinition -> relationShip.redefinedFeature
                is Subsetting -> relationShip.subsettedFeature
                else -> null
            }
            targetElement?.let { element -> // 存在父类元素
                symbolTable[element]?.let { targetDecl -> // 从符号表得到父类元素的decl
                    findScopeForDecl(targetDecl)?.let { scope.merge(it) }
                    getParentClassScope(targetDecl.element, symbolTable, referenceAssignmentList)?.let { scope.merge(it) } // 如果找到的父类还有父类，递归把它们都加入
                }
            }
        }
        if (scope.isEmpty()) return null
        return scope
    }

}