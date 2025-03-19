package org.wse.modelcopilot.util.text2modelparser.constraints

import org.wse.modelcopilot.metamodel.generated.kerml.elements.*
import org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.*

// Processing validation constraints
class ValidationConstraints(val globalSymbolTable : MutableList<Element>) {

    // TODO
    fun processElement(element: Element) {
        element.ownedRelationship.forEach {
            processElement(it)
        }

        // TODO: validateElementIsImpliedIncluded

        if (element is Relationship) processRelationship(element)
        if (element is Namespace) processNamespace(element)

    }

    // TODO
    private fun processRelationship(relationship: Relationship) {
        relationship.ownedRelatedElement.forEach {
            processElement(it)
        }

        if (relationship is Featuring) processFeaturing(relationship)
    }

    // TODO
    private fun processFeaturing(featuring: Featuring) {
        if (featuring is FeatureMembership) processFeatureMembership(featuring)
    }

    // TODO
    private fun processFeatureMembership(featureMembership: FeatureMembership) {
        if (featureMembership is ObjectiveMembership) processObjectiveMembership(featureMembership)
    }

    // TODO
    private fun processObjectiveMembership(objectiveMembership: ObjectiveMembership) {
        // validateObjectiveMembershipIsComposite
        objectiveMembership.ownedObjectiveRequirement.isComposite = true
        objectiveMembership.ownedObjectiveRequirement.isReference = false
    }

    // TODO
    private fun processNamespace(namespace: Namespace) {
        if (namespace is Type) processType(namespace)
    }

    // TODO
    private fun processType(type: Type) {
        if (type is Feature) processFeature(type)
    }

    // TODO
    private fun processFeature(feature: Feature) {
        if (feature is Usage) processUsage(feature)
    }

    // TODO
    private fun processUsage(usage: Usage) {
        usage.isReference = !usage.isComposite!!
        // validateUsageIsReferential
        if (usage.direction != null || usage.isEnd == true || usage.featuringType.isEmpty()) {
            usage.isComposite = false
            usage.isReference = !usage.isComposite!!
        }
        if (usage is ReferenceUsage) processReferenceUsage(usage)
        if (usage is AttributeUsage) processAttributeUsage(usage)
        if (usage is OccurrenceUsage) processOccurrenceUsage(usage)
    }

    private fun processReferenceUsage(referenceUsage: ReferenceUsage) {
        // validateReferenceUsageIsReference
        referenceUsage.isComposite = false
        referenceUsage.isReference = !referenceUsage.isComposite!!
    }

    // TODO
    private fun processAttributeUsage(attributeUsage: AttributeUsage) {
        // validateAttributeUsageIsReference
        attributeUsage.isComposite = false
        attributeUsage.isReference = !attributeUsage.isComposite!!
    }

    // TODO
    private fun processOccurrenceUsage(occurrenceUsage: OccurrenceUsage) {
        if (occurrenceUsage is PortUsage) processPortUsage(occurrenceUsage)
        if (occurrenceUsage is EventOccurrenceUsage) processEventOccurrenceUsage(occurrenceUsage)
    }

    // TODO
    private fun processPortUsage(portUsage: PortUsage) {
        // validatePortUsageIsReference
        if (portUsage.owningType == null || (portUsage.owningType !is PortDefinition && portUsage.owningType !is PortUsage)) {
            portUsage.isComposite = false
            portUsage.isReference = !portUsage.isComposite!!
        }
    }

    // TODO
    private fun processEventOccurrenceUsage(eventOccurrenceUsage: EventOccurrenceUsage) {
        // validateEventOccurrenceUsageIsReference
        eventOccurrenceUsage.isComposite = false
        eventOccurrenceUsage.isReference = !eventOccurrenceUsage.isComposite!!
    }

}