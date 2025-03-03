package org.wse.modelcopilot.util.model2diagramgenerator.diagram.notation

import org.wse.modelcopilot.util.diagrambase.diagram.atom.atomicShape.Polygon
import org.wse.modelcopilot.util.diagrambase.diagram.atom.geometry.Dimension
import org.wse.modelcopilot.util.diagrambase.diagram.atom.geometry.MCPoint
import org.wse.modelcopilot.util.diagrambase.diagram.atom.text.AtomicText
import org.wse.modelcopilot.util.diagrambase.diagram.notation.CompositeGraphicalElement
import org.wse.modelcopilot.util.diagrambase.diagram.notation.InnerDiagram

class PackageNotation(packageNameString : String) : CompositeGraphicalElement() {
    val packageName : AtomicText
    var headerBorder = Polygon()
    var bodyBorder = Polygon()

    val widthMargin = 10.0
    val heightMargin = 5.0
    val borderMargin = 5.0

    private var innerDiagram : InnerDiagram? = null

    init {
        this.packageName = AtomicText(packageNameString)
    }

    fun setInnerDiagram(innerDiagram: InnerDiagram) {
        this.innerDiagram = innerDiagram
        elements.add(innerDiagram)
    }

    override fun build() {
        elements.clear()

        val nameDimension = packageName.calculateDimension()
        val bodyDimension = when(innerDiagram) {
            null -> Dimension.ZERO
            else -> innerDiagram!!.dimension
        }

        val headerWidth = nameDimension.width + widthMargin
        val headerHeight = nameDimension.height + heightMargin

        headerBorder.addPoint(0.0, 0.0)
        headerBorder.addPoint(headerWidth, 0.0)
        headerBorder.addPoint(headerWidth, headerHeight)
        headerBorder.addPoint(0.0, headerHeight)
        headerBorder.addPoint(0.0, 0.0)

        packageName.startingPoint.x = widthMargin / 2
        packageName.startingPoint.y = heightMargin + nameDimension.height / 2


        val bodyHeight = bodyDimension.height + heightMargin
        val bodyWidth = if(headerWidth > bodyDimension.width + widthMargin) {
            headerWidth + borderMargin
        } else {
            bodyDimension.width + widthMargin
        }

        bodyBorder.addPoint(0.0, 0.0)
        bodyBorder.addPoint(bodyWidth, 0.0)
        bodyBorder.addPoint(bodyWidth, bodyHeight)
        bodyBorder.addPoint(0.0, bodyHeight)
        bodyBorder.addPoint(0.0, 0.0)

        bodyBorder.startingPoint = MCPoint(0.0, headerHeight)

        elements.add(headerBorder)
        elements.add(packageName)
        elements.add(bodyBorder)

        if(innerDiagram != null) {
            innerDiagram!!.startingPoint.x += bodyBorder.startingPoint.x + widthMargin / 2
            innerDiagram!!.startingPoint.y += bodyBorder.startingPoint.y + heightMargin / 2
            elements.add(innerDiagram!!)
        }
    }

}