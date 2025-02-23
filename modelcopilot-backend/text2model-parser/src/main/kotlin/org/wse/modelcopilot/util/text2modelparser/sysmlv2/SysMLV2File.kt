package org.wse.modelcopilot.util.text2modelparser.sysmlv2

import org.wse.modelcopilot.util.text2modelparser.base.CodeFile
import org.wse.modelcopilot.util.text2modelparser.base.Decl
import org.wse.modelcopilot.util.text2modelparser.base.ReferenceAssignment
import org.wse.modelcopilot.util.text2modelparser.base.Scope

data class SysMLV2File(
    override val content: String,
    override val name: String,
    override var isParsed: Boolean = false,
    override var isProcessImport: Boolean = false,
    override val importList: MutableList<Decl> = mutableListOf(),
    override val referenceList: MutableList<ReferenceAssignment<*>> = mutableListOf(),
    override var rootScope: Scope = Scope()
) : CodeFile