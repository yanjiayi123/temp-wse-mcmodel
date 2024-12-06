package org.wse.modelcopilot.metamodel.generated.sysmlv2.elements

/**
 *  This class namely TextualRepresentation is automatically generated at 2024-12-06T15:40:45.667364
 *  More info can be conducted with https://www.omg.org/spec/SysML/20240201/TextualRepresentation
 */


class TextualRepresentation (
    var aliasIds : MutableList<String>,
    var annotatedElement : MutableList<Element>,
    var annotation : MutableList<Annotation>,
    var body : String,
    var declaredName : String?,
    var declaredShortName : String?,
    var documentation : MutableList<Documentation>,
    var elementId : String?,
    var isImpliedIncluded : Boolean?,
    var isLibraryElement : Boolean?,
    var language : String,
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
    var representedElement : Element,
    var shortName : String?,
    var textualRepresentation : MutableList<TextualRepresentation>
)
