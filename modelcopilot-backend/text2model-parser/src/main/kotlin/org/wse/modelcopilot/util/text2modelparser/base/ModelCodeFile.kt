package org.wse.modelcopilot.util.text2modelparser.base

import org.wse.modelcopilot.metamodel.generated.kerml.elements.Element
import org.wse.modelcopilot.util.text2modelparser.base.finder.ReferenceAssignment

/**
 * 表示一个原代码文件
 */
interface ModelCodeFile : Comparable<ModelCodeFile> {
    val content: String
    val name: String
    val type: CodeFileType
    var isParsed: Boolean
    var isProcessImport: Boolean
    val importList: MutableList<Decl>
    val referenceList: MutableList<ReferenceAssignment>
    var rootDecl: Decl?
    val globalSymbolTable : MutableMap<Element, Decl>

    override fun compareTo(other: ModelCodeFile): Int {
        val nameCompare = this.name.compareTo(other.name)
        if (nameCompare != 0) {
            return nameCompare // 文件名不同，以文件名作为比较结果
        }
        // 文件名相同，以文件内容作为比较结果
        return this.content.compareTo(other.content)
    }

    /**
     * 处理引用
     */
    fun processReference() {
        ParseUtil.processReferenceAssignment(referenceList)
    }
}