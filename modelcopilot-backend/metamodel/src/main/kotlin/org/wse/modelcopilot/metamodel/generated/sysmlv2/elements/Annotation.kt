package org.wse.modelcopilot.metamodel.generated.sysmlv2.elements

/**
 *  This class namely Annotation is automatically generated at 2024-12-12T10:08:45.815911
 *  More info can be conducted with https://www.omg.org/spec/SysML/20240201/Annotation
 */


interface Annotation : Relationship {
    var annotatedElement : org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.Element
    var annotatingElement : org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.AnnotatingElement
    var owningAnnotatedElement : org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.Element?
    var owningAnnotatingElement : org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.AnnotatingElement?
}
