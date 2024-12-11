package org.wse.modelcopilot.metamodel.generated.sysmlv2.elements

/**
 *  This class namely AnnotatingElement is automatically generated at 2024-12-12T01:07:59.864600
 *  More info can be conducted with https://www.omg.org/spec/SysML/20240201/AnnotatingElement
 */


interface AnnotatingElement : Element {
    var annotatedElement : MutableList<org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.Element>
    var annotation : MutableList<org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.Annotation>
    var ownedAnnotatingRelationship : MutableList<org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.Annotation>
}
