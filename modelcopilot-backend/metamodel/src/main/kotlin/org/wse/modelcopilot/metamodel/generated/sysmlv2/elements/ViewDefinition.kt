package org.wse.modelcopilot.metamodel.generated.sysmlv2.elements

/**
 *  This class namely ViewDefinition is automatically generated at 2024-12-12T10:08:45.868538
 *  More info can be conducted with https://www.omg.org/spec/SysML/20240201/ViewDefinition
 */


interface ViewDefinition : PartDefinition {
    var satisfiedViewpoint : MutableList<org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.ViewpointUsage>
    var view : MutableList<org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.ViewUsage>
    var viewCondition : MutableList<org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.Expression>
    var viewRendering : org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.RenderingUsage?
}
