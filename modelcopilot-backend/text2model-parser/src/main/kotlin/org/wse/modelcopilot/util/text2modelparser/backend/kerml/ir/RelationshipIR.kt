package org.wse.modelcopilot.util.text2modelparser.backend.kerml.ir

/**
 * Represents an Element that relates other Element
 * @property source The initiator in the associated element of the relationship
 * @property target The target party in the associated element of the relationship
 * @property isImplied Whether this relationship is added implicitly, such as a default inheritance relationship
 * @property isReference Indicates that the relationship is a relationship with a reference element.
 *                       This property should also be true after the reference resolution is completed.
 * @property elements The relationship owned Elements, such as annotation
 */
sealed interface RelationshipIR : ElementIR{
    var source: ElementIR?
    var target: ElementIR?
    val isImplied: Boolean
    var isReference: Boolean
    val elements: MutableList<ElementIR>

    /**
     * relationship连接的target元素是一个引用
     * 调用方法查找引用对应的IR，将target改为实际的IR
     * @param referenceStack 用于惰性查找的栈，缓存已尝试查找的元素。查找成功时，将栈中成功元素上方的元素重新标记为可查找。
     * @return 是否成功
     * @note 该方法的所有重写中，都应该在查找开始时调用ReferenceStack的push，在查找成功后调用ReferenceStack的success
     */
    fun resolveReference(referenceStack: ReferenceStack = ReferenceStack()) : Boolean{
        if (!isReference) {
            parseContext.logger.warn ( "对非reference的relationship调用resolveReference", this::class, location )
            return false
        }

        if (target !is ReferenceIR) {
            parseContext.logger.warn ( "调用resolveReference的relationship的target不是reference", this::class, location )
            return false
        }

        val reference = target as ReferenceIR
        if (reference.state != ReferenceIR.ResolveState.UN) {
            parseContext.logger.warn ( "对状态为处理中或已处理的元素调用resolverReference: ${reference.qualifiedName}", this::class, location )
            return false
        }

        val result = owningNamespace!!.nameResolution(reference.qualifiedName, referenceStack.push(reference)) // 查找结果
        if (result == null) {
            parseContext.logger.warn ( "Can't resolve reference \"${reference.qualifiedName}\" in namespace \"${owningNamespace!!.identification}\"", this::class, reference.location )
            return false
        } else {
            target = result.target
            referenceStack.success(reference)
            return true
        }

    }

    /**
     * Whether reference resolution is required.
     */
    fun isNeedResolveReference(): Boolean {
        return target is ReferenceIR && (target as ReferenceIR).isUnResolved()
    }
}