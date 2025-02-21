package org.wse.modelcopilot.metamodel.generated.kerml.elements

/**
 *  This class namely Relationship is automatically generated at 2025-02-21T14:15:47.201269
 *  More info can be conducted with https://www.omg.org/spec/KerML/20240201/Relationship
 */


interface Relationship : org.wse.modelcopilot.metamodel.generated.kerml.elements.Element {
    var isImplied : Boolean?
    var ownedRelatedElement : MutableList<org.wse.modelcopilot.metamodel.generated.kerml.elements.Element>
    var owningRelatedElement : org.wse.modelcopilot.metamodel.generated.kerml.elements.Element?
    var relatedElement : MutableList<org.wse.modelcopilot.metamodel.generated.kerml.elements.Element>
    var source : MutableList<org.wse.modelcopilot.metamodel.generated.kerml.elements.Element>
    var target : MutableList<org.wse.modelcopilot.metamodel.generated.kerml.elements.Element>
}
