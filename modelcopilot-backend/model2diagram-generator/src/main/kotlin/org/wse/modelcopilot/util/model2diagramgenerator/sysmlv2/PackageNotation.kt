package org.wse.modelcopilot.util.model2diagramgenerator.diagram.notation

import org.wse.modelcopilot.util.model2diagramgenerator.diagram.atom.atomicShape.Polygon
import org.wse.modelcopilot.util.model2diagramgenerator.diagram.atom.text.AtomicText
import org.wse.modelcopilot.util.model2diagramgenerator.diagram.notation.CompositeGraphicalElement
import kotlin.math.max

class PackageNotation(packageName : String) : CompositeGraphicalElement() {
    val packageName : AtomicText
    private var header = Polygon()
    private val headerMarginWidth = 4.0
    private val headerMarginHeight = 1.0
    private var body = Polygon()
    private var bodyWidth = 10.0
    private var bodyHeight = 10.0

    init {
        this.packageName = AtomicText(packageName)
        buildNotation()
    }

    fun setBodyWidth(width : Double) {
        this.bodyWidth = width
    }

    fun setBodyHeight(height : Double) {
        this.bodyHeight = height
    }

    private fun buildNotation() {
        elements.clear()
        val nameDimension = packageName.calculateDimension()
        val headerWidth = nameDimension.width + headerMarginWidth * 2
        val headerHeight = nameDimension.height + headerMarginWidth * 2
        header.addPoint(0.0,0.0)
        header.addPoint(headerWidth, 0.0)
        header.addPoint(headerWidth, headerHeight)
        header.addPoint(0.0, headerHeight)
        header.addPoint(0.0, 0.0)
        elements.add(header)

        bodyWidth = max(bodyWidth, headerHeight + 2.0)
        body.addPoint(0.0, 0.0)
        body.addPoint(bodyWidth, 0.0)
        body.addPoint(bodyWidth, bodyHeight)
        body.addPoint(0.0, bodyHeight)
        body.addPoint(0.0, 0.0)

        elements.add(packageName)
        elements.add(header)
        elements.add(body)
        elements.add(body)
    }
}