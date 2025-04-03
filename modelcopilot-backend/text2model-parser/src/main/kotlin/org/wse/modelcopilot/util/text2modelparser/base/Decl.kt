package org.wse.modelcopilot.util.text2modelparser.base

import org.wse.modelcopilot.metamodel.generated.kerml.elements.Element
import org.wse.modelcopilot.util.text2modelparser.base.finder.ReferenceAssignment

/**
 * 封装一个元素的所在作用域和报错信息
 * @param element 包装的Element
 * @param owningScope 所在的作用域
 * @param file 元素所在文件
 * @param lineNumber 元素声明所在行号
 * @param columnNumber 元素声明所在列号
 * @param ownedScope 所持有的作用域
 * @param generalDecl 所有父类
 * @param referenceAssignmentList 和该元素相关的需要完成名称解析的元素，即对该元素进行名称解析时可能的依赖
 */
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
        // decl和scope的双向关系，元素持有的作用域的拥有者设为自身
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