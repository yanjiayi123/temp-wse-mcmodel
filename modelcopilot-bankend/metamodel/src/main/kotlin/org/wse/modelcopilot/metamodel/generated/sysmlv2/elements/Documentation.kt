package org.wse.modelcopilot.metamodel.generated.sysmlv2.elements

/**
 *  This class namely Documentation is automatically generated at 2024-12-06T15:40:45.667364
 *  More info can be conducted with https://www.omg.org/spec/SysML/20240201/Documentation
 */


class Documentation (
    var aliasIds : MutableList<String>,
    var annotatedElement : MutableList<Element>,
    var annotation : MutableList<Annotation>,
    var body : String,
    var declaredName : String?,
    var declaredShortName : String?,
    var documentation : MutableList<Documentation>,
    var documentedElement : Element,
    var elementId : String?,
    var isImpliedIncluded : Boolean?,
    var isLibraryElement : Boolean?,
    var locale : String?,
    var name : String?,
    var ownedAnnotatingRelationship : MutableList<Annotation>,
    var ownedAnnotation : MutableList<Annotation>,
    var ownedElement : MutableList<Element>,
    var ownedRelationship : MutableList<Relationship>,
    var owner : Element?,
    var owningMembership : OwningMembership?,
    var owningNamespace : Namespace?,
    var owningRelationship : Relationship?,
    var qualifiedName : String?,
    var shortName : String?,
    var textualRepresentation : MutableList<TextualRepresentation>
)
