package org.wse.modelcopilot.util.text2modelparser.frontend

import org.wse.modelcopilot.util.text2modelparser.base.ParseContext

class TextualModel(val parseContext: ParseContext) {
    class TextualModelFie(
        val text: String,
        val name: String,
        val language: FrontendLanguage,
    )

    val files = mutableListOf<TextualModelFie>()
    val primaryFile get() = files.first()

    fun addFile(text: String, name: String) {
        files.add(TextualModelFie(text, name, FrontendLanguage.fromString(name.substringAfterLast("."))))
    }
}