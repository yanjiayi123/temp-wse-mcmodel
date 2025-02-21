package org.wse.modelcopilot.metamodel.generated.sysmlv2.elements

/**
 *  This class namely OccurrenceUsage is automatically generated at 2025-02-21T14:15:47.275230
 *  More info can be conducted with https://www.omg.org/spec/SysML/20240201/OccurrenceUsage
 */


interface OccurrenceUsage : org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.Usage {
    var individualDefinition : org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.OccurrenceDefinition?
    var isIndividual : Boolean?
    var occurrenceDefinition : MutableList<org.wse.modelcopilot.metamodel.generated.kerml.elements.Class>
    var portionKind : org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.PortionKind?
}
