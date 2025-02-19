package org.wse.modelcopilot.metamodel.generated.kerml.elements

/**
 *  This class namely Annotation is automatically generated at 2025-02-18T21:49:09.362005
 *  More info can be conducted with https://www.omg.org/spec/KerML/20240201/Annotation
 */


interface Annotation : org.wse.modelcopilot.metamodel.generated.kerml.elements.Relationship {
    var annotatedElement : org.wse.modelcopilot.metamodel.generated.kerml.elements.Element
    var annotatingElement : org.wse.modelcopilot.metamodel.generated.kerml.elements.AnnotatingElement
    var ownedAnnotatingElement : org.wse.modelcopilot.metamodel.generated.kerml.elements.AnnotatingElement?
    var owningAnnotatedElement : org.wse.modelcopilot.metamodel.generated.kerml.elements.Element?
    var owningAnnotatingElement : org.wse.modelcopilot.metamodel.generated.kerml.elements.AnnotatingElement?
}
