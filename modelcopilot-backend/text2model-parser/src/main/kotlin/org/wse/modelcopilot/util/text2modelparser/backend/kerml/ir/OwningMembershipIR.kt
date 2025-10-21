package org.wse.modelcopilot.util.text2modelparser.backend.kerml.ir

/**
 * Membership that owns its memberElement
 */
sealed interface OwningMembershipIR : MembershipIR{
    /**
     * For an OwningMembership, the memberIdentification are given by the Element identification.
     */
    override fun setMember(member: ElementIR) {
        target = member
        memberIdentification = member.identification
    }
}