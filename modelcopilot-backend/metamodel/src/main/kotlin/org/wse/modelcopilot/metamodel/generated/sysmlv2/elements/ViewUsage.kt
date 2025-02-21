package org.wse.modelcopilot.metamodel.generated.sysmlv2.elements

/**
 *  This class namely ViewUsage is automatically generated at 2025-02-21T14:15:47.293306
 *  More info can be conducted with https://www.omg.org/spec/SysML/20240201/ViewUsage
 */


interface ViewUsage : org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.PartUsage {
    var exposedElement : MutableList<org.wse.modelcopilot.metamodel.generated.kerml.elements.Element>
    var satisfiedViewpoint : MutableList<org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.ViewpointUsage>
    var viewCondition : MutableList<org.wse.modelcopilot.metamodel.generated.kerml.elements.Expression>
    var viewDefinition : org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.ViewDefinition?
    var viewRendering : org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.RenderingUsage?
}
