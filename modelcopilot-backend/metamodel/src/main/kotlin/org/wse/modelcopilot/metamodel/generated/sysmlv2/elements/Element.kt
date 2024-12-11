package org.wse.modelcopilot.metamodel.generated.sysmlv2.elements

/**
 *  This class namely Element is automatically generated at 2024-12-12T01:07:59.863232
 *  More info can be conducted with https://www.omg.org/spec/SysML/20240201/Element
 */


interface Element {
    var aliasIds : MutableList<String>
    var declaredName : String?
    var declaredShortName : String?
    var documentation : MutableList<org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.Documentation>
    var elementId : String?
    var isImpliedIncluded : Boolean?
    var isLibraryElement : Boolean?
    var name : String?
    var ownedAnnotation : MutableList<org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.Annotation>
    var ownedElement : MutableList<org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.Element>
    var ownedRelationship : MutableList<org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.Relationship>
    var owner : org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.Element?
    var owningMembership : org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.OwningMembership?
    var owningNamespace : org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.Namespace?
    var owningRelationship : org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.Relationship?
    var qualifiedName : String?
    var shortName : String?
    var textualRepresentation : MutableList<org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.TextualRepresentation>
}
