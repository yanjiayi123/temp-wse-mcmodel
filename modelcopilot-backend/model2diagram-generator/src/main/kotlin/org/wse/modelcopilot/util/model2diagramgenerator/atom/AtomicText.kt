package org.wse.modelcopilot.util.model2diagramgenerator.atom

import org.wse.modelcopilot.util.model2diagramgenerator.geometry.Point
import java.awt.Font

class AtomicText(private var text: String,
                 private var fontStyle: Font,
                 private val fontSize: Int,
                 private var style : Style ?= null,
                 private var dimension : Dimension ?= null,
                 override var layer: Int,
                 override var startingPoint: Point? = null,
                 override var visible: Boolean
    ) : Shape() {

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

    fun getText() : String{
        return this.text
    }

    fun getFontStyle() : Font{
        return this.fontStyle
    }

    fun getFontSize() : Int {
        return this.fontSize
    }
    override fun getDimension() : Dimension? {
        return this.dimension
    }
    override fun getStyle() : Style? {
        return this.style
    }

    override fun setStyle(style: Style) {
        this.style = style
    }

    override fun setDimension(dimension: Dimension) {
        this.dimension = dimension
    }
}