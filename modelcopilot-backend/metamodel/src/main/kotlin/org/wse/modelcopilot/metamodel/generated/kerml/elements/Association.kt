package org.wse.modelcopilot.metamodel.generated.kerml.elements

/**
 *  This class namely Association is automatically generated at 2025-02-18T21:49:09.363280
 *  More info can be conducted with https://www.omg.org/spec/KerML/20240201/Association
 */


interface Association : org.wse.modelcopilot.metamodel.generated.kerml.elements.Classifier, org.wse.modelcopilot.metamodel.generated.kerml.elements.Relationship {
    var associationEnd : MutableList<org.wse.modelcopilot.metamodel.generated.kerml.elements.Feature>
    var relatedType : MutableList<org.wse.modelcopilot.metamodel.generated.kerml.elements.Type>
    var sourceType : org.wse.modelcopilot.metamodel.generated.kerml.elements.Type?
    var targetType : MutableList<org.wse.modelcopilot.metamodel.generated.kerml.elements.Type>
}
