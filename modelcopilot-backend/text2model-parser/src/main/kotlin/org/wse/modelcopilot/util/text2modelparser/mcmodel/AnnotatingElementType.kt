package org.wse.modelcopilot.util.text2modelparser.mcmodel

enum class AnnotatingElementType {
    COMMENT{
        override fun toString() = "Comment"
    },
    DOCUMENTATION{
        override fun toString() = "Documentation"
    },
    TEXTUAL_REPRESENTATION{
        override fun toString() = "TextualRepresentation"
    },
}