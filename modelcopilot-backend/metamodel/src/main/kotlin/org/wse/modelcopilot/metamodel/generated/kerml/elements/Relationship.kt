package org.wse.modelcopilot.metamodel.generated.kerml.elements

/**
 *  This class namely Relationship is automatically generated at 2025-02-18T19:08:49.424019
 *  More info can be conducted with https://www.omg.org/spec/KerML/20230201/Relationship
 */


interface Relationship : Element {
    var isImplied : Boolean?
    var ownedRelatedElement : MutableList<org.wse.modelcopilot.metamodel.generated.kerml.elements.Element>
    var owningRelatedElement : org.wse.modelcopilot.metamodel.generated.kerml.elements.Element?
    var relatedElement : MutableList<org.wse.modelcopilot.metamodel.generated.kerml.elements.Element>
    var source : MutableList<org.wse.modelcopilot.metamodel.generated.kerml.elements.Element>
    var target : MutableList<org.wse.modelcopilot.metamodel.generated.kerml.elements.Element>
}
