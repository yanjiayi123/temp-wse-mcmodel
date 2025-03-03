package org.wse.modelcopilot.util.diagrambase.diagram.notation

import org.wse.modelcopilot.util.diagrambase.diagram.atom.font.FontConfiguration
import org.wse.modelcopilot.util.diagrambase.diagram.atom.geometry.MCPoint
import org.wse.modelcopilot.util.diagrambase.diagram.atom.text.AtomicText

/**
 * Represents a feature notation in a diagram, displaying a compartment with attributes.
 *
 * @param compartmentName The name of the compartment.
 * @param attributes A list of attribute strings contained within the compartment.
 */
class FeatureNotation(compartmentName: String, attributes: MutableList<String>) : CompositeGraphicalElement() {
    var compartmentName: AtomicText? = null
    var compartmentString: String
    var features: MutableList<AtomicText>
    var compartmentLine: CompartmentLineNotation = CompartmentLineNotation(0.0)

    var width: Double = 0.0
    var height: Double = 0.0
    var ypos: Double = 0.0

    init {
        this.compartmentString = compartmentName
        this.compartmentName = AtomicText(compartmentName, FontConfiguration.italic(12))
        this.features = arrayListOf()
        for (str in attributes) {
            this.features.add(AtomicText(str))
        }

        // Calculate initial width and height based on compartment name and attributes
        this.compartmentName?.let {
            this.width = it.calculateDimension().width
            this.height = it.calculateDimension().height
        }
        for (feature in this.features) {
            this.width = this.width.coerceAtLeast(feature.calculateDimension().width)
            this.height += feature.calculateDimension().height
        }
    }

    /**
     * Sets the width and vertical position (y-position) of the notation.
     *
     * @param width The width of the compartment.
     * @param ypos The vertical position of the compartment.
     */
    fun setWidthAndYPos(width: Double, ypos: Double) {
        this.width = width
        this.ypos = ypos
        setPosition()
    }

    /**
     * Adds a new attribute to the feature list.
     *
     * @param string The attribute to be added.
     */
    fun addAttribute(string: String) {
        features.add(AtomicText(string))
        setPosition()
    }

    /**
     * Sets the position of the compartment line and attributes within the notation.
     */
    private fun setPosition() {
        elements.clear()
        if (this.compartmentName != null){
            if (this.width != 0.0){
                this.width = this.width.coerceAtLeast(this.compartmentName!!.calculateDimension().width)
            } else{
                this.width = this.compartmentName!!.calculateDimension().width
            }
            this.height = this.compartmentName!!.calculateDimension().height
        }
        for(i in this.features) {
            this.width = this.width.coerceAtLeast(i.calculateDimension().width)
            this.height += i.calculateDimension().height
        }

        this.compartmentLine = CompartmentLineNotation(this.width)
        compartmentLine.setTitle(compartmentString)
        compartmentLine.setPosition(ypos)
        elements.add(compartmentLine)

        val x = 4.0
        var y = this.features[0].calculateDimension().height + 1.0
        this.compartmentName?.let {
            y += it.calculateDimension().height + 10.0
        }
        y /= 2

        var bodyWidth = 0.0
        for (feature in this.features) {
            bodyWidth = bodyWidth.coerceAtLeast(feature.calculateDimension().width)
        }

        for (feature in this.features) {
            feature.startingPoint = MCPoint(x, y + ypos)
            elements.add(feature)
            y += feature.calculateDimension().height
        }
    }
}