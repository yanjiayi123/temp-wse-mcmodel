package org.wse.modelcopilot.util.model2diagramgenerator.atom

import org.wse.modelcopilot.util.model2diagramgenerator.geometry.Point

class Ellipse(
    private var width: Double,
    private var height: Double,
    private var start: Double,
    private var extend: Double,
    private var fill: Boolean,
    private var style: Style? = null,
    private var dimension: Dimension? = null,
    override var layer: Int,
    override var startingPoint: Point? = null,
    override var visible: Boolean
) : Shape() {
    constructor(width: Double, height: Double, start: Double, extend: Double) :
            this(width, height, start, extend, true, layer = 0, startingPoint = null, visible = false)

    constructor(width: Double, height: Double) :
            this(width, height, 0.0, 0.0, true, layer = 0, startingPoint = null, visible = false)

    constructor(width: Double, height: Double, fill: Boolean) :
            this(width, height, 0.0, 0.0, fill, layer = 0, startingPoint = null, visible = false)

    fun rotate(angle: Double) : Point {
        // todo 圆的转动目前有问题，之后需要修改
        val point = Point(-0.5, height/2 - 0.5)
        return point.rotate(angle)
    }

    fun getWidth() : Double {
        return width
    }
    fun getHeight() : Double {
        return height
    }
    fun getStart() : Double {
        return start
    }
    fun getExtend() : Double {
        return extend
    }
    fun getFill() : Boolean {
        return fill
    }
    override fun getStyle() : Style? {
        return style
    }
    override fun getDimension() : Dimension? {
        return dimension
    }
    override fun getStartingPoint() : Point? {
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

    override fun setDimension(dimension: Dimension) {
        this.dimension = dimension
    }
    override fun setStyle(style: Style) {
        this.style = style
    }
}