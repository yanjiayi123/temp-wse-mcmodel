package org.wse.modelcopilot.util.text2modelparser.sysmlv2

import org.wse.modelcopilot.metamodel.generated.kerml.elements.Element
import org.wse.modelcopilot.util.text2modelparser.base.CodeFileType
import org.wse.modelcopilot.util.text2modelparser.base.Decl
import org.wse.modelcopilot.util.text2modelparser.base.ModelCodeFile
import org.wse.modelcopilot.util.text2modelparser.base.finder.ReferenceAssignment

/// 保存一个SysMLV2文件
data class SysMLV2File(
    override val content: String,
    override val name: String,
    override val type: CodeFileType = CodeFileType.SYSMLV2,
    override var isParsed: Boolean = false,
    override var isProcessImport: Boolean = false,
    override val importList: MutableList<Decl> = mutableListOf(),
    override val referenceList: MutableList<ReferenceAssignment> = mutableListOf(),
    override var rootDecl: Decl? = null, // 文件内的rootNamespace的Decl
    override val globalSymbolTable: MutableMap<Element, Decl> = mutableMapOf()
) : ModelCodeFile