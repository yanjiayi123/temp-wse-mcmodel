package org.wse.modelcopilot.util.text2modelparser.mcmodel

import org.wse.modelcopilot.text2modelparser.KerMLParserParser

class Identification (
    val declaredName : String? = null,
    val declaredShortName : String? = null
) {
    constructor(cst: KerMLParserParser.IdentificationContext) : this(
        declaredName = cst.declaredName?.text,
        declaredShortName = cst.declaredShortName?.text
    )

    override fun toString(): String {
        if (declaredName != null && declaredShortName != null) {
            return "<$declaredShortName> $declaredName"
        } else if (declaredName != null) {
            return declaredName
        } else if (declaredShortName != null) {
            return declaredShortName
        }
        return ""
    }

    override fun equals(other: Any?): Boolean {
        return when (other) {
            is String -> declaredName == other || declaredShortName == other
            is Identification -> declaredName == other.declaredName && declaredShortName == other.declaredShortName
            else -> false
        }
    }

    override fun hashCode(): Int {
        return (declaredName?.hashCode() ?: 0) + (declaredShortName?.hashCode() ?: 0)
    }
}