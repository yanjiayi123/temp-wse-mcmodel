package org.wse.modelcopilot.util.text2modelparser.backend.kerml.ir

import org.wse.modelcopilot.util.text2modelparser.base.Identification
import org.wse.modelcopilot.util.text2modelparser.base.ParseContext
import org.wse.modelcopilot.util.text2modelparser.base.QualifiedName
import org.wse.modelcopilot.util.text2modelparser.base.Ref2TextualModel

class ReferenceIR(
    override val parseContext: ParseContext,
    override val elementID: String,
    override val identification: Identification,
    override var owningNamespace: NamespaceIR,
    override val isLibrary: Boolean,
    override val location: Ref2TextualModel,
    val qualifiedName: QualifiedName
) : ElementIR {
    enum class ResolveState{
        UN, ING, FINISH
    }
    var state: ResolveState = ResolveState.UN

    fun isUnResolved(): Boolean = state == ResolveState.UN
}

/**
 * A stack for managing references being processed
 */
class ReferenceStack {
    private val stack : ArrayDeque<ReferenceIR> = ArrayDeque()

    fun push(reference: ReferenceIR) : ReferenceStack {
        reference.state = ReferenceIR.ResolveState.ING
        stack.addLast(reference)
        return this
    }

    fun top(): ReferenceIR {
        return stack.last()
    }

    fun pop(): ReferenceIR {
        return stack.removeLast()
    }

    fun success(top: ReferenceIR) {
        while (stack.last() != top) {
            stack.removeLast().state = ReferenceIR.ResolveState.UN
        }
        stack.removeLast().state = ReferenceIR.ResolveState.FINISH
    }
}