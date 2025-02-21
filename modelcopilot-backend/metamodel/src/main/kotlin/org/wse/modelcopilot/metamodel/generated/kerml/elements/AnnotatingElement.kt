package org.wse.modelcopilot.metamodel.generated.kerml.elements

/**
 *  This class namely AnnotatingElement is automatically generated at 2025-02-21T14:15:47.143821
 *  More info can be conducted with https://www.omg.org/spec/KerML/20240201/AnnotatingElement
 */


interface AnnotatingElement : org.wse.modelcopilot.metamodel.generated.kerml.elements.Element {
    var annotatedElement : MutableList<org.wse.modelcopilot.metamodel.generated.kerml.elements.Element>
    var annotation : MutableList<org.wse.modelcopilot.metamodel.generated.kerml.elements.Annotation>
    var ownedAnnotatingRelationship : MutableList<org.wse.modelcopilot.metamodel.generated.kerml.elements.Annotation>
    var owningAnnotatingRelationship : org.wse.modelcopilot.metamodel.generated.kerml.elements.Annotation?
}
