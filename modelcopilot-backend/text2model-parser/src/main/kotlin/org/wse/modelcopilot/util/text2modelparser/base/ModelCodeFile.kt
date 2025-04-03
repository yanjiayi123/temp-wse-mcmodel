package org.wse.modelcopilot.util.text2modelparser.base

import org.wse.modelcopilot.metamodel.generated.kerml.elements.Element
import org.wse.modelcopilot.util.text2modelparser.base.finder.ReferenceAssignment

/**
 * 表示一个原代码文件
 */
interface ModelCodeFile : Comparable<ModelCodeFile> {
    val content: String // 文件内容
    val name: String // 文件名
    val type: CodeFileType // 文件的语言类型（KerML和SysML）
    var isParsed: Boolean // 是否解析完成
    var isProcessImport: Boolean // 是否完成import的处理
    val importList: MutableList<Decl> // 文件中的所有import
    val referenceList: MutableList<ReferenceAssignment> // 文件中所有延迟处理的名称解析
    var rootDecl: Decl? // 文件的rootNamespace对应的decl
    val globalSymbolTable : MutableMap<Element, Decl> // 文件中的所有Element

    override fun compareTo(other: ModelCodeFile): Int {
        val nameCompare = this.name.compareTo(other.name)
        if (nameCompare != 0) {
            return nameCompare // 文件名不同，以文件名作为比较结果
        }
        // 文件名相同，以文件内容作为比较结果
        return this.content.compareTo(other.content)
    }

}