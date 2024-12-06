package org.wse.modelcopilot.metamodel.generated.sysmlv2.elements

/**
 *  This class namely RequirementVerificationMembership is automatically generated at 2024-12-06T15:40:45.710018200
 *  More info can be conducted with https://www.omg.org/spec/SysML/20240201/RequirementVerificationMembership
 */


class RequirementVerificationMembership (
    var aliasIds : MutableList<String>,
    var declaredName : String?,
    var declaredShortName : String?,
    var documentation : MutableList<Documentation>,
    var elementId : String?,
    var feature : Feature,
    var isImplied : Boolean?,
    var isImpliedIncluded : Boolean?,
    var isLibraryElement : Boolean?,
    var kind : RequirementConstraintKind?,
    var memberElement : Element,
    var memberElementId : String?,
    var memberName : String?,
    var memberShortName : String?,
    var membershipOwningNamespace : Namespace,
    var name : String?,
    var ownedAnnotation : MutableList<Annotation>,
    var ownedConstraint : ConstraintUsage,
    var ownedElement : MutableList<Element>,
    var ownedMemberElement : Element,
    var ownedMemberElementId : String?,
    var ownedMemberFeature : Feature,
    var ownedMemberName : String?,
    var ownedMemberShortName : String?,
    var ownedRelatedElement : MutableList<Element>,
    var ownedRelationship : MutableList<Relationship>,
    var ownedRequirement : RequirementUsage,
    var owner : Element?,
    var owningMembership : OwningMembership?,
    var owningNamespace : Namespace?,
    var owningRelatedElement : Element?,
    var owningRelationship : Relationship?,
    var owningType : Type,
    var qualifiedName : String?,
    var referencedConstraint : ConstraintUsage,
    var relatedElement : MutableList<Element>,
    var shortName : String?,
    var source : MutableList<Element>,
    var target : MutableList<Element>,
    var textualRepresentation : MutableList<TextualRepresentation>,
    var type : Type,
    var verifiedRequirement : RequirementUsage,
    var visibility : VisibilityKind?
)
