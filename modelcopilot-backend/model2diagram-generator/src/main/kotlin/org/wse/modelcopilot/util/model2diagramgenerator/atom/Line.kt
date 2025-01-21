package org.wse.modelcopilot.util.model2diagramgenerator.atom

import org.wse.modelcopilot.util.model2diagramgenerator.geometry.Point

class Line(x : Double,
           y : Double,
           override var layer: Int,
           override var startingPoint: Point? = null,
           override var visible: Boolean) : AtomicGraphicalElement() {
    private val endingPoint = Pair(x,y)

    override fun getStartingPoint(): Point?{
        return startingPoint
    }

    override fun getLayer(): Int {
        return layer
    }

    override fun getVisible(): Boolean {
        return visible
    }

    override fun setStartingPoint(point: Point) {
        this.startingPoint = point
    }

    override fun setVisible(visible: Boolean) {
        this.visible = visible
    }

    override fun setLayer(layer: Int) {
        this.layer = layer
    }

    fun rotate(theta: Double) {
        if(theta == 0.0) return
    }

    fun getEndingPoint(): Pair<Double, Double> {
        return endingPoint
    }
}