package org.wse.modelcopilot.metamodel.generated.kerml.elements

/**
 *  This class namely Association is automatically generated at 2025-02-18T19:08:49.467278
 *  More info can be conducted with https://www.omg.org/spec/KerML/20230201/Association
 */


interface Association : Relationship, Classifier {
    var associationEnd : MutableList<org.wse.modelcopilot.metamodel.generated.kerml.elements.Feature>
    var relatedType : MutableList<org.wse.modelcopilot.metamodel.generated.kerml.elements.Type>
    var sourceType : org.wse.modelcopilot.metamodel.generated.kerml.elements.Type?
    var targetType : MutableList<org.wse.modelcopilot.metamodel.generated.kerml.elements.Type>
}
