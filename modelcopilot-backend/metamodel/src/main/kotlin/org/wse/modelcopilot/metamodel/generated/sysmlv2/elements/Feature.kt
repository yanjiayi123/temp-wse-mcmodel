package org.wse.modelcopilot.metamodel.generated.sysmlv2.elements

/**
 *  This class namely Feature is automatically generated at 2024-12-12T10:08:45.810856
 *  More info can be conducted with https://www.omg.org/spec/SysML/20240201/Feature
 */


interface Feature : Type {
    var chainingFeature : MutableList<org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.Feature>
    var direction : org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.FeatureDirectionKind?
    var endOwningType : org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.Type?
    var featuringType : MutableList<org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.Type>
    var isComposite : Boolean?
    var isDerived : Boolean?
    var isEnd : Boolean?
    var isOrdered : Boolean?
    var isPortion : Boolean?
    var isReadOnly : Boolean?
    var isUnique : Boolean?
    var ownedFeatureChaining : MutableList<org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.FeatureChaining>
    var ownedFeatureInverting : MutableList<org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.FeatureInverting>
    var ownedRedefinition : MutableList<org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.Redefinition>
    var ownedReferenceSubsetting : org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.ReferenceSubsetting?
    var ownedSubsetting : MutableList<org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.Subsetting>
    var ownedTypeFeaturing : MutableList<org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.TypeFeaturing>
    var ownedTyping : MutableList<org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.FeatureTyping>
    var owningFeatureMembership : org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.FeatureMembership?
    var owningType : org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.Type?
    var type : MutableList<org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.Type>
}
