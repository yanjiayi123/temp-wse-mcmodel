package org.wse.modelcopilot.metamodel.generated.sysmlv2.elements

/**
 *  This class namely CaseUsage is automatically generated at 2024-12-12T10:08:45.845547
 *  More info can be conducted with https://www.omg.org/spec/SysML/20240201/CaseUsage
 */


interface CaseUsage : CalculationUsage {
    var actorParameter : MutableList<org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.PartUsage>
    var caseDefinition : org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.CaseDefinition?
    var objectiveRequirement : org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.RequirementUsage?
    var subjectParameter : org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.Usage
}
