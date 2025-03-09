package org.wse.modelcopilot.util.text2modelparser.kerml

import org.wse.modelcopilot.metamodel.generated.kerml.elements.Element
import org.wse.modelcopilot.util.text2modelparser.base.*
import org.wse.modelcopilot.util.text2modelparser.base.finder.ReferenceAssignment

/// 保存一个KerML文件
data class KerMLFile(
    override val content: String,
    override val name: String,
    override val type: CodeFileType = CodeFileType.KERML,
    override var isParsed: Boolean = false,
    override var isProcessImport: Boolean = false,
    override val importList: MutableList<Decl> = mutableListOf(),
    override val referenceList: MutableList<ReferenceAssignment> = mutableListOf(),
    override var rootDecl: Decl? = null,
    override val globalSymbolTable: MutableMap<Element, Decl> = mutableMapOf()
) : ModelCodeFile