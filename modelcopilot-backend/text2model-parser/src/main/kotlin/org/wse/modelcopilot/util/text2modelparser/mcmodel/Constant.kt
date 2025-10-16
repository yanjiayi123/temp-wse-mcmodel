package org.wse.modelcopilot.util.text2modelparser.mcmodel

const val LIST_DUMP_OP = "|- "
const val LAST_DUMP_OP = "`- "

enum class Visibility {
    PUBLIC {
        override fun toString(): String {
            return "public"
        }
    },
    PROTECTED {
        override fun toString(): String {
            return "protected"
        }
    },
    PRIVATE {
        override fun toString(): String {
            return "private"
        }
    };

    companion object {
        fun fromString(str: String?): Visibility {
            return when (str) {
                "public" -> PUBLIC
                "protected" -> PROTECTED
                "private" -> PRIVATE
                else -> PUBLIC
            }
        }
    }
}