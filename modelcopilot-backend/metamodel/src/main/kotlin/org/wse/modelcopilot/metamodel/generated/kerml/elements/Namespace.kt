package org.wse.modelcopilot.metamodel.generated.kerml.elements

/**
 *  This class namely Namespace is automatically generated at 2025-02-18T19:08:49.421645
 *  More info can be conducted with https://www.omg.org/spec/KerML/20230201/Namespace
 */


interface Namespace : Element {
    var importedMembership : MutableList<org.wse.modelcopilot.metamodel.generated.kerml.elements.Membership>
    var member : MutableList<org.wse.modelcopilot.metamodel.generated.kerml.elements.Element>
    var membership : MutableList<org.wse.modelcopilot.metamodel.generated.kerml.elements.Membership>
    var ownedImport : MutableList<org.wse.modelcopilot.metamodel.generated.kerml.elements.Import>
    var ownedMember : MutableList<org.wse.modelcopilot.metamodel.generated.kerml.elements.Element>
    var ownedMembership : MutableList<org.wse.modelcopilot.metamodel.generated.kerml.elements.Membership>
}
