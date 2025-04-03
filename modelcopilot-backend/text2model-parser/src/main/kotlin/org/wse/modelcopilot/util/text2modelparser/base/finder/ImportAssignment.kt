package org.wse.modelcopilot.util.text2modelparser.base.finder

import org.wse.modelcopilot.metamodel.generated.kerml.elements.*
import org.wse.modelcopilot.util.text2modelparser.base.Decl
import java.util.*

/// Import的名称解析处理
class ImportAssignment (
    decl: Decl,
    val importedName: String
) : ReferenceAssignment(decl, importedName, "", Element::class) {
    override fun setProperty(resolvingStack: Stack<ReferenceAssignment>): Boolean {
        // 查找被导入元素
        val importedDecl: Decl = decl.owningScope.fullResolution(name = importedName, resolvingStack = resolvingStack)
            ?: return false

        // 为import element赋值并在scope中导入
        if (decl.element is MembershipImport) {
            decl.element.importedMembership = importedDecl.element.owningRelationship as Membership
            decl.owningScope.importMembership(importedDecl, decl.element.visibility, decl.element.isRecursive)
        } else if (decl.element is NamespaceImport) {
            decl.element.importedNamespace = importedDecl.element as Namespace
            decl.owningScope.importNamespace(importedDecl, decl.element.visibility, decl.element.isRecursive)
        }
        return true
    }

    override fun findOwningElementDecl() {
        owningElementDecl = decl.owningScope.owningDecl
    }

    override fun errorMessage(): String {
        return "[File ${decl.file.name} , Line ${decl.lineNumber}] Import not found: '$importedName'.\n"
    }
}