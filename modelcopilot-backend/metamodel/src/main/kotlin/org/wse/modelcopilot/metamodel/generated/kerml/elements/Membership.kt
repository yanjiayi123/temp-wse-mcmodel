package org.wse.modelcopilot.metamodel.generated.kerml.elements

/**
 *  This class namely Membership is automatically generated at 2025-02-21T14:15:47.193028
 *  More info can be conducted with https://www.omg.org/spec/KerML/20240201/Membership
 */


interface Membership : org.wse.modelcopilot.metamodel.generated.kerml.elements.Relationship {
    var memberElement : org.wse.modelcopilot.metamodel.generated.kerml.elements.Element
    var memberElementId : String?
    var memberName : String?
    var memberShortName : String?
    var membershipOwningNamespace : org.wse.modelcopilot.metamodel.generated.kerml.elements.Namespace
    var visibility : org.wse.modelcopilot.metamodel.generated.kerml.elements.VisibilityKind?
}
