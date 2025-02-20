package org.wse.modelcopilot.metamodel.generated.kerml.elements

/**
 *  This class namely Feature is automatically generated at 2025-02-18T21:49:09.385778
 *  More info can be conducted with https://www.omg.org/spec/KerML/20240201/Feature
 */


interface Feature : org.wse.modelcopilot.metamodel.generated.kerml.elements.Type {
    var chainingFeature : MutableList<org.wse.modelcopilot.metamodel.generated.kerml.elements.Feature>
    var crossFeature : org.wse.modelcopilot.metamodel.generated.kerml.elements.Feature?
    var direction : org.wse.modelcopilot.metamodel.generated.kerml.elements.FeatureDirectionKind?
    var endOwningType : org.wse.modelcopilot.metamodel.generated.kerml.elements.Type?
    var featureTarget : org.wse.modelcopilot.metamodel.generated.kerml.elements.Feature?
    var featuringType : MutableList<org.wse.modelcopilot.metamodel.generated.kerml.elements.Type>
    var isComposite : Boolean?
    var isDerived : Boolean?
    var isEnd : Boolean?
    var isOrdered : Boolean?
    var isPortion : Boolean?
    var isReadOnly : Boolean?
    var isUnique : Boolean?
    var ownedCrossSubsetting : org.wse.modelcopilot.metamodel.generated.kerml.elements.CrossSubsetting?
    var ownedFeatureChaining : MutableList<org.wse.modelcopilot.metamodel.generated.kerml.elements.FeatureChaining>
    var ownedFeatureInverting : MutableList<org.wse.modelcopilot.metamodel.generated.kerml.elements.FeatureInverting>
    var ownedRedefinition : MutableList<org.wse.modelcopilot.metamodel.generated.kerml.elements.Redefinition>
    var ownedReferenceSubsetting : org.wse.modelcopilot.metamodel.generated.kerml.elements.ReferenceSubsetting?
    var ownedSubsetting : MutableList<org.wse.modelcopilot.metamodel.generated.kerml.elements.Subsetting>
    var ownedTypeFeaturing : MutableList<org.wse.modelcopilot.metamodel.generated.kerml.elements.TypeFeaturing>
    var ownedTyping : MutableList<org.wse.modelcopilot.metamodel.generated.kerml.elements.FeatureTyping>
    var owningFeatureMembership : org.wse.modelcopilot.metamodel.generated.kerml.elements.FeatureMembership?
    var owningType : org.wse.modelcopilot.metamodel.generated.kerml.elements.Type?
    var type : MutableList<org.wse.modelcopilot.metamodel.generated.kerml.elements.Type>
}
