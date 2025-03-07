package org.wse.modelcopilot.util.text2modelparser.base

import org.wse.modelcopilot.metamodel.generated.kerml.elements.*
import org.wse.modelcopilot.util.text2modelparser.base.finder.RedefineAssignment
import org.wse.modelcopilot.util.text2modelparser.base.finder.ReferenceAssignment
import com.google.gson.JsonParser
import org.wse.modelcopilot.util.text2modelparser.kerml.KerMLFile
import org.wse.modelcopilot.util.text2modelparser.sysmlv2.SysMLV2File
import java.io.File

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
     * 返回一个element的所有父类element
     */
    fun findParentClass(element: Element) : List<Element> {
        val list = mutableListOf<Element>()
        element.ownedRelationship.forEach { relationShip ->
            val targetElement = when (relationShip) {
                is FeatureTyping -> relationShip.type
                is Subclassification -> relationShip.superclassifier
                is Redefinition -> relationShip.redefinedFeature
                is Subsetting -> relationShip.subsettedFeature
                else -> null
            }
            targetElement?.let { element -> // 存在父类元素
                list.add(element)
            }
        }
        return list
    }

    /**
     * 处理一组referenceAssignment 需要提供相关的所有元素到Decl的map
     */
    fun processReferenceAssignment(symbolTable: Map<Element, Decl>, referenceAssignmentList: List<ReferenceAssignment<*>>) {
        referenceAssignmentList.forEach {
            if (it is RedefineAssignment) {
                it.nameAnonymous(symbolTable)
            }
        }
        referenceAssignmentList.forEach {
            if (!it.isProcessed) {
                it.process(symbolTable, referenceAssignmentList)
            }
        }
    }

}