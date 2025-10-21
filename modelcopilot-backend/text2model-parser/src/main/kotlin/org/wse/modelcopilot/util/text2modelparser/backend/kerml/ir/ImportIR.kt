package org.wse.modelcopilot.util.text2modelparser.backend.kerml.ir

import org.wse.modelcopilot.util.text2modelparser.mcmodel.Visibility

/**
 * Import is a Relationship,source is importOwningNamespace,target is importedElement.
 * @property visibility visibility of the imported element in importing namespace
 * @property isImportAll whether the import is import all
 * @property isRecursive whether the import is recursive
 * @property importedName original string of imported element in textual notation
 */
sealed interface ImportIR : RelationshipIR{
    var visibility: Visibility
    var isImportAll: Boolean
    var isRecursive: Boolean
    val importedName: String

    /**
     * 获取一个namespace中所有需要import的membership
     */
    fun getImportedMemberships(importedNamespace: NamespaceIR, referenceStack: ReferenceStack): List<MembershipIR>{
        // 先判断imported namespace有没有还没处理的public import
        importedNamespace.imports.forEach { import ->
            if (import.visibility == Visibility.PUBLIC && import.isNeedResolveReference()) {
                import.resolveReference(referenceStack)
            }
        }
        // 获取imported namespace中所有可见的membership
        val importedMemberships = importedNamespace.visibleMemberships(this.isRecursive)
        if (!isRecursive) {
            return importedMemberships
        } else {
            val result = mutableListOf<MembershipIR>()
            result.addAll(importedMemberships)
            importedMemberships.forEach { membership ->
                if (membership.target is NamespaceIR) {
                    result.addAll(getImportedMemberships(membership.target as NamespaceIR, referenceStack))
                }
            }
            return result
        }
    }
}