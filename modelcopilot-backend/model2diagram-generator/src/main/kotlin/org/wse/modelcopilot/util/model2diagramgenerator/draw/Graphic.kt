package org.wse.modelcopilot.util.model2diagramgenerator.draw

import net.atmp.ImageBuilder
import net.sourceforge.plantuml.FileFormat
import net.sourceforge.plantuml.FileFormatOption
import net.sourceforge.plantuml.klimt.UChange
import net.sourceforge.plantuml.klimt.UParam
import net.sourceforge.plantuml.klimt.color.HColors
import net.sourceforge.plantuml.klimt.drawing.UGraphic
import net.sourceforge.plantuml.klimt.drawing.svg.SvgOption
import net.sourceforge.plantuml.klimt.drawing.svg.UGraphicSvg
import net.sourceforge.plantuml.klimt.font.StringBounder
import net.sourceforge.plantuml.klimt.geom.XCubicCurve2D
import net.sourceforge.plantuml.klimt.shape.*
import net.sourceforge.plantuml.skin.SkinParam
import net.sourceforge.plantuml.skin.UmlDiagramType
import net.sourceforge.plantuml.text.SvgCharSizeHack
import org.wse.modelcopilot.util.model2diagramgenerator.Drawable
import org.wse.modelcopilot.util.model2diagramgenerator.atom.*
import org.wse.modelcopilot.util.model2diagramgenerator.atom.Line
import org.wse.modelcopilot.util.model2diagramgenerator.enum.DiagramType
import org.wse.modelcopilot.util.model2diagramgenerator.enum.FileFormatType
import java.io.OutputStream


class Graphic(fileFormatType: FileFormatType, diagramType: DiagramType, os: OutputStream) {
    private var uGraphic: UGraphic
    private val os: OutputStream
    private var diagramType : DiagramType
    private var fileFormatType : FileFormatType

    private var skinParam : SkinParam


    init {
        this.diagramType = diagramType
        this.fileFormatType = fileFormatType
        when(diagramType) {
            DiagramType.PART -> skinParam = SkinParam.create(UmlDiagramType.CLASS)
            else -> skinParam = SkinParam.create(UmlDiagramType.CLASS)
        }
        uGraphic = when(fileFormatType) {
            FileFormatType.SVG -> createGraphicSVG(skinParam)
            else -> createGraphicSVG(skinParam)
        }
        this.os = os
    }

    constructor(fileFormatType: FileFormatType, diagramType: DiagramType, os: OutputStream, uGraphic: UGraphic) :
            this(fileFormatType, diagramType, os) {
        this.uGraphic = uGraphic
   }

    fun createGraphicSVG(skinParam : SkinParam): UGraphic {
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

    fun flush() {
        uGraphic.flushUg()
        uGraphic.writeToStream(os, null, 96)
        os.flush()
    }

    fun draw(shape: Any) {
        when (shape) {
            is Ellipse -> {
                uGraphic.draw(UEllipse(shape.getMyWidth(), shape.getMyHeight(),shape.getMyStart(),shape.getMyExtend()))
            }
            is Empty -> {
                uGraphic.draw(UEmpty(shape.getMyWidth(), shape.getMyHeight()))
            }
            is Line -> {
                uGraphic.draw(ULine(shape.getMyX(),shape.getMyY()))
            }
            is Curve -> {
                uGraphic.draw(DotPath.fromBeziers(shape.getMyCubicList().stream().map { o ->
                    XCubicCurve2D(o.p1.x, o.p1.y, o.ctrl1.x, o.ctrl1.y, o.ctrl2.x, o.ctrl2.y, o.p2.x, o.p2.y) }.toList()))
            }
            is Polygon -> {
                val uPolygon = UPolygon()
                for(pair in shape.getMyPoints()) {
                    uPolygon.addPoint(pair.first, pair.second)
                }
                uGraphic.draw(uPolygon)
            }
            is Rectangle -> {
                uGraphic.draw(URectangle.build(shape.getMyWidth(), shape.getMyHeight()).rounded(shape.getMyRounded()))
            }
            is Text -> {
                uGraphic.draw(UText.build(shape.getMyText(),shape.fontConfiguration))
            }
            is Drawable -> {
                shape.draw(this)
            }
            else ->{
                println("wrong shape type $shape")
            }
        }
    }

    fun apply(uChange: UChange) : Graphic {
//        return copy(uGraphic.apply(uChange))
        uGraphic = uGraphic.apply(uChange)
        return this
    }

    private fun copy(uGraphic: UGraphic) : Graphic {
        return Graphic(this.fileFormatType, this.diagramType, this.os, uGraphic)
    }

    fun getParam(): UParam? {
        return uGraphic?.param
    }

    fun getStringBounder() : StringBounder? {
        return uGraphic.stringBounder
    }

    fun getUg(): UGraphic? {
        return uGraphic
    }

    fun getSkinParam(): SkinParam {
        return skinParam
    }

    fun getDiagramType() : UmlDiagramType {
        return when(diagramType) {
            DiagramType.PART -> UmlDiagramType.CLASS
            else -> UmlDiagramType.CLASS
        }
    }
}