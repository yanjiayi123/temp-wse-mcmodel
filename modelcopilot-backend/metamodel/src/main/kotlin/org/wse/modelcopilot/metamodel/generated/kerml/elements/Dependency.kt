package org.wse.modelcopilot.metamodel.generated.kerml.elements

/**
 *  This class namely Dependency is automatically generated at 2025-02-18T19:08:49.426087
 *  More info can be conducted with https://www.omg.org/spec/KerML/20230201/Dependency
 */


interface Dependency : Relationship {
    var client : MutableList<org.wse.modelcopilot.metamodel.generated.kerml.elements.Element>
    var supplier : MutableList<org.wse.modelcopilot.metamodel.generated.kerml.elements.Element>
}
