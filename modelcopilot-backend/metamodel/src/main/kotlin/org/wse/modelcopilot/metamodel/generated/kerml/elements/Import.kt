package org.wse.modelcopilot.metamodel.generated.kerml.elements

/**
 *  This class namely Import is automatically generated at 2025-02-18T19:08:49.422981
 *  More info can be conducted with https://www.omg.org/spec/KerML/20230201/Import
 */


interface Import : Relationship {
    var importOwningNamespace : org.wse.modelcopilot.metamodel.generated.kerml.elements.Namespace
    var importedElement : org.wse.modelcopilot.metamodel.generated.kerml.elements.Element
    var isImportAll : Boolean?
    var isRecursive : Boolean?
    var visibility : org.wse.modelcopilot.metamodel.generated.kerml.elements.VisibilityKind?
}
