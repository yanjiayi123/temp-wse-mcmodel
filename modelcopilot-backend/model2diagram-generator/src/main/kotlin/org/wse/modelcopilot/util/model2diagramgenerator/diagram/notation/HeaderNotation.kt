package org.wse.modelcopilot.util.model2diagramgenerator.diagram.notation

import org.wse.modelcopilot.util.model2diagramgenerator.diagram.atom.font.FontConfiguration
import org.wse.modelcopilot.util.model2diagramgenerator.diagram.atom.geometry.Dimension
import org.wse.modelcopilot.util.model2diagramgenerator.diagram.atom.geometry.MCPoint
import org.wse.modelcopilot.util.model2diagramgenerator.diagram.atom.text.AtomicText
import java.lang.Double.max

/**
 * Represents a header notation for diagram elements.
 * The header consists of a name and optional stereotype labels displayed above it.
 *
 * @param stereos A list of stereotype strings associated with the header.
 * @param name The name of the header.
 */
class HeaderNotation (stereos : MutableList<String>, name : String) : CompositeGraphicalElement(){
    private var headerStereos = mutableListOf<AtomicText>()
    private var headerName : AtomicText = AtomicText(name, FontConfiguration.bold(14))

    var width : Double = 0.0
    var height : Double = 0.0

    init {
        this.headerStereos = stereos.stream().map { o-> AtomicText(o, FontConfiguration.italic(12)) }.toList()

        val nameDim = this.headerName.calculateDimension()
        var stereoDim = Dimension(0.0, 0.0)
        for(stereo in this.headerStereos) {
            val tmpDim = stereo.calculateDimension()
            stereoDim = Dimension(max(tmpDim.width, stereoDim.width), tmpDim.height + stereoDim.height)
        }

        this.width = stereoDim.width.coerceAtLeast(nameDim.width)
        this.height = stereoDim.height + nameDim.height + 20
    }

    /**
     * Positions the header elements (stereotypes and name) within the header box.
     * This ensures that all elements are properly centered and aligned.
     */
    private fun setPosition(){
        elements.clear()
        val nameDim = this.headerName.calculateDimension()
        val totalWidth = this.width
        var nowHeight = 10.0
        for(stereo in this.headerStereos) {
            val tmpDim = stereo.calculateDimension()
            val nowWidth = (totalWidth - tmpDim.width) / 2
            stereo.startingPoint = MCPoint(nowWidth,nowHeight)
            elements.add(stereo)
            nowHeight += tmpDim.height
        }
        val nowWidth = (totalWidth - nameDim.width) / 2
        this.headerName.startingPoint = MCPoint(nowWidth,nowHeight)
        elements.add(this.headerName)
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
}