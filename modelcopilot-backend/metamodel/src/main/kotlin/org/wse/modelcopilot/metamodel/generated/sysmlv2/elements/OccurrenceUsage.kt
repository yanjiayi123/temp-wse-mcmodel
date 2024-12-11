package org.wse.modelcopilot.metamodel.generated.sysmlv2.elements

/**
 *  This class namely OccurrenceUsage is automatically generated at 2024-12-12T01:07:59.885641
 *  More info can be conducted with https://www.omg.org/spec/SysML/20240201/OccurrenceUsage
 */


interface OccurrenceUsage : Usage {
    var individualDefinition : org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.OccurrenceDefinition?
    var isIndividual : Boolean?
    var occurrenceDefinition : MutableList<org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.Class>
    var portionKind : org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.PortionKind?
}
