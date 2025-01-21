package org.wse.modelcopilot.util.model2diagramgenerator.atom

import java.awt.Color

class MCColor(private var color: Color){
    private val transparent = Color.WHITE

    companion object {
        fun white() : MCColor {
            return MCColor(Color.WHITE)
        }
        fun black() : MCColor {
            return MCColor(Color.BLACK)
        }
    }

    fun getColor() : Color {
        return color
    }

    fun back() : MCColor {
        return this
    }

    fun none() : MCColor {
        return MCColor(transparent)
    }
}