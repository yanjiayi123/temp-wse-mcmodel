package org.wse.modelcopilot.metamodel.generated.sysmlv2.elements

/**
 *  This class namely AnalysisCaseUsage is automatically generated at 2024-12-12T10:08:45.833188
 *  More info can be conducted with https://www.omg.org/spec/SysML/20240201/AnalysisCaseUsage
 */


interface AnalysisCaseUsage : CaseUsage {
    var analysisAction : MutableList<org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.ActionUsage>
    var analysisCaseDefinition : org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.AnalysisCaseDefinition?
    var resultExpression : org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.Expression?
}
