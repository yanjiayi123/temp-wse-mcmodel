package org.wse.modelcopilot.metamodel.generated.sysmlv2.elements

/**
 *  This class namely IfActionUsage is automatically generated at 2025-02-18T21:49:09.506498
 *  More info can be conducted with https://www.omg.org/spec/SysML/20240201/IfActionUsage
 */


interface IfActionUsage : org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.ActionUsage {
    var elseAction : org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.ActionUsage?
    var ifArgument : org.wse.modelcopilot.metamodel.generated.kerml.elements.Expression
    var thenAction : org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.ActionUsage
}
