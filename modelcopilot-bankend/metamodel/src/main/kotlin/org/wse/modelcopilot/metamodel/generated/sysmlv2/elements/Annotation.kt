package org.wse.modelcopilot.metamodel.generated.sysmlv2.elements

/**
 *  This class namely Annotation is automatically generated at 2024-12-06T15:40:45.665366400
 *  More info can be conducted with https://www.omg.org/spec/SysML/20240201/Annotation
 */


class Annotation (
    var aliasIds : MutableList<String>,
    var annotatedElement : Element,
    var annotatingElement : AnnotatingElement,
    var declaredName : String?,
    var declaredShortName : String?,
    var documentation : MutableList<Documentation>,
    var elementId : String?,
    var isImplied : Boolean?,
    var isImpliedIncluded : Boolean?,
    var isLibraryElement : Boolean?,
    var name : String?,
    var ownedAnnotation : MutableList<Annotation>,
    var ownedElement : MutableList<Element>,
    var ownedRelatedElement : MutableList<Element>,
    var ownedRelationship : MutableList<Relationship>,
    var owner : Element?,
    var owningAnnotatedElement : Element?,
    var owningAnnotatingElement : AnnotatingElement?,
    var owningMembership : OwningMembership?,
    var owningNamespace : Namespace?,
    var owningRelatedElement : Element?,
    var owningRelationship : Relationship?,
    var qualifiedName : String?,
    var relatedElement : MutableList<Element>,
    var shortName : String?,
    var source : MutableList<Element>,
    var target : MutableList<Element>,
    var textualRepresentation : MutableList<TextualRepresentation>
)
