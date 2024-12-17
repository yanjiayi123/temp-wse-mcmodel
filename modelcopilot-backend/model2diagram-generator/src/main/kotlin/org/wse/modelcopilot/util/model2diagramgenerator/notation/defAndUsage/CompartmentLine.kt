package org.wse.modelcopilot.util.model2diagramgenerator.notation.defAndUsage


import org.wse.modelcopilot.util.model2diagramgenerator.atom.Line
import org.wse.modelcopilot.util.model2diagramgenerator.change.Position
import org.wse.modelcopilot.util.model2diagramgenerator.draw.Graphic
import org.wse.modelcopilot.util.model2diagramgenerator.font.FontConfiguration
import org.wse.modelcopilot.util.model2diagramgenerator.font.StringBounder
import org.wse.modelcopilot.util.model2diagramgenerator.geometry.Dimension
import org.wse.modelcopilot.util.model2diagramgenerator.notation.part.Text
import org.wse.modelcopilot.util.model2diagramgenerator.WithDimension

class CompartmentLine(lineLength : Double) : WithDimension {
    private var line: Line
    private var text : Text? = null

    init {
        line = Line(lineLength, 0.0)
    }

    fun setTitle(title : String) : CompartmentLine {
        text = Text(title, FontConfiguration.stereo(14))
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
        val dimension = calculateDimension(graphic.getStringBounder())

        // todo 斜体
        if(text != null) {
            val x = (dimension.width - text!!.calculateDimension(graphic.getStringBounder()).width) / 2
            val y = 3.0
            text!!.draw(graphic.apply(Position(x, y)))
        }
    }

}