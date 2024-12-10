package org.wse.modelcopilot.util.model2diagramgenerator.change

import java.awt.Color

class OColor(color : Color) : Change {
    private var color : Color

    init {
        this.color = color
    }

    companion object {
        fun WHITE() : OColor {
            return OColor(Color.WHITE)
        }
    }

    fun getColor() : Color {
        return color
    }

    fun back() : BackColor {
        return BackColor(this)
    }
}