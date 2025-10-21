package org.wse.modelcopilot.util.text2modelparser.backend.kerml.ir

sealed interface AnnotationIR : RelationshipIR{
    var annotatedElement: ElementIR

    /**
     * 解析对annotatedElement的引用
     */
    override fun resolveReference(referenceStack: ReferenceStack): Boolean {
        if (annotatedElement is ReferenceIR && (annotatedElement as ReferenceIR).isUnResolved()) {
            val reference = annotatedElement as ReferenceIR
            val result = owningNamespace!!.nameResolution(reference.qualifiedName, referenceStack.push(reference))
            if (result == null) {
                parseContext.logger.warn (
                    "Can't resolve reference \"${reference.qualifiedName}\" in namespace \"${owningNamespace!!.identification}\"",
                    this::class, reference.location
                )
                return false
            }
            referenceStack.success(reference)
            annotatedElement = result.target!!
        }
        return true
    }

    override fun isNeedResolveReference(): Boolean {
        return annotatedElement is ReferenceIR && (annotatedElement as ReferenceIR).isUnResolved()
    }
}