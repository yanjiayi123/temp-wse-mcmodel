package org.wse.modelcopilot.metamodel.generated.kerml.elements

/**
 *  This class namely Connector is automatically generated at 2025-02-18T21:49:09.376121
 *  More info can be conducted with https://www.omg.org/spec/KerML/20240201/Connector
 */


interface Connector : org.wse.modelcopilot.metamodel.generated.kerml.elements.Feature, org.wse.modelcopilot.metamodel.generated.kerml.elements.Relationship {
    var association : MutableList<org.wse.modelcopilot.metamodel.generated.kerml.elements.Association>
    var connectorEnd : MutableList<org.wse.modelcopilot.metamodel.generated.kerml.elements.Feature>
    var relatedFeature : MutableList<org.wse.modelcopilot.metamodel.generated.kerml.elements.Feature>
    var sourceFeature : org.wse.modelcopilot.metamodel.generated.kerml.elements.Feature?
    var targetFeature : MutableList<org.wse.modelcopilot.metamodel.generated.kerml.elements.Feature>
}
