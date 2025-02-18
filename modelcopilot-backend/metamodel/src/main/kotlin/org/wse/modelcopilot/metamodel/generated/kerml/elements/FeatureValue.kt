package org.wse.modelcopilot.metamodel.generated.kerml.elements

/**
 *  This class namely FeatureValue is automatically generated at 2025-02-18T21:49:09.392740
 *  More info can be conducted with https://www.omg.org/spec/KerML/20240201/FeatureValue
 */


interface FeatureValue : org.wse.modelcopilot.metamodel.generated.kerml.elements.OwningMembership {
    var featureWithValue : org.wse.modelcopilot.metamodel.generated.kerml.elements.Feature
    var isDefault : Boolean?
    var isInitial : Boolean?
    var value : org.wse.modelcopilot.metamodel.generated.kerml.elements.Expression
}
