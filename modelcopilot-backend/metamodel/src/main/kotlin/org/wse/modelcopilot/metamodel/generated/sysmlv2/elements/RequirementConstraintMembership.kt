package org.wse.modelcopilot.metamodel.generated.sysmlv2.elements

/**
 *  This class namely RequirementConstraintMembership is automatically generated at 2025-02-18T21:49:09.524235
 *  More info can be conducted with https://www.omg.org/spec/SysML/20240201/RequirementConstraintMembership
 */


interface RequirementConstraintMembership : org.wse.modelcopilot.metamodel.generated.kerml.elements.FeatureMembership {
    var kind : org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.RequirementConstraintKind?
    var ownedConstraint : org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.ConstraintUsage
    var referencedConstraint : org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.ConstraintUsage
}
