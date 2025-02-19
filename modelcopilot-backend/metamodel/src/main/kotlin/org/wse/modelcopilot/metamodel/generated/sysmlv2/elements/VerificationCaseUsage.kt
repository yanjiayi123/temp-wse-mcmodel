package org.wse.modelcopilot.metamodel.generated.sysmlv2.elements

/**
 *  This class namely VerificationCaseUsage is automatically generated at 2025-02-18T21:49:09.543360
 *  More info can be conducted with https://www.omg.org/spec/SysML/20240201/VerificationCaseUsage
 */


interface VerificationCaseUsage : org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.CaseUsage {
    var verificationCaseDefinition : org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.VerificationCaseDefinition?
    var verifiedRequirement : MutableList<org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.RequirementUsage>
}
