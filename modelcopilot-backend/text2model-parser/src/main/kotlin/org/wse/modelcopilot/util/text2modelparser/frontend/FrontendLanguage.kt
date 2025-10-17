package org.wse.modelcopilot.util.text2modelparser.frontend

/**
 * frontend supported language
 */
enum class FrontendLanguage {
    KERML,
    SYSML;

    companion object {
        fun fromString(str: String): FrontendLanguage {
            return when (str) {
                "kerml" -> return KERML
                "sysml" -> return SYSML
                else -> TODO()
            }
        }
    }
}