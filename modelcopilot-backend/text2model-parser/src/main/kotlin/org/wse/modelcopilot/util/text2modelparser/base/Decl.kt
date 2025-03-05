package org.wse.modelcopilot.util.text2modelparser.base

import org.wse.modelcopilot.metamodel.generated.kerml.elements.Element

/// 封装一个元素的所在作用域和报错信息
class Decl(val element: Element, val owningScope: Scope, val file: CodeFile, val lineNumber: Int, val ownedScope: Scope = Scope()) {
    init {
        ownedScope.owningDecl = this
    }
}