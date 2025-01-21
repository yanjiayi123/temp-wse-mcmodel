package org.wse.modelcopilot.util.model2diagramgenerator.atom

import org.wse.modelcopilot.util.model2diagramgenerator.geometry.Point

abstract class GraphicalElement() {
    abstract var startingPoint : Point?
    abstract var layer : Int
    abstract var visible : Boolean

    abstract fun getStartingPoint() : Point?
    abstract fun getLayer() : Int
    abstract fun getVisible() : Boolean
    abstract fun setStartingPoint(point: Point)
    abstract fun setVisible(visible: Boolean)
    abstract fun setLayer(layer : Int)
}