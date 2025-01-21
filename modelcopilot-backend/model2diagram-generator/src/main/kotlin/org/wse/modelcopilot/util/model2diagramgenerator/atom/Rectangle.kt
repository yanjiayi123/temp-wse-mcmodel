package org.wse.modelcopilot.util.model2diagramgenerator.atom

import org.wse.modelcopilot.util.model2diagramgenerator.geometry.Point


class Rectangle(private var width: Double,
                private var height: Double,
                private var rounded: Double,
                private var style: Style? = null,
                private var dimension: Dimension? = null,
                override var layer: Int,
                override var startingPoint: Point? = null,
                override var visible: Boolean) : Shape() {

    override fun getStyle(): Style? {
        return style
    }

    override fun setStyle(style: Style) {
        this.style = style
    }

    override fun setDimension(dimension: Dimension) {
        this.dimension = dimension
    }

    override fun getDimension(): Dimension? {
        return dimension
    }

    override fun getStartingPoint(): Point? {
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

    fun getWidth() : Double {
        return width
    }

    fun getHeight() : Double {
        return height
    }

    fun getRounded() : Double {
        return rounded
    }
}