package org.wse.modelcopilot.metamodel.generated.sysmlv2.elements

/**
 *  This class namely FeatureValue is automatically generated at 2024-12-12T10:08:45.783754
 *  More info can be conducted with https://www.omg.org/spec/SysML/20240201/FeatureValue
 */


interface FeatureValue : OwningMembership {
    var featureWithValue : org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.Feature
    var isDefault : Boolean?
    var isInitial : Boolean?
    var value : org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.Expression
}
