package org.wse.modelcopilot.util.model2diagramgenerator.diagram.notation

import org.wse.modelcopilot.util.model2diagramgenerator.diagram.atom.font.FontConfiguration
import org.wse.modelcopilot.util.model2diagramgenerator.diagram.atom.geometry.Dimension
import org.wse.modelcopilot.util.model2diagramgenerator.diagram.atom.geometry.MCPoint
import org.wse.modelcopilot.util.model2diagramgenerator.diagram.atom.line.Line
import org.wse.modelcopilot.util.model2diagramgenerator.diagram.atom.text.AtomicText

class CompartmentLineNotation(lineLength : Double) : ShapeNotation() {
    var line: Line
    var text : AtomicText? = null
    var width : Double = lineLength
    var height : Double = 0.0

    init {
        line = Line(MCPoint(lineLength,0.0))
    }

    fun setTitle(title : String) : CompartmentLineNotation {
        text = AtomicText(title, FontConfiguration.italic(12))
        val textDim = text!!.calculateDimension()
        height = textDim.height + 3.0
        return this
    }

    fun setPosition(ypos : Double){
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