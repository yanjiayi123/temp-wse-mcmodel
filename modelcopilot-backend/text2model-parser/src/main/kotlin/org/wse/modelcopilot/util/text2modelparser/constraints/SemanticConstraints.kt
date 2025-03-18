package org.wse.modelcopilot.util.text2modelparser.constraints

import org.wse.modelcopilot.metamodel.generated.kerml.elements.*
import org.wse.modelcopilot.util.text2modelparser.base.Decl

// Processing semantic constraints
class SemanticConstraints(val globalSymbolTable : MutableList<Element>) {

    // TODO
    fun processElement(element: Element) {
        element.ownedRelationship.forEach {
            processElement(it)
        }

        when (element) {
            is Relationship -> processRelationship(element)
            is Namespace -> processNamespace(element)
        }
    }

    // TODO
    private fun processRelationship(relationship: Relationship) {
        relationship.ownedRelatedElement.forEach {
            processElement(it)
        }
    }

    // TODO
    private fun processNamespace(namespace: Namespace) {

    }
}