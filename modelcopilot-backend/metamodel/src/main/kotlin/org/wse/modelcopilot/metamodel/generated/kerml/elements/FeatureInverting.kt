package org.wse.modelcopilot.metamodel.generated.kerml.elements

/**
 *  This class namely FeatureInverting is automatically generated at 2025-02-18T19:08:49.432023
 *  More info can be conducted with https://www.omg.org/spec/KerML/20230201/FeatureInverting
 */


interface FeatureInverting : Relationship {
    var featureInverted : org.wse.modelcopilot.metamodel.generated.kerml.elements.Feature
    var invertingFeature : org.wse.modelcopilot.metamodel.generated.kerml.elements.Feature
    var owningFeature : org.wse.modelcopilot.metamodel.generated.kerml.elements.Feature?
}
