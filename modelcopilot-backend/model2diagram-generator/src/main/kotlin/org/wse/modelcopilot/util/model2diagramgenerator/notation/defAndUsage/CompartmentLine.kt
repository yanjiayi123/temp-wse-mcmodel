package org.wse.modelcopilot.util.model2diagramgenerator.notation.defAndUsage

import net.sourceforge.plantuml.klimt.font.StringBounder
import net.sourceforge.plantuml.klimt.geom.XDimension2D
import org.wse.modelcopilot.util.model2diagramgenerator.Drawable
import org.wse.modelcopilot.util.model2diagramgenerator.atom.Line
import org.wse.modelcopilot.util.model2diagramgenerator.change.Position
import org.wse.modelcopilot.util.model2diagramgenerator.draw.Graphic
import org.wse.modelcopilot.util.model2diagramgenerator.geometry.Dimension
import org.wse.modelcopilot.util.model2diagramgenerator.notation.part.Text
import org.wse.modelcopilot.util.model2diagramgenerator.withDimension

class CompartmentLine(lineLength : Double) : withDimension {
    private var line: Line
    private var text : Text? = null

    init {
        line = Line(lineLength, 0.0)
    }

    fun setTitle(title : String) : CompartmentLine {
        text = Text(title)
        return this
    }

    override fun calculateDimension(stringBounder: StringBounder): Dimension {
        var dimension = Dimension(line.getX(), 3.0)
        if(text != null) {
            dimension.height += text!!.calculateDimension(stringBounder).height
            dimension.width = Math.max(dimension.width, text!!.calculateDimension(stringBounder).width)
        }
        return dimension
    }


    override fun draw(graphic: Graphic) {
        graphic.draw(line)
        var dimension = calculateDimension(graphic.getStringBounder()!!)

        if(text != null) {
            var x = (dimension.width - text!!.calculateDimension(graphic.getStringBounder()!!).width) / 2
            var y = 3.0
            text!!.draw(graphic.apply(Position(x, y)))
        }
    }

}