package org.wse.modelcopilot.util.text2modelparser.base

import org.wse.modelcopilot.metamodel.generated.kerml.elements.Element
import org.wse.modelcopilot.metamodel.generated.kerml.elements.Relationship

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

}