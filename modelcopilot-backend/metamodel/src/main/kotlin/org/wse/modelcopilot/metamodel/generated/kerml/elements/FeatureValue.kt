package org.wse.modelcopilot.metamodel.generated.kerml.elements

/**
 *  This class namely FeatureValue is automatically generated at 2025-02-18T19:08:49.462979
 *  More info can be conducted with https://www.omg.org/spec/KerML/20230201/FeatureValue
 */


interface FeatureValue : OwningMembership {
    var featureWithValue : org.wse.modelcopilot.metamodel.generated.kerml.elements.Feature
    var isDefault : Boolean?
    var isInitial : Boolean?
    var value : org.wse.modelcopilot.metamodel.generated.kerml.elements.Expression
}
