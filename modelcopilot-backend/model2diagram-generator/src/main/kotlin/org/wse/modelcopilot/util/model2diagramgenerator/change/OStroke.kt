package org.wse.modelcopilot.util.model2diagramgenerator.change

class OStroke(dashVisible : Double, dashSpace : Double, thickness : Double) : Change {
    private var dashVisible : Double
    private var dashSpace : Double
    private var thickness : Double

    init {
        this.dashVisible = dashVisible
        this.dashSpace = dashSpace
        this.thickness = thickness
    }

    companion object {
        fun default() : OStroke {
            return OStroke(0.0,0.0,1.0)
        }

        fun defaultDotted() : OStroke {
            return OStroke(4.0, 3.0, 1.0)
        }
    }

    fun getDashVisible() : Double = dashVisible
    fun getDashSpace() : Double = dashSpace
    fun getThickness() : Double = thickness
}