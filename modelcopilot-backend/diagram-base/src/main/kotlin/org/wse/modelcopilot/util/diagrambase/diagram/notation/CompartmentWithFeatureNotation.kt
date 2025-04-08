package org.wse.modelcopilot.util.diagrambase.diagram.notation

import org.wse.modelcopilot.util.diagrambase.diagram.atom.font.FontConfiguration
import org.wse.modelcopilot.util.diagrambase.diagram.atom.geometry.MCPoint
import org.wse.modelcopilot.util.diagrambase.diagram.atom.text.AtomicText

/**
 * Represents a feature notation in a diagram, displaying a compartment with attributes.
 *
 * @param compartmentString The name of the compartment.
 * @param featureStrings A list of attribute strings contained within the compartment.
 */
class CompartmentWithFeatureNotation(val compartmentString: String, val featureStrings: MutableList<String>) : CompositeGraphicalElement() {
    var compartmentName: AtomicText? = null
    var features: MutableList<AtomicText> = mutableListOf()
    var compartmentLine: CompartmentLineNotation = CompartmentLineNotation(0.0)

    var width: Double = 0.0
    var height: Double = 0.0
    var ypos: Double = 0.0

    init {
        build()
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
        featureStrings.add(string)
        features.add(AtomicText(string))
        setPosition()
    }

    /**
     * Sets the position of the compartment line and attributes within the notation.
     */
    private fun setPosition() {
        elements.clear()
        if (compartmentName != null){
            if (width != 0.0){
                width = width.coerceAtLeast(compartmentName!!.calculateDimension().width)
            } else{
                width = compartmentName!!.calculateDimension().width
            }
            height = compartmentName!!.calculateDimension().height
        }
        for(i in features) {
            width = width.coerceAtLeast(i.calculateDimension().width)
            height += i.calculateDimension().height
        }

        compartmentLine = CompartmentLineNotation(width)
        compartmentLine.setTitle(compartmentString)
        compartmentLine.setPosition(ypos)
        elements.add(compartmentLine)

        val x = 4.0
        var y = features[0].calculateDimension().height + 1.0
        compartmentName?.let {
            y += it.calculateDimension().height + 10.0
        }
        y /= 2

        var bodyWidth = 0.0
        for (feature in features) {
            bodyWidth = bodyWidth.coerceAtLeast(feature.calculateDimension().width)
        }

        for (feature in features) {
            feature.startingPoint = MCPoint(x, y + ypos)
            elements.add(feature)
            y += feature.calculateDimension().height
        }
    }

    override fun build() {
        compartmentName = AtomicText(compartmentString, FontConfiguration.italic(12))
        features = arrayListOf()
        for (str in featureStrings) {
            features.add(AtomicText(str))
        }

        // Calculate initial width and height based on compartment name and attributes
        compartmentName?.let {
            width = it.calculateDimension().width
            height = it.calculateDimension().height
        }
        for (feature in features) {
            width = width.coerceAtLeast(feature.calculateDimension().width)
            height += feature.calculateDimension().height
        }
    }
}