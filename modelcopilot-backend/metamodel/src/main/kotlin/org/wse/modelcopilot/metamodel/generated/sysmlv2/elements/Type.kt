package org.wse.modelcopilot.metamodel.generated.sysmlv2.elements

/**
 *  This class namely Type is automatically generated at 2024-12-12T01:07:59.853099
 *  More info can be conducted with https://www.omg.org/spec/SysML/20240201/Type
 */


interface Type : Namespace {
    var differencingType : MutableList<org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.Type>
    var directedFeature : MutableList<org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.Feature>
    var endFeature : MutableList<org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.Feature>
    var feature : MutableList<org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.Feature>
    var featureMembership : MutableList<org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.FeatureMembership>
    var inheritedFeature : MutableList<org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.Feature>
    var inheritedMembership : MutableList<org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.Membership>
    var input : MutableList<org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.Feature>
    var intersectingType : MutableList<org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.Type>
    var isAbstract : Boolean?
    var isConjugated : Boolean?
    var isSufficient : Boolean?
    var multiplicity : org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.Multiplicity?
    var output : MutableList<org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.Feature>
    var ownedConjugator : org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.Conjugation?
    var ownedDifferencing : MutableList<org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.Differencing>
    var ownedDisjoining : MutableList<org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.Disjoining>
    var ownedEndFeature : MutableList<org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.Feature>
    var ownedFeature : MutableList<org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.Feature>
    var ownedFeatureMembership : MutableList<org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.FeatureMembership>
    var ownedIntersecting : MutableList<org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.Intersecting>
    var ownedSpecialization : MutableList<org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.Specialization>
    var ownedUnioning : MutableList<org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.Unioning>
    var unioningType : MutableList<org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.Type>
}
