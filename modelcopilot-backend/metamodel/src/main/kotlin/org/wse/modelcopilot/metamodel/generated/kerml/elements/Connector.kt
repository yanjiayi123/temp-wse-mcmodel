package org.wse.modelcopilot.metamodel.generated.kerml.elements

/**
 *  This class namely Connector is automatically generated at 2025-02-18T19:08:49.446994
 *  More info can be conducted with https://www.omg.org/spec/KerML/20230201/Connector
 */


interface Connector : Relationship, Feature {
    var association : MutableList<org.wse.modelcopilot.metamodel.generated.kerml.elements.Association>
    var connectorEnd : MutableList<org.wse.modelcopilot.metamodel.generated.kerml.elements.Feature>
    var isDirected : Boolean?
    var relatedFeature : MutableList<org.wse.modelcopilot.metamodel.generated.kerml.elements.Feature>
    var sourceFeature : org.wse.modelcopilot.metamodel.generated.kerml.elements.Feature?
    var targetFeature : MutableList<org.wse.modelcopilot.metamodel.generated.kerml.elements.Feature>
}
