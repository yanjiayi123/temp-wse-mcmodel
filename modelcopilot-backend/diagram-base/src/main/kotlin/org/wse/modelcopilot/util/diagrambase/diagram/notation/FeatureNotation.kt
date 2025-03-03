package org.wse.modelcopilot.util.diagrambase.diagram.notation

import org.wse.modelcopilot.util.diagrambase.diagram.atom.font.FontConfiguration
import org.wse.modelcopilot.util.diagrambase.diagram.atom.geometry.MCPoint
import org.wse.modelcopilot.util.diagrambase.diagram.atom.text.AtomicText

/**
 * Represents a feature notation in a diagram.
 * This class is responsible for displaying a compartment containing attributes.
 *
 * @param compartmentName The name of the compartment.
 * @param attributes A list of attribute strings contained within the compartment.
 */
class FeatureNotation(compartmentName: String, attributes: MutableList<String>)  : CompositeGraphicalElement(){
    var compartmentName : AtomicText ?= null
    var compartmentString : String
    var features : MutableList<AtomicText>
    var compartmentLine : CompartmentLineNotation = CompartmentLineNotation(0.0)

    var width : Double = 0.0
    var height : Double = 0.0
    var ypos : Double = 0.0

    init{
        this.compartmentString = compartmentName
        this.compartmentName = AtomicText(compartmentName, FontConfiguration.italic(12))
        this.features = arrayListOf()
        for (str in attributes) {
            this.features.add(AtomicText(str))
        }

        if (this.compartmentName != null){
            this.width = this.compartmentName!!.calculateDimension().width
            this.height = this.compartmentName!!.calculateDimension().height
        }
        for(i in this.features) {
            this.width = this.width.coerceAtLeast(i.calculateDimension().width)
            this.height += i.calculateDimension().height
        }
    }

    /**
     * Sets the width and vertical position (y-position) of the notation.
     * This method ensures the notation is properly aligned within the diagram.
     *
     * @param width The width of the compartment.
     * @param ypos The vertical position of the compartment.
     */
    fun setWidthAndYPos(width: Double,ypos:Double) {
        this.width = width
        this.ypos = ypos
        setPosition()
    }

    /**
     * Adds a new attribute to the feature list.
     *
     * @param string The attribute to be added.
     */
    fun addAttribute(string : String) {
        features.add(AtomicText(string))
        setPosition()
    }

    /**
     * Sets the position of the compartment line and attributes within the notation.
     * This method ensures all elements are correctly placed.
     */
    private fun setPosition(){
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
        if (this.compartmentName != null){
            y += this.compartmentName!!.calculateDimension().height + 10.0
        }
        y /= 2
        var bodyWidth = 0.0
        for(i in this.features) {
            bodyWidth = bodyWidth.coerceAtLeast(i.calculateDimension().width)
        }
        for(i in this.features) {
            i.startingPoint = MCPoint(x,y+ypos)
            elements.add(i)
            y += i.calculateDimension().height
        }
    }
}