package org.wse.modelcopilot.util.model2diagramgenerator.atom

import org.wse.modelcopilot.util.model2diagramgenerator.geometry.Point
import java.awt.geom.AffineTransform

open class Polygon(private val points: ArrayList<Point> = arrayListOf(),
                   private var style: Style? = null,
                   private var dimension: Dimension? = null,
                   override var layer: Int,
                   override var startingPoint: Point ?= null,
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

    fun rotate(theta: Double) {
        if (theta == 0.0) return
        affine(AffineTransform.getRotateInstance(theta))
    }

    private fun affine(transform: AffineTransform) {
        for (i in points.indices) points[i] = points[i].transform(transform)
    }

    open fun translate(dx: Double, dy: Double): Polygon {
        val translatedPoints = ArrayList(points.map { Point(it.getX() + dx, it.getY() + dy) })
        return Polygon(translatedPoints, layer = layer, startingPoint = startingPoint, visible = visible)
    }

    open fun addPoint(x: Double, y: Double) {
        points.add(Point(x, y))
    }

    fun getPoints(): ArrayList<Point> {
        return points
    }
}