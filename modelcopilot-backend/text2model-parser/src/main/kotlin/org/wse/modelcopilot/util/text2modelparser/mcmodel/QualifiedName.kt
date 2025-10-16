package org.wse.modelcopilot.util.text2modelparser.mcmodel

class QualifiedName (
    str: String
) {
    private val segments : List<String> = str.split("::")
    private val GLOBAL_QUALIFIER = "$"

    /**
     * only one segment means is not qualified
     */
    fun isUnqualified(): Boolean {
        return segments.size == 1
    }

    /**
     * first of segment names
     */
    fun getTarget(): String {
        return segments[0]
    }

    /**
     * qualified name after remove the first segment name
     */
    fun getNextTarget(): QualifiedName {
        return QualifiedName(segments.drop(1).joinToString("::"))
    }

    /**
     * Is it in root namespace
     */
    fun isGlobal(): Boolean {
        return segments[0] == GLOBAL_QUALIFIER
    }

    override fun toString(): String {
        return segments.joinToString("::")
    }
}