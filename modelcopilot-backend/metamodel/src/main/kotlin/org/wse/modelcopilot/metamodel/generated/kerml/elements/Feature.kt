package org.wse.modelcopilot.metamodel.generated.kerml.elements

/**
 *  This class namely Feature is automatically generated at 2025-02-18T19:08:49.435272
 *  More info can be conducted with https://www.omg.org/spec/KerML/20230201/Feature
 */


interface Feature : Type {
    var chainingFeature : MutableList<org.wse.modelcopilot.metamodel.generated.kerml.elements.Feature>
    var direction : org.wse.modelcopilot.metamodel.generated.kerml.elements.FeatureDirectionKind?
    var endOwningType : org.wse.modelcopilot.metamodel.generated.kerml.elements.Type?
    var featuringType : MutableList<org.wse.modelcopilot.metamodel.generated.kerml.elements.Type>
    var isComposite : Boolean?
    var isDerived : Boolean?
    var isEnd : Boolean?
    var isOrdered : Boolean?
    var isPortion : Boolean?
    var isReadOnly : Boolean?
    var isUnique : Boolean?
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
