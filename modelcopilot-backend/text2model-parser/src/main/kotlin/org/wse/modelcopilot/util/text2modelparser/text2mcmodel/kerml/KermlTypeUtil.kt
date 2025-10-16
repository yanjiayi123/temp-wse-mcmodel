package org.wse.modelcopilot.util.text2modelparser.text2mcmodel.kerml

import org.wse.modelcopilot.util.text2modelparser.mcmodel.MCElement

object KermlTypeUtil {
    /**
     * 检查element是不是type类型
     */
    fun assertType(element: MCElement, type: String) {
        if (KERML_TYPE_MAP[type]?.contains(element.concreteElementName) == true) {
            return // 类型校验通过
        }
        // 校验不通过
        element.parseContext.logger.error("assertType error", this::class)
        throw Exception()//todo
    }
}

val KERML_TYPE_MAP : HashMap<String, HashSet<String>> = hashMapOf(
    "Membership" to hashSetOf("Membership", "OwningMembership"),
)