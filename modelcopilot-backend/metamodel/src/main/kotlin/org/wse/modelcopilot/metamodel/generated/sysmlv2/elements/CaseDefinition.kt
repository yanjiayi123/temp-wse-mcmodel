package org.wse.modelcopilot.metamodel.generated.sysmlv2.elements

/**
 *  This class namely CaseDefinition is automatically generated at 2024-12-12T01:07:59.886294
 *  More info can be conducted with https://www.omg.org/spec/SysML/20240201/CaseDefinition
 */


interface CaseDefinition : CalculationDefinition {
    var actorParameter : MutableList<org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.PartUsage>
    var objectiveRequirement : org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.RequirementUsage?
    var subjectParameter : org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.Usage
}
