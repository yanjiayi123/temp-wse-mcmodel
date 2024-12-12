package org.wse.modelcopilot.util.model2diagramgenerator.notation.part

import org.wse.modelcopilot.util.model2diagramgenerator.change.Position
import org.wse.modelcopilot.util.model2diagramgenerator.font.FontConfiguration
import org.wse.modelcopilot.util.model2diagramgenerator.draw.Graphic
import org.wse.modelcopilot.util.model2diagramgenerator.font.StringBounder
import org.wse.modelcopilot.util.model2diagramgenerator.geometry.Dimension
import org.wse.modelcopilot.util.model2diagramgenerator.withDimension

class DefUseHeader(stereo : String, name : String) : withDimension {
    var stereo : Text
    var name : Text

    private var width : Double = 0.0
    private var height : Double = 0.0

    init {
        this.name = Text(name, FontConfiguration.default(14))
        this.stereo = Text("stereo", FontConfiguration.default(12))
    }

    override fun calculateDimension(stringBounder: StringBounder): Dimension {
        val nameDim = name.calculateDimension(stringBounder)
        val stereoDim = stereo.calculateDimension(stringBounder)

        val width = Math.max(stereoDim.width, nameDim.width)
        val height = stereoDim.height + nameDim.height + 10
        return Dimension(width, height)
    }

    override fun draw(graphic: Graphic) {
        val stringBounder: StringBounder = graphic.getStringBounder()
        val nameDim = name.calculateDimension(stringBounder)
        val stereoDim = stereo.calculateDimension(stringBounder)

        val widthStereoAndName = Math.max(stereoDim.width, nameDim.width)
        val suppWith = Math.max(0.0, width - widthStereoAndName)

        val h1 = suppWith / 2

        val diffHeight = height - stereoDim.height - nameDim.height
        val xStereo = (widthStereoAndName - stereoDim.width) / 2 + h1
        val yStereo = diffHeight / 2
        stereo.draw(graphic.apply(Position(xStereo, yStereo)))

        graphic.apply(Position.x(-xStereo))

        val xName = (widthStereoAndName - nameDim.width) / 2 + h1
        val yName = diffHeight / 2 + stereoDim.height / 2
        name.draw(graphic.apply(Position(xName, yName)))

        graphic.apply(Position.x(-xName))
    }

    private fun setWidthAndHeight(width: Double, height: Double) {
        this.width = width
        this.height = height
    }

    fun draw(graphic: Graphic, width : Double, height : Double) {
        setWidthAndHeight(width, height)
        draw(graphic)
    }
}