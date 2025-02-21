package org.wse.modelcopilot.util.text2modelparser.sysmlv2

import org.wse.modelcopilot.metamodel.generated.kerml.elements.Element

/// 封装一个元素的所在作用域和报错信息
class Decl(val element: Element, val scope: Scope, val fileName: String, val lineNumber: Int? = null) {
}