package org.wse.modelcopilot.util.model2diagramgenerator.change

class BackColor(color : OColor) : Change {
    var oColor : OColor

    init {
        this.oColor = color
    }

    companion object {
        fun WHITE() : BackColor {
            return BackColor(OColor.WHITE())
        }
    }

    fun getBackColor() : OColor {
        return oColor
    }
}