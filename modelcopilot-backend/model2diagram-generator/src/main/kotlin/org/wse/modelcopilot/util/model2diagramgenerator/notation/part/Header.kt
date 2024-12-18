package org.wse.modelcopilot.util.model2diagramgenerator.notation.part

import org.wse.modelcopilot.util.model2diagramgenerator.change.Position
import org.wse.modelcopilot.util.model2diagramgenerator.font.FontConfiguration
import org.wse.modelcopilot.util.model2diagramgenerator.draw.Graphic
import org.wse.modelcopilot.util.model2diagramgenerator.font.StringBounder
import org.wse.modelcopilot.util.model2diagramgenerator.geometry.Dimension
import org.wse.modelcopilot.util.model2diagramgenerator.WithDimension

class Header(stereo : String, name : String, feature : String ?= null) : WithDimension {
    var stereo : Text
    var name : Text
    private var feature : Text ?= null

    private var width : Double = 0.0
    private var height : Double = 0.0

    init {
        this.name = Text(name, FontConfiguration.default(14))
        this.stereo = Text(stereo, FontConfiguration.stereo(12))
        if (feature != null) {
            this.feature = Text(feature, FontConfiguration.bold(14))
        }
    }

    override fun calculateDimension(stringBounder: StringBounder): Dimension {
        val nameDim = name.calculateDimension(stringBounder)
        val stereoDim = stereo.calculateDimension(stringBounder)

        var width = Math.max(stereoDim.width, nameDim.width)
        var height = stereoDim.height + nameDim.height + 10
        if (feature != null) {
            val featureDim = feature!!.calculateDimension(stringBounder)
            width = width.coerceAtLeast(featureDim.width)
            height += featureDim.height
        }
        return Dimension(width, height)
    }

    override fun draw(graphic: Graphic) {
        val stringBounder: StringBounder = graphic.getStringBounder()
        val nameDim = name.calculateDimension(stringBounder)
        val stereoDim = stereo.calculateDimension(stringBounder)
        var featureDim = Dimension(0.0,0.0)
        if (feature != null) {
            featureDim = feature!!.calculateDimension(stringBounder)
        }
        var widthStereoAndName = stereoDim.width.coerceAtLeast(nameDim.width)
        if (feature != null) {
            widthStereoAndName = widthStereoAndName.coerceAtLeast(featureDim.width)
        }
        val suppWith = 0.0.coerceAtLeast(width - widthStereoAndName)

        val h1 = suppWith / 2

        var diffHeight = height - stereoDim.height - nameDim.height
        if (feature != null) {
            diffHeight -= featureDim.height
        }
        val xStereo = (widthStereoAndName - stereoDim.width) / 2 + h1
        val yStereo = diffHeight / 2
        stereo.draw(graphic.apply(Position(xStereo, yStereo)))

        val xName = (widthStereoAndName - nameDim.width) / 2 + h1
        val yName = diffHeight / 2 + stereoDim.height
        name.draw(graphic.apply(Position(xName, yName)))

        if (feature != null) {
            val xFeature = (widthStereoAndName - featureDim.width) / 2 + h1
            val yFeature = diffHeight / 2 + stereoDim.height + nameDim.height
            feature!!.draw(graphic.apply(Position(xFeature, yFeature)))
        }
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