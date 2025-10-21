package org.wse.modelcopilot.util.text2modelparser.backend.kerml.ir

import org.wse.modelcopilot.util.text2modelparser.base.Identification
import org.wse.modelcopilot.util.text2modelparser.base.ParseContext
import org.wse.modelcopilot.util.text2modelparser.base.Ref2TextualModel

/**
 * Element is the base class of all model elements.
 * It is uniquely identified relative to all other Elements.
 * @property elementID Unique identifier, automatically generated using UUID
 * @property identification User defined identifiers, including name and shortname
 * @property owningNamespace The namespace to which this element belongs
 * @property isLibrary Whether the element is a library element
 * @property location Location in the source code
 */
sealed interface ElementIR {
    val parseContext: ParseContext
    val elementID: String
    val identification: Identification
    var owningNamespace: NamespaceIR
    val isLibrary: Boolean
    val location: Ref2TextualModel

    /**
     * 设置所属命名空间，在将membership添加到namespace时调用
     * 非namespace元素可能需要重写以设置其持有元素的owningNamespace
     */
    fun setNamespace(namespace: NamespaceIR) {
        this.owningNamespace = namespace
    }
}