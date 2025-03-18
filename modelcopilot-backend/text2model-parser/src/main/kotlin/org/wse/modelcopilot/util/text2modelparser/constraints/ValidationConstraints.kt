package org.wse.modelcopilot.util.text2modelparser.constraints

import org.wse.modelcopilot.metamodel.generated.kerml.elements.*
import org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.*
import org.wse.modelcopilot.util.text2modelparser.base.Decl

// Processing validation constraints
class ValidationConstraints(val globalSymbolTable : MutableList<Element>) {

    // TODO
    fun processElement(element: Element) {
        element.ownedRelationship.forEach {
            processElement(it)
        }

        // TODO: validateElementIsImpliedIncluded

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
        when (namespace) {
            is Type -> processType(namespace)
        }
    }

    // TODO
    private fun processType(type: Type) {
        when (type) {
            is Feature -> processFeature(type)
        }
    }

    // TODO
    private fun processFeature(feature: Feature) {
        when (feature) {
            is Usage -> processUsage(feature)
        }
    }

    // TODO
    private fun processUsage(usage: Usage) {
        usage.isReference = !usage.isComposite!!
        // validateUsageIsReferential
        if (usage.direction != null || usage.isEnd == true || usage.featuringType.isEmpty()) {
            usage.isComposite = false
            usage.isReference = !usage.isComposite!!
        }
        when (usage) {
            is ReferenceUsage -> processReferenceUsage(usage)
            is AttributeUsage -> processAttributeUsage(usage)
        }
    }

    private fun processReferenceUsage(referenceUsage: ReferenceUsage) {
        // validateReferenceUsageIsReference
        referenceUsage.isComposite = false
        referenceUsage.isReference = !referenceUsage.isComposite!!
    }

    private fun processAttributeUsage(attributeUsage: AttributeUsage) {
        // validateAttributeUsageIsReference
        attributeUsage.isComposite = false
        attributeUsage.isReference = !attributeUsage.isComposite!!
    }

}