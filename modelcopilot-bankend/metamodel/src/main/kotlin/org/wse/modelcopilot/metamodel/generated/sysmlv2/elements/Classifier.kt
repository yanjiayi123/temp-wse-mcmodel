package org.wse.modelcopilot.metamodel.generated.sysmlv2.elements

/**
 *  This class namely Classifier is automatically generated at 2024-12-06T15:40:45.659890800
 *  More info can be conducted with https://www.omg.org/spec/SysML/20240201/Classifier
 */


class Classifier (
    var aliasIds : MutableList<String>,
    var declaredName : String?,
    var declaredShortName : String?,
    var differencingType : MutableList<Type>,
    var directedFeature : MutableList<Feature>,
    var documentation : MutableList<Documentation>,
    var elementId : String?,
    var endFeature : MutableList<Feature>,
    var feature : MutableList<Feature>,
    var featureMembership : MutableList<FeatureMembership>,
    var importedMembership : MutableList<Membership>,
    var inheritedFeature : MutableList<Feature>,
    var inheritedMembership : MutableList<Membership>,
    var input : MutableList<Feature>,
    var intersectingType : MutableList<Type>,
    var isAbstract : Boolean?,
    var isConjugated : Boolean?,
    var isImpliedIncluded : Boolean?,
    var isLibraryElement : Boolean?,
    var isSufficient : Boolean?,
    var member : MutableList<Element>,
    var membership : MutableList<Membership>,
    var multiplicity : Multiplicity?,
    var name : String?,
    var output : MutableList<Feature>,
    var ownedAnnotation : MutableList<Annotation>,
    var ownedConjugator : Conjugation?,
    var ownedDifferencing : MutableList<Differencing>,
    var ownedDisjoining : MutableList<Disjoining>,
    var ownedElement : MutableList<Element>,
    var ownedEndFeature : MutableList<Feature>,
    var ownedFeature : MutableList<Feature>,
    var ownedFeatureMembership : MutableList<FeatureMembership>,
    var ownedImport : MutableList<Import>,
    var ownedIntersecting : MutableList<Intersecting>,
    var ownedMember : MutableList<Element>,
    var ownedMembership : MutableList<Membership>,
    var ownedRelationship : MutableList<Relationship>,
    var ownedSpecialization : MutableList<Specialization>,
    var ownedSubclassification : MutableList<Subclassification>,
    var ownedUnioning : MutableList<Unioning>,
    var owner : Element?,
    var owningMembership : OwningMembership?,
    var owningNamespace : Namespace?,
    var owningRelationship : Relationship?,
    var qualifiedName : String?,
    var shortName : String?,
    var textualRepresentation : MutableList<TextualRepresentation>,
    var unioningType : MutableList<Type>
)
