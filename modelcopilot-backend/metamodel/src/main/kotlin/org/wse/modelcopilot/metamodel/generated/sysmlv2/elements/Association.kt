package org.wse.modelcopilot.metamodel.generated.sysmlv2.elements

/**
 *  This class namely Association is automatically generated at 2024-12-12T01:07:59.836632
 *  More info can be conducted with https://www.omg.org/spec/SysML/20240201/Association
 */


interface Association : Classifier, Relationship {
    var associationEnd : MutableList<org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.Feature>
    var relatedType : MutableList<org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.Type>
    var sourceType : org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.Type?
    var targetType : MutableList<org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.Type>
}
