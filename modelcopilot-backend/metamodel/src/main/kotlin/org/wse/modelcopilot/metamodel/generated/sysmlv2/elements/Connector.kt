package org.wse.modelcopilot.metamodel.generated.sysmlv2.elements

/**
 *  This class namely Connector is automatically generated at 2024-12-12T01:07:59.831913
 *  More info can be conducted with https://www.omg.org/spec/SysML/20240201/Connector
 */


interface Connector : Feature, Relationship {
    var association : MutableList<org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.Association>
    var connectorEnd : MutableList<org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.Feature>
    var relatedFeature : MutableList<org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.Feature>
    var sourceFeature : org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.Feature?
    var targetFeature : MutableList<org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.Feature>
}
