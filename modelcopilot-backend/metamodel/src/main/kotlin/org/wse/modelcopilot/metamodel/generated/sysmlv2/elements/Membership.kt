package org.wse.modelcopilot.metamodel.generated.sysmlv2.elements

/**
 *  This class namely Membership is automatically generated at 2024-12-12T01:07:59.867011
 *  More info can be conducted with https://www.omg.org/spec/SysML/20240201/Membership
 */


interface Membership : Relationship {
    var memberElement : org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.Element
    var memberElementId : String?
    var memberName : String?
    var memberShortName : String?
    var membershipOwningNamespace : org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.Namespace
    var visibility : org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.VisibilityKind?
}
