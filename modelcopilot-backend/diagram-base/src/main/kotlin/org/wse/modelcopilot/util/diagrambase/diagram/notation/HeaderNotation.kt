package org.wse.modelcopilot.util.diagrambase.diagram.notation

import org.wse.modelcopilot.util.diagrambase.diagram.atom.font.FontConfiguration
import org.wse.modelcopilot.util.diagrambase.diagram.atom.geometry.Dimension
import org.wse.modelcopilot.util.diagrambase.diagram.atom.geometry.MCPoint
import org.wse.modelcopilot.util.diagrambase.diagram.atom.text.AtomicText
import java.lang.Double.max

/**
 * Represents a header notation for diagram elements.
 * The header consists of a name and optional stereotype labels displayed above it.
 *
 * @param stereos A list of stereotype strings associated with the header.
 * @param name The name of the header.
 */
class HeaderNotation(val stereosStringList: MutableList<String>, nameString: String) : CompositeGraphicalElement() {
    var headerStereos = mutableListOf<AtomicText>()
    var headerName: AtomicText = AtomicText(nameString, FontConfiguration.bold(14))

    var width: Double = 0.0
    var height: Double = 0.0

    init {
        build()
    }

    /**
     * Positions the header elements (stereotypes and name) within the header box.
     * This ensures that all elements are properly centered and aligned.
     */
    private fun setPosition() {
        elements.clear()
        val nameDim = headerName.calculateDimension()
        val totalWidth = width
        var nowHeight = 10.0
        for (stereo in headerStereos) {
            val tmpDim = stereo.calculateDimension()
            val nowWidth = (totalWidth - tmpDim.width) / 2
            stereo.startingPoint = MCPoint(nowWidth, nowHeight)
            elements.add(stereo)
            nowHeight += tmpDim.height
        }
        val nowWidth = (totalWidth - nameDim.width) / 2
        this.headerName.startingPoint = MCPoint(nowWidth, nowHeight)
        elements.add(headerName)
    }

    /**
     * Sets the width and height of the header and adjusts the positions accordingly.
     *
     * @param width The new width of the header.
     * @param height The new height of the header.
     */
    fun setWidthAndHeight(width: Double, height: Double) {
        this.width = width
        this.height = height
        setPosition()
    }

    override fun build() {
        this.headerStereos =
            stereosStringList.stream().map { o -> AtomicText(o, FontConfiguration.italic(12)) }.toList()

        val nameDim = headerName.calculateDimension()
        var stereoDim = Dimension(0.0, 0.0)
        for (stereo in headerStereos) {
            val tmpDim = stereo.calculateDimension()
            stereoDim = Dimension(max(tmpDim.width, stereoDim.width), tmpDim.height + stereoDim.height)
        }

        width = stereoDim.width.coerceAtLeast(nameDim.width)
        height = stereoDim.height + nameDim.height
    }
}