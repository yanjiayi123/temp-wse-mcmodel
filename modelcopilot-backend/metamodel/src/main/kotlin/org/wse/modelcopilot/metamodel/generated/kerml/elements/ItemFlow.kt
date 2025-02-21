package org.wse.modelcopilot.metamodel.generated.kerml.elements

/**
 *  This class namely ItemFlow is automatically generated at 2025-02-21T14:15:47.188313
 *  More info can be conducted with https://www.omg.org/spec/KerML/20240201/ItemFlow
 */


interface ItemFlow : org.wse.modelcopilot.metamodel.generated.kerml.elements.Connector, org.wse.modelcopilot.metamodel.generated.kerml.elements.Step {
    var interaction : MutableList<org.wse.modelcopilot.metamodel.generated.kerml.elements.Interaction>
    var itemFeature : org.wse.modelcopilot.metamodel.generated.kerml.elements.ItemFeature?
    var itemFlowEnd : MutableList<org.wse.modelcopilot.metamodel.generated.kerml.elements.ItemFlowEnd>
    var itemType : MutableList<org.wse.modelcopilot.metamodel.generated.kerml.elements.Classifier>
    var sourceOutputFeature : org.wse.modelcopilot.metamodel.generated.kerml.elements.Feature?
    var targetInputFeature : org.wse.modelcopilot.metamodel.generated.kerml.elements.Feature?
}
