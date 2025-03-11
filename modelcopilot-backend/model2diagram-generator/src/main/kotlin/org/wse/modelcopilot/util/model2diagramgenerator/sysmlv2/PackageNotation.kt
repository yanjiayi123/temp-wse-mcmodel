package org.wse.modelcopilot.util.model2diagramgenerator.sysmlv2

import org.wse.modelcopilot.util.diagrambase.diagram.atom.atomicShape.Polygon
import org.wse.modelcopilot.util.diagrambase.diagram.atom.geometry.Dimension
import org.wse.modelcopilot.util.diagrambase.diagram.atom.geometry.MCPoint
import org.wse.modelcopilot.util.diagrambase.diagram.atom.text.AtomicText
import org.wse.modelcopilot.util.diagrambase.diagram.notation.CompositeGraphicalElement
import org.wse.modelcopilot.util.diagrambase.diagram.notation.InnerDiagram

/**
 * Represents the notation for a package in a diagram.
 *
 * This class extends [CompositeGraphicalElement] and provides methods to
 * set up and build the visual representation of a package, including its
 * name and an optional inner diagram.
 *
 * @param packageNameString The name of the package.
 */
class PackageNotation(packageNameString: String?=null) : CompositeGraphicalElement() {
    val packageName: AtomicText?
    private var headerBorder = Polygon()
    private var bodyBorder = Polygon()

    val widthMargin = 10.0
    val heightMargin = 5.0
    val borderMargin = 5.0

    private var innerDiagram: InnerDiagram? = null

    init {
        if (packageNameString != null) {
            this.packageName = AtomicText(packageNameString)
        } else {
            this.packageName = null
        }
    }

    /**
     * Sets the inner diagram for the package and adds it to the elements list.
     *
     * @param innerDiagram The inner diagram to be set.
     */
    fun setInnerDiagram(innerDiagram: InnerDiagram) {
        this.innerDiagram = innerDiagram
        elements.add(innerDiagram)
    }

    /**
     * Builds the visual elements of the package, including the header and body.
     *
     * Clears the existing elements and recalculates the dimensions and positions
     * of the header, body, and package name text based on the presence of an
     * inner diagram.
     */
    override fun build() {
        elements.clear()

        // Calculate the dimension of the package name text
        var nameDimension = Dimension.ZERO
        if (packageName != null) {
            nameDimension = packageName.calculateDimension()
        }

        // Determine the body dimension based on the presence of an inner diagram
        val bodyDimension = when(innerDiagram?.elements?.size) {
            0 -> Dimension(40.0, 40.0)
            else -> innerDiagram!!.dimension
        }


        if (packageName != null){
            // Calculate header dimensions
            val headerWidth = nameDimension.width + widthMargin
            val headerHeight = nameDimension.height + heightMargin

            // Define the header border polygon
            headerBorder.addPoint(0.0, 0.0)
            headerBorder.addPoint(headerWidth, 0.0)
            headerBorder.addPoint(headerWidth, headerHeight)
            headerBorder.addPoint(0.0, headerHeight)
            headerBorder.addPoint(0.0, 0.0)

            // Set the starting position of the package name text
            packageName.startingPoint.x = widthMargin / 2
            packageName.startingPoint.y = heightMargin + nameDimension.height / 2

            // Calculate body dimensions
            val bodyHeight = bodyDimension.height + heightMargin
            val bodyWidth = if (headerWidth > bodyDimension.width + widthMargin) {
                headerWidth + borderMargin
            } else {
                bodyDimension.width + widthMargin
            }

            // Define the body border polygon
            bodyBorder.addPoint(0.0, 0.0)
            bodyBorder.addPoint(bodyWidth, 0.0)
            bodyBorder.addPoint(bodyWidth, bodyHeight)
            bodyBorder.addPoint(0.0, bodyHeight)
            bodyBorder.addPoint(0.0, 0.0)

            // Set the starting position of the body border
            bodyBorder.startingPoint = MCPoint(0.0, headerHeight)

            // Add the header border, package name, and body border to the elements
            elements.add(headerBorder)
            elements.add(packageName)
            elements.add(bodyBorder)

            this.dimension.height = headerHeight + bodyHeight
            this.dimension.width = bodyWidth
        }
        // If there is an inner diagram, set its position and add it to the elements
        if (innerDiagram != null) {
            innerDiagram!!.startingPoint.x += bodyBorder.startingPoint.x + widthMargin / 2
            innerDiagram!!.startingPoint.y += bodyBorder.startingPoint.y + heightMargin / 2
            elements.add(innerDiagram!!)
        }


    }
}