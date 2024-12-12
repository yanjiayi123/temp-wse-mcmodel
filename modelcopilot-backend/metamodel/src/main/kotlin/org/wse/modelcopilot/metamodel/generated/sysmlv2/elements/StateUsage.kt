package org.wse.modelcopilot.metamodel.generated.sysmlv2.elements

/**
 *  This class namely StateUsage is automatically generated at 2024-12-12T10:08:45.823215
 *  More info can be conducted with https://www.omg.org/spec/SysML/20240201/StateUsage
 */


interface StateUsage : ActionUsage {
    var doAction : org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.ActionUsage?
    var entryAction : org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.ActionUsage?
    var exitAction : org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.ActionUsage?
    var isParallel : Boolean?
    var stateDefinition : MutableList<org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.Behavior>
}
