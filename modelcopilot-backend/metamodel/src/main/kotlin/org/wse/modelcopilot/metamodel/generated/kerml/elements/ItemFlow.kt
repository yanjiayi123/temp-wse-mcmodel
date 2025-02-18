package org.wse.modelcopilot.metamodel.generated.kerml.elements

/**
 *  This class namely ItemFlow is automatically generated at 2025-02-18T19:08:49.464236
 *  More info can be conducted with https://www.omg.org/spec/KerML/20230201/ItemFlow
 */


interface ItemFlow : Connector, Step {
    var interaction : MutableList<org.wse.modelcopilot.metamodel.generated.kerml.elements.Interaction>
    var itemFeature : org.wse.modelcopilot.metamodel.generated.kerml.elements.ItemFeature?
    var itemFlowEnd : MutableList<org.wse.modelcopilot.metamodel.generated.kerml.elements.ItemFlowEnd>
    var itemType : MutableList<org.wse.modelcopilot.metamodel.generated.kerml.elements.Classifier>
    var sourceOutputFeature : org.wse.modelcopilot.metamodel.generated.kerml.elements.Feature?
    var targetInputFeature : org.wse.modelcopilot.metamodel.generated.kerml.elements.Feature?
}
