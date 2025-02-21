package org.wse.modelcopilot.metamodel.generated.sysmlv2.elements

/**
 *  This class namely StateUsage is automatically generated at 2025-02-21T14:15:47.285198
 *  More info can be conducted with https://www.omg.org/spec/SysML/20240201/StateUsage
 */


interface StateUsage : org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.ActionUsage {
    var doAction : org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.ActionUsage?
    var entryAction : org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.ActionUsage?
    var exitAction : org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.ActionUsage?
    var isParallel : Boolean?
    var stateDefinition : MutableList<org.wse.modelcopilot.metamodel.generated.kerml.elements.Behavior>
}
