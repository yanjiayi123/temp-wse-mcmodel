package org.wse.modelcopilot.metamodel.generated.sysmlv2.elements

/**
 *  This class namely Succession is automatically generated at 2024-12-12T10:08:45.786426
 *  More info can be conducted with https://www.omg.org/spec/SysML/20240201/Succession
 */


interface Succession : Connector {
    var effectStep : MutableList<org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.Step>
    var guardExpression : MutableList<org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.Expression>
    var transitionStep : org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.Step?
    var triggerStep : MutableList<org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.Step>
}
