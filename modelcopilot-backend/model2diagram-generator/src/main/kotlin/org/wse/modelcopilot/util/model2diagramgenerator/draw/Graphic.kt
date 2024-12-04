package org.wse.modelcopilot.util.model2diagramgenerator.draw

import net.atmp.ImageBuilder
import net.sourceforge.plantuml.FileFormat
import net.sourceforge.plantuml.FileFormatOption
import net.sourceforge.plantuml.core.DiagramType
import net.sourceforge.plantuml.klimt.UChange
import net.sourceforge.plantuml.klimt.UParam
import net.sourceforge.plantuml.klimt.UShape
import net.sourceforge.plantuml.klimt.color.HColors
import net.sourceforge.plantuml.klimt.drawing.UGraphic
import net.sourceforge.plantuml.klimt.drawing.svg.SvgOption
import net.sourceforge.plantuml.klimt.drawing.svg.UGraphicSvg
import net.sourceforge.plantuml.klimt.font.StringBounder
import net.sourceforge.plantuml.klimt.shape.UEllipse
import net.sourceforge.plantuml.skin.SkinParam
import net.sourceforge.plantuml.skin.UmlDiagramType
import net.sourceforge.plantuml.text.SvgCharSizeHack
import org.wse.modelcopilot.util.model2diagramgenerator.Drawable
import org.wse.modelcopilot.util.model2diagramgenerator.atom.Shape
import java.io.OutputStream


class Graphic(fileTypeStr: String, diagramTypeStr: String, os: OutputStream){
    private var uGraphic: UGraphic?
    private val os: OutputStream
    private var skinParam : SkinParam
    private var diagramType : UmlDiagramType

    init {
        when(diagramTypeStr) {
            "PART" -> diagramType = UmlDiagramType.CLASS
            else -> diagramType = UmlDiagramType.CLASS
        }
        skinParam = SkinParam.create(diagramType)
        uGraphic = when(fileTypeStr) {
            "SVG" -> createGraphicSVG(skinParam)
            else -> createGraphicSVG(skinParam)
        }
        this.os = os
    }

    fun createGraphicSVG(skinParam : SkinParam): UGraphic? {
        val fileFormatOption = FileFormatOption(FileFormat.SVG, false)
        val stringBounder: StringBounder = fileFormatOption.getDefaultStringBounder(SvgCharSizeHack.NO_HACK)
        val scaleFactor = 1.0
        val imageBuilder: ImageBuilder = ImageBuilder.imageBuilder(fileFormatOption)
        var option: SvgOption = SvgOption.basic().withPreserveAspectRatio(imageBuilder.getPreserveAspectRatio())
        option = option.withHoverPathColorRGB(null)
        option = option.withBackcolor(HColors.WHITE)
        option = option.withScale(scaleFactor)
        option = option.withColorMapper(fileFormatOption.colorMapper)
        option = option.withLinkTarget(skinParam.svgLinkTarget)
        option = option.withLengthAdjust(skinParam.getlengthAdjust())
        option = option.withSvgDimensionStyle(skinParam.svgDimensionStyle())
        return UGraphicSvg.build(option, false, 0, stringBounder)
    }

    fun drawAll(drawable: Drawable) {
        drawable.draw(this)

        uGraphic?.flushUg()
        uGraphic?.writeToStream(os, null, 96)
        os.flush()
    }

    fun drawShape(shape: Shape) {
        uGraphic?.draw(shape.getShape())
    }

    fun apply(uChange: UChange) : Graphic{
        uGraphic = uGraphic?.apply(uChange)
        return this
    }

    fun getParam(): UParam? {
        return uGraphic?.param
    }

    fun getStringBounder() : StringBounder? {
        return uGraphic?.stringBounder
    }

    fun getUg(): UGraphic? {
        return uGraphic
    }

    fun getSkinParam(): SkinParam {
        return skinParam
    }

    fun getDiagramType() : UmlDiagramType {
        return diagramType
    }
}