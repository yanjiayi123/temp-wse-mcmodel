package org.wse.modelcopilot.util.model2diagramgenerator.diagram.notation

import org.wse.modelcopilot.util.model2diagramgenerator.diagram.atom.font.FontConfiguration
import org.wse.modelcopilot.util.model2diagramgenerator.diagram.atom.geometry.MCPoint
import org.wse.modelcopilot.util.model2diagramgenerator.diagram.atom.line.Line
import org.wse.modelcopilot.util.model2diagramgenerator.diagram.atom.text.AtomicText

/**
 * Represents a compartment line notation used to separate different sections in a diagram.
 * This class consists of a horizontal line and an optional title (text).
 *
 * @param lineLength The length of the compartment line.
 */
class CompartmentLineNotation(lineLength : Double) : CompositeGraphicalElement() {
    var line: Line = Line(MCPoint(lineLength,0.0))
    var text : AtomicText? = null
    var width : Double = lineLength
    var height : Double = 0.0

    /**
     * Sets the title of the compartment line.
     * The title is displayed above the line with italic styling.
     *
     * @param title The title text.
     * @return The current instance of `CompartmentLineNotation` for method chaining.
     */
    fun setTitle(title : String) : CompartmentLineNotation {
        text = AtomicText(title, FontConfiguration.italic(12))
        val textDim = text!!.calculateDimension()
        height = textDim.height + 3.0
        return this
    }

    /**
     * Sets the vertical position of the compartment line and the title (if present).
     * This method ensures the line and text are correctly placed in the diagram.
     *
     * @param ypos The vertical position where the compartment line should be placed.
     */
    fun setPosition(ypos : Double){
        elements.clear()
        line.startingPoint = MCPoint(0.0,ypos - 5.0)
        elements.add(line)
        if(text!=null){
            val textDim = text!!.calculateDimension()
            val nowWidth = (width - textDim.width) / 2
            text!!.startingPoint = MCPoint(nowWidth,ypos + 5.0)
            elements.add(text!!)
        }
    }
}