package org.wse.modelcopilot.util.text2modelparser.backend.kerml.ir

sealed interface MembershipImportIR : ImportIR {
    override fun isNeedResolveReference(): Boolean {
        return target is ReferenceIR && (target as ReferenceIR).isUnResolved()
    }

    override fun resolveReference(referenceStack: ReferenceStack): Boolean {
        val reference = target as ReferenceIR
        reference.state = ReferenceIR.ResolveState.ING
        val importedMembership = owningNamespace!!.nameResolution(reference.qualifiedName, referenceStack.push(reference)) // 查找到的被import的membership
        if (importedMembership == null) { // 没找到
            parseContext.logger.warn ( "Can't resolve reference \"${reference.qualifiedName}\" in namespace \"${owningNamespace!!.identification}\"", this::class, location )
            return false
        } else {
            // 成功找到
            referenceStack.success(reference)
            // 将其导入namespace
            val importedMemberships = mutableListOf(importedMembership)
            if (isRecursive) {
                if (importedMembership.target is NamespaceIR) {
                    importedMemberships.addAll(getImportedMemberships(importedMembership.target as NamespaceIR, referenceStack))
                } else {
                    parseContext.logger.warn ( "Recursive import must used by namespace", this::class, location )
                }
            }
            TODO()
/*            importedMemberships.forEach {
                val membership : MembershipIR = MembershipIRImpl(
                    cst = ParserRuleContext(),
                    astContext = it.astContext,
                    target = it.target,
                    memberIdentification = it.memberIdentification,
                    elements = it.elements,
                    location = it.location,
                    visibility = this.visibility,
                    isImported = true
                )
                this.owningNamespace!!.importMembership(membership)
            }*/
            return true
        }
    }
}