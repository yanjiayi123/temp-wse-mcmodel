package org.wse.modelcopilot.metamodel.generated.sysmlv2.elements

/**
 *  This class namely Namespace is automatically generated at 2024-12-12T10:08:45.817853
 *  More info can be conducted with https://www.omg.org/spec/SysML/20240201/Namespace
 */


interface Namespace : Element {
    var importedMembership : MutableList<org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.Membership>
    var member : MutableList<org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.Element>
    var membership : MutableList<org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.Membership>
    var ownedImport : MutableList<org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.Import>
    var ownedMember : MutableList<org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.Element>
    var ownedMembership : MutableList<org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.Membership>
}
