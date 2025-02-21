package org.wse.modelcopilot.metamodel.generated.sysmlv2.elements

/**
 *  This class namely StateDefinition is automatically generated at 2025-02-21T14:15:47.284290
 *  More info can be conducted with https://www.omg.org/spec/SysML/20240201/StateDefinition
 */


interface StateDefinition : org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.ActionDefinition {
    var doAction : org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.ActionUsage?
    var entryAction : org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.ActionUsage?
    var exitAction : org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.ActionUsage?
    var isParallel : Boolean?
    var state : MutableList<org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.StateUsage>
}
