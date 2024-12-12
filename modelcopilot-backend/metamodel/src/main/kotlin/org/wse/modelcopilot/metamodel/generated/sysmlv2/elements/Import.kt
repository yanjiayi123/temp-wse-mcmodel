package org.wse.modelcopilot.metamodel.generated.sysmlv2.elements

/**
 *  This class namely Import is automatically generated at 2024-12-12T10:08:45.818265
 *  More info can be conducted with https://www.omg.org/spec/SysML/20240201/Import
 */


interface Import : Relationship {
    var importOwningNamespace : org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.Namespace
    var importedElement : org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.Element
    var isImportAll : Boolean?
    var isRecursive : Boolean?
    var visibility : org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.VisibilityKind?
}
