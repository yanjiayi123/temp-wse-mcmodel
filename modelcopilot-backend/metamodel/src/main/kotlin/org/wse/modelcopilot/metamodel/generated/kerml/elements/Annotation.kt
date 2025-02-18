package org.wse.modelcopilot.metamodel.generated.kerml.elements

/**
 *  This class namely Annotation is automatically generated at 2025-02-18T19:08:49.427448
 *  More info can be conducted with https://www.omg.org/spec/KerML/20230201/Annotation
 */


interface Annotation : Relationship {
    var annotatedElement : org.wse.modelcopilot.metamodel.generated.kerml.elements.Element
    var annotatingElement : org.wse.modelcopilot.metamodel.generated.kerml.elements.AnnotatingElement
    var owningAnnotatedElement : org.wse.modelcopilot.metamodel.generated.kerml.elements.Element?
}
