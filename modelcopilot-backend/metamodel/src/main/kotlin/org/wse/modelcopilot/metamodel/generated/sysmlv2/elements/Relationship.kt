package org.wse.modelcopilot.metamodel.generated.sysmlv2.elements

/**
 *  This class namely Relationship is automatically generated at 2024-12-12T01:07:59.863596
 *  More info can be conducted with https://www.omg.org/spec/SysML/20240201/Relationship
 */


interface Relationship : Element {
    var isImplied : Boolean?
    var ownedRelatedElement : MutableList<org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.Element>
    var owningRelatedElement : org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.Element?
    var relatedElement : MutableList<org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.Element>
    var source : MutableList<org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.Element>
    var target : MutableList<org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.Element>
}
