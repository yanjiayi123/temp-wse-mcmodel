package org.wse.modelcopilot.metamodel.generated.sysmlv2.elements

/**
 *  This class namely RequirementDefinition is automatically generated at 2025-02-21T14:15:47.280906
 *  More info can be conducted with https://www.omg.org/spec/SysML/20240201/RequirementDefinition
 */


interface RequirementDefinition : org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.ConstraintDefinition {
    var actorParameter : MutableList<org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.PartUsage>
    var assumedConstraint : MutableList<org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.ConstraintUsage>
    var framedConcern : MutableList<org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.ConcernUsage>
    var reqId : String?
    var requiredConstraint : MutableList<org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.ConstraintUsage>
    var stakeholderParameter : MutableList<org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.PartUsage>
    var subjectParameter : org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.Usage
    var text : MutableList<String>
}
