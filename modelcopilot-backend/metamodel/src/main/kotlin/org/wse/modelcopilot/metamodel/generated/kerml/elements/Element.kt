package org.wse.modelcopilot.metamodel.generated.kerml.elements

/**
 *  This class namely Element is automatically generated at 2025-02-18T19:08:49.424878
 *  More info can be conducted with https://www.omg.org/spec/KerML/20230201/Element
 */


interface Element {
    var aliasIds : MutableList<String>
    var declaredName : String?
    var declaredShortName : String?
    var documentation : MutableList<org.wse.modelcopilot.metamodel.generated.kerml.elements.Documentation>
    var elementId : String?
    var isImpliedIncluded : Boolean?
    var isLibraryElement : Boolean?
    var name : String?
    var ownedAnnotation : MutableList<org.wse.modelcopilot.metamodel.generated.kerml.elements.Annotation>
    var ownedElement : MutableList<org.wse.modelcopilot.metamodel.generated.kerml.elements.Element>
    var ownedRelationship : MutableList<org.wse.modelcopilot.metamodel.generated.kerml.elements.Relationship>
    var owner : org.wse.modelcopilot.metamodel.generated.kerml.elements.Element?
    var owningMembership : org.wse.modelcopilot.metamodel.generated.kerml.elements.OwningMembership?
    var owningNamespace : org.wse.modelcopilot.metamodel.generated.kerml.elements.Namespace?
    var owningRelationship : org.wse.modelcopilot.metamodel.generated.kerml.elements.Relationship?
    var qualifiedName : String?
    var shortName : String?
    var textualRepresentation : MutableList<org.wse.modelcopilot.metamodel.generated.kerml.elements.TextualRepresentation>
}
