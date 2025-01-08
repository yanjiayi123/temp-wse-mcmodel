package org.wse.modelcopilot.util.model2diagramgenerator.notation.part

import org.wse.modelcopilot.util.model2diagramgenerator.change.Position
import org.wse.modelcopilot.util.model2diagramgenerator.font.FontConfiguration
import org.wse.modelcopilot.util.model2diagramgenerator.draw.Graphic
import org.wse.modelcopilot.util.model2diagramgenerator.font.StringBounder
import org.wse.modelcopilot.util.model2diagramgenerator.geometry.Dimension
import org.wse.modelcopilot.util.model2diagramgenerator.WithDimension
import java.lang.Double.max

class Header(stereo : String, name : String, feature : String ?= null) : WithDimension {
    var stereo : Text
    private var secondStereo : Text? = null
    var name : Text
    private var feature : Text ?= null

    private var width : Double = 0.0
    private var height : Double = 0.0

    init {
        this.name = Text(name, FontConfiguration.bold(14))
        this.stereo = Text(stereo, FontConfiguration.stereo(12))
        if (feature != null) {
            this.feature = Text(feature, FontConfiguration.bold(14))
        }
    }

    fun setSecondStereo(string : String) {
        secondStereo = Text(string, FontConfiguration.stereo(12))
    }

    override fun calculateDimension(stringBounder: StringBounder): Dimension {
        val nameDim = name.calculateDimension(stringBounder)
        val stereoDim = stereo.calculateDimension(stringBounder)

        var width = Math.max(stereoDim.width, nameDim.width)
        var height = stereoDim.height + nameDim.height + 20
        if(secondStereo != null) {
            val secondStereoDim = secondStereo!!.calculateDimension(stringBounder)
            width = width.coerceAtLeast(secondStereoDim.width)
            height += secondStereoDim.height
        }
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
        var secondStereoDim = Dimension(0.0, 0.0)
        if(secondStereo != null) {
            secondStereoDim = secondStereo!!.calculateDimension(stringBounder)
        }
        var featureDim = Dimension(0.0,0.0)
        if (feature != null) {
            featureDim = feature!!.calculateDimension(stringBounder)
        }


        var widthStereoAndName = stereoDim.width.coerceAtLeast(nameDim.width)
        if(secondStereo != null) {
            widthStereoAndName = widthStereoAndName.coerceAtLeast(secondStereoDim.width)
        }
        if (feature != null) {
            widthStereoAndName = widthStereoAndName.coerceAtLeast(featureDim.width)
        }
        val suppWith = 0.0.coerceAtLeast(width - widthStereoAndName)

        val h1 = suppWith / 2

        var diffHeight = height - stereoDim.height - nameDim.height - secondStereoDim.height
        if (feature != null) {
            diffHeight -= featureDim.height
        }
        val xStereo = (widthStereoAndName - stereoDim.width) / 2 + h1
        val yStereo = diffHeight / 2
        stereo.draw(graphic.apply(Position(xStereo, yStereo)))

        if (secondStereo != null) {
            val xSecondStereo = (widthStereoAndName - secondStereoDim.width) / 2 + h1
            val ySecondStereo = diffHeight / 2 + stereoDim.height
            secondStereo!!.draw(graphic.apply(Position(xSecondStereo, ySecondStereo)))
        }

        val xName = (widthStereoAndName - nameDim.width) / 2 + h1
        val yName = diffHeight / 2 + stereoDim.height + secondStereoDim.height
        name.draw(graphic.apply(Position(xName, yName)))

        if (feature != null) {
            val xFeature = (widthStereoAndName - featureDim.width) / 2 + h1
            val yFeature = diffHeight / 2 + stereoDim.height + nameDim.height + secondStereoDim.height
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