package org.wse.modelcopilot.metamodel.generated.sysmlv2.elements

/**
 *  This class namely ViewDefinition is automatically generated at 2025-02-21T14:15:47.292345
 *  More info can be conducted with https://www.omg.org/spec/SysML/20240201/ViewDefinition
 */


interface ViewDefinition : org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.PartDefinition {
    var satisfiedViewpoint : MutableList<org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.ViewpointUsage>
    var view : MutableList<org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.ViewUsage>
    var viewCondition : MutableList<org.wse.modelcopilot.metamodel.generated.kerml.elements.Expression>
    var viewRendering : org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.RenderingUsage?
}
