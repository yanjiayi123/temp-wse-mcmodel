package org.wse.modelcopilot.metamodel.generated.sysmlv2.elements

/**
 *  This class namely ViewUsage is automatically generated at 2024-12-12T10:08:45.866548
 *  More info can be conducted with https://www.omg.org/spec/SysML/20240201/ViewUsage
 */


interface ViewUsage : PartUsage {
    var exposedElement : MutableList<org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.Element>
    var satisfiedViewpoint : MutableList<org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.ViewpointUsage>
    var viewCondition : MutableList<org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.Expression>
    var viewDefinition : org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.ViewDefinition?
    var viewRendering : org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.RenderingUsage?
}
