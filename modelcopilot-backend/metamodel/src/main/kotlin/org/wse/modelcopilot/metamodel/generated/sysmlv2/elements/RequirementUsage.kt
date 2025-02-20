package org.wse.modelcopilot.metamodel.generated.sysmlv2.elements

/**
 *  This class namely RequirementUsage is automatically generated at 2025-02-18T21:49:09.525085
 *  More info can be conducted with https://www.omg.org/spec/SysML/20240201/RequirementUsage
 */


interface RequirementUsage : org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.ConstraintUsage {
    var actorParameter : MutableList<org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.PartUsage>
    var assumedConstraint : MutableList<org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.ConstraintUsage>
    var framedConcern : MutableList<org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.ConcernUsage>
    var reqId : String?
    var requiredConstraint : MutableList<org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.ConstraintUsage>
    var requirementDefinition : org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.RequirementDefinition?
    var stakeholderParameter : MutableList<org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.PartUsage>
    var subjectParameter : org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.Usage
    var text : MutableList<String>
}
