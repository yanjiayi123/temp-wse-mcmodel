package org.wse.modelcopilot.metamodel.generated.sysmlv2.elements

/**
 *  This class namely VerificationCaseUsage is automatically generated at 2024-12-12T01:07:59.913784
 *  More info can be conducted with https://www.omg.org/spec/SysML/20240201/VerificationCaseUsage
 */


interface VerificationCaseUsage : CaseUsage {
    var verificationCaseDefinition : org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.VerificationCaseDefinition?
    var verifiedRequirement : MutableList<org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.RequirementUsage>
}
