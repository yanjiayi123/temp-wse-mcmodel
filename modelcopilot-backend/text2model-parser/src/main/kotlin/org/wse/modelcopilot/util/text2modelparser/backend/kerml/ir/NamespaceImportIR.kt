package org.wse.modelcopilot.util.text2modelparser.backend.kerml.ir

sealed interface NamespaceImportIR : ImportIR{
    override fun isNeedResolveReference(): Boolean {
        return target is ReferenceIR && (target as ReferenceIR).isUnResolved()
    }

    override fun resolveReference(referenceStack: ReferenceStack): Boolean {
        val reference = target as ReferenceIR
        reference.state = ReferenceIR.ResolveState.ING
        val importedNamespace =
            owningNamespace!!.nameResolution(reference.qualifiedName, referenceStack.push(reference))?.target // 查找到的被import的namespace
        if (importedNamespace == null || importedNamespace !is NamespaceIR) { // 没找到
            parseContext.logger.warn ( "Can't resolve reference NamespaceImport \"${reference.qualifiedName}\" in namespace \"${owningNamespace!!.identification}\"", this::class, location )
            return false
        } else {
            // 成功找到importedNamespace
            referenceStack.success(reference)
            // 获取namespace中所有需要import的membership
            val importedMemberships = getImportedMemberships(importedNamespace, referenceStack)
            importedMemberships.forEach { importedMembership -> // 逐个导入
                TODO()
                /*val membership : MembershipIR = MembershipIRImpl(
                    cst = ParserRuleContext(),
                    astContext = importedMembership.astContext,
                    target = importedMembership.target,
                    memberIdentification = importedMembership.memberIdentification,
                    elements = importedMembership.elements,
                    location = importedMembership.location,
                    visibility = this.visibility,
                    isImported = true
                )
                this.owningNamespace!!.importMembership(membership)*/
            }
            return true
        }
    }
}