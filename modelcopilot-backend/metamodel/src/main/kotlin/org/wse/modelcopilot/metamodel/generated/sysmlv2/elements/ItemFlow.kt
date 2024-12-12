package org.wse.modelcopilot.metamodel.generated.sysmlv2.elements

/**
 *  This class namely ItemFlow is automatically generated at 2024-12-12T10:08:45.792170
 *  More info can be conducted with https://www.omg.org/spec/SysML/20240201/ItemFlow
 */


interface ItemFlow : Connector, Step {
    var interaction : MutableList<org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.Interaction>
    var itemFeature : org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.ItemFeature?
    var itemFlowEnd : MutableList<org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.ItemFlowEnd>
    var itemType : MutableList<org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.Classifier>
    var sourceOutputFeature : org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.Feature?
    var targetInputFeature : org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.Feature?
}
