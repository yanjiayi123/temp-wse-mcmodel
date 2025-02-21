package org.wse.modelcopilot.metamodel.generated.kerml.elements

/**
 *  This class namely Type is automatically generated at 2025-02-21T14:15:47.205666
 *  More info can be conducted with https://www.omg.org/spec/KerML/20240201/Type
 */


interface Type : org.wse.modelcopilot.metamodel.generated.kerml.elements.Namespace {
    var differencingType : MutableList<org.wse.modelcopilot.metamodel.generated.kerml.elements.Type>
    var directedFeature : MutableList<org.wse.modelcopilot.metamodel.generated.kerml.elements.Feature>
    var endFeature : MutableList<org.wse.modelcopilot.metamodel.generated.kerml.elements.Feature>
    var feature : MutableList<org.wse.modelcopilot.metamodel.generated.kerml.elements.Feature>
    var featureMembership : MutableList<org.wse.modelcopilot.metamodel.generated.kerml.elements.FeatureMembership>
    var inheritedFeature : MutableList<org.wse.modelcopilot.metamodel.generated.kerml.elements.Feature>
    var inheritedMembership : MutableList<org.wse.modelcopilot.metamodel.generated.kerml.elements.Membership>
    var input : MutableList<org.wse.modelcopilot.metamodel.generated.kerml.elements.Feature>
    var intersectingType : MutableList<org.wse.modelcopilot.metamodel.generated.kerml.elements.Type>
    var isAbstract : Boolean?
    var isConjugated : Boolean?
    var isSufficient : Boolean?
    var multiplicity : org.wse.modelcopilot.metamodel.generated.kerml.elements.Multiplicity?
    var output : MutableList<org.wse.modelcopilot.metamodel.generated.kerml.elements.Feature>
    var ownedConjugator : org.wse.modelcopilot.metamodel.generated.kerml.elements.Conjugation?
    var ownedDifferencing : MutableList<org.wse.modelcopilot.metamodel.generated.kerml.elements.Differencing>
    var ownedDisjoining : MutableList<org.wse.modelcopilot.metamodel.generated.kerml.elements.Disjoining>
    var ownedEndFeature : MutableList<org.wse.modelcopilot.metamodel.generated.kerml.elements.Feature>
    var ownedFeature : MutableList<org.wse.modelcopilot.metamodel.generated.kerml.elements.Feature>
    var ownedFeatureMembership : MutableList<org.wse.modelcopilot.metamodel.generated.kerml.elements.FeatureMembership>
    var ownedIntersecting : MutableList<org.wse.modelcopilot.metamodel.generated.kerml.elements.Intersecting>
    var ownedSpecialization : MutableList<org.wse.modelcopilot.metamodel.generated.kerml.elements.Specialization>
    var ownedUnioning : MutableList<org.wse.modelcopilot.metamodel.generated.kerml.elements.Unioning>
    var unioningType : MutableList<org.wse.modelcopilot.metamodel.generated.kerml.elements.Type>
}
