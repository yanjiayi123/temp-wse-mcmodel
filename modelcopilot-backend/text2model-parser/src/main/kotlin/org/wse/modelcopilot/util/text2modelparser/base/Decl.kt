package org.wse.modelcopilot.util.text2modelparser.base

import org.wse.modelcopilot.metamodel.generated.kerml.elements.Element
import org.wse.modelcopilot.util.text2modelparser.base.finder.ReferenceAssignment

/// 封装一个元素的所在作用域和报错信息
class Decl(
    val element: Element,
    var owningScope: Scope,
    val file: ModelCodeFile,
    val lineNumber: Int,
    val columnNumber: Int,
    val ownedScope: Scope = Scope(),
    val generalDecl: MutableList<Decl> = mutableListOf(),
    val referenceAssignmentList: MutableList<ReferenceAssignment> = mutableListOf()
) {
    init {
        ownedScope.owningDecl = this
    }

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is Decl) return false
        return element == other.element
    }

    override fun hashCode(): Int {
        return element.hashCode()
    }
}