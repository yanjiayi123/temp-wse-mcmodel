package org.wse.modelcopilot.metamodel.generated.sysmlv2.elements

/**
 *  This class namely RequirementConstraintMembership is automatically generated at 2024-12-12T10:08:45.862425
 *  More info can be conducted with https://www.omg.org/spec/SysML/20240201/RequirementConstraintMembership
 */


interface RequirementConstraintMembership : FeatureMembership {
    var kind : org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.RequirementConstraintKind?
    var ownedConstraint : org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.ConstraintUsage
    var referencedConstraint : org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.ConstraintUsage
}
