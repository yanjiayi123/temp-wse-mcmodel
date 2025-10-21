package org.wse.modelcopilot.util.text2modelparser.backend.kerml.ir

import org.wse.modelcopilot.util.text2modelparser.base.Identification
import org.wse.modelcopilot.util.text2modelparser.mcmodel.Visibility

/**
 * Relationship which source is namespace and target is the namespace's owned member element
 * @property visibility visibility of member in owning namespace
 * @property isAlias whether denote alias of the member.If true, memberIdentification is alias identification.
 * @property memberIdentification member's identification in the owning namespace.The identification of members in a namespace should not conflict
 * @property isImported whether this membership is imported
 */
sealed interface MembershipIR : RelationshipIR{
    var visibility: Visibility
    val isAlias: Boolean
    var memberIdentification: Identification?
    val isImported: Boolean

    fun setMember(member: ElementIR) {
        target = member
    }

    override fun setNamespace(namespace: NamespaceIR) {
        owningNamespace = namespace
        target!!.setNamespace(namespace)
    }

    fun getMember(): ElementIR {
        return target!!
    }
}