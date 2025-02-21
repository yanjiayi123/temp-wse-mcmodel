package org.wse.modelcopilot.metamodel.generated.sysmlv2.elements

/**
 *  This class namely TransitionUsage is automatically generated at 2025-02-21T14:15:47.288218
 *  More info can be conducted with https://www.omg.org/spec/SysML/20240201/TransitionUsage
 */


interface TransitionUsage : org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.ActionUsage {
    var effectAction : MutableList<org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.ActionUsage>
    var guardExpression : MutableList<org.wse.modelcopilot.metamodel.generated.kerml.elements.Expression>
    var source : org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.ActionUsage
    var succession : org.wse.modelcopilot.metamodel.generated.kerml.elements.Succession
    var target : org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.ActionUsage
    var triggerAction : MutableList<org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.AcceptActionUsage>
}
