package org.wse.modelcopilot.util.model2diagramgenerator.draw

import net.atmp.ImageBuilder
import net.sourceforge.plantuml.FileFormat
import net.sourceforge.plantuml.FileFormatOption
import net.sourceforge.plantuml.klimt.UStroke
import net.sourceforge.plantuml.klimt.UTranslate
import net.sourceforge.plantuml.klimt.color.HColorSimple
import net.sourceforge.plantuml.klimt.color.HColors
import net.sourceforge.plantuml.klimt.drawing.UGraphic
import net.sourceforge.plantuml.klimt.drawing.svg.SvgOption
import net.sourceforge.plantuml.klimt.drawing.svg.UGraphicSvg
import net.sourceforge.plantuml.klimt.font.FontConfiguration
import net.sourceforge.plantuml.klimt.font.UFont
import net.sourceforge.plantuml.klimt.geom.XCubicCurve2D
import net.sourceforge.plantuml.klimt.geom.XDimension2D
import net.sourceforge.plantuml.klimt.shape.*
import net.sourceforge.plantuml.skin.SkinParam
import net.sourceforge.plantuml.skin.UmlDiagramType
import net.sourceforge.plantuml.text.SvgCharSizeHack
import org.wse.modelcopilot.util.model2diagramgenerator.Drawable
import org.wse.modelcopilot.util.model2diagramgenerator.atom.*
import org.wse.modelcopilot.util.model2diagramgenerator.atom.Line
import org.wse.modelcopilot.util.model2diagramgenerator.change.*
import org.wse.modelcopilot.util.model2diagramgenerator.enum.DiagramType
import org.wse.modelcopilot.util.model2diagramgenerator.enum.FileFormatType
import org.wse.modelcopilot.util.model2diagramgenerator.font.StringBounder
import org.wse.modelcopilot.util.model2diagramgenerator.font.SvgStringBounder
import java.awt.Color
import java.awt.Font
import java.io.OutputStream


class Graphic(fileFormatType: FileFormatType, diagramType: DiagramType, os: OutputStream) {
    private var uGraphic: UGraphic
    private var skinParam : SkinParam

    private val os: OutputStream
    private var diagramType : DiagramType
    private var fileFormatType : FileFormatType

    //current starting position
    private var position : Position = Position.none()

    // format configuration
    private var color : OColor = OColor.WHITE()
    private var backColor : OColor = OColor.WHITE()
    private var stroke : OStroke = OStroke.default()

    private var stringBounder : StringBounder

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
        this.stringBounder = SvgStringBounder()
    }

    constructor(o: Graphic) :
            this(o.fileFormatType, o.diagramType, o.os) {
        this.position = o.position
        this.color = o.color
        this.backColor = o.backColor

        this.stroke = o.stroke
        this.uGraphic = o.uGraphic
   }

    fun createGraphicSVG(skinParam : SkinParam): UGraphic {
        val fileFormatOption = FileFormatOption(FileFormat.SVG, false)
        val scaleFactor = 1.0
        val imageBuilder: ImageBuilder = ImageBuilder.imageBuilder(fileFormatOption)
        var option: SvgOption = SvgOption.basic().withPreserveAspectRatio(imageBuilder.getPreserveAspectRatio())
        option = option.withHoverPathColorRGB(null)
        option = option.withBackcolor(HColors.WHITE)
        option = option.withScale(scaleFactor)
        option = option.withMinDim(XDimension2D(500.0, 300.0))
        option = option.withColorMapper(fileFormatOption.colorMapper)
        option = option.withLinkTarget(skinParam.svgLinkTarget)
        option = option.withLengthAdjust(skinParam.getlengthAdjust())
        option = option.withSvgDimensionStyle(skinParam.svgDimensionStyle())
        return UGraphicSvg.build(option, false, 0, fileFormatOption.getDefaultStringBounder(SvgCharSizeHack.NO_HACK))
    }

    fun flush() {
        uGraphic?.flushUg()
        uGraphic?.writeToStream(os, null, 96)
        os.flush()
    }

    fun draw(shape: Any) {
        var newUGraphic = uGraphic
            .apply(UTranslate(position.x, position.y))
            .apply(UStroke(stroke.getDashVisible(),stroke.getDashSpace(),stroke.getThickness()))
            .apply(HColorSimple.create(color.getColor()))
            .apply(HColorSimple.create(backColor.getColor()).bg())
        when (shape) {
            is Ellipse -> {
                if(shape.fill) newUGraphic = newUGraphic.apply(HColorSimple.create(color.getColor()).bg())
                newUGraphic?.draw(UEllipse(shape.getMyWidth(), shape.getMyHeight(),shape.getMyStart(),shape.getMyExtend()))
            }
            is Empty -> {
                newUGraphic?.draw(UEmpty(shape.getMyWidth(), shape.getMyHeight()))
            }
            is Line -> {
                newUGraphic?.draw(ULine(shape.getX(),shape.getY()))
            }
            is Curve -> {
                newUGraphic?.draw(DotPath.fromBeziers(shape.getMyCubicList().stream().map { o ->
                    XCubicCurve2D(o.p1.getX(), o.p1.getY(), o.ctrl1.getX(), o.ctrl1.getY(), o.ctrl2.getX(), o.ctrl2.getY(), o.p2.getX(), o.p2.getY()) }.toList()))
            }
            is Polygon -> {
                val uPolygon = UPolygon()
                for(pair in shape.getMyPoints()) {
                    uPolygon.addPoint(pair.getX(), pair.getY())
                }
                newUGraphic?.draw(uPolygon)
            }
            is Rectangle -> {
                newUGraphic?.draw(URectangle.build(shape.getMyWidth(), shape.getMyHeight()).rounded(shape.getMyRounded()))
            }
            is AtomText -> {
                newUGraphic?.draw(UText.build(shape.getMyText(),
                    FontConfiguration.create(
                        UFont.build(shape.fontConfiguration.font.fontName, shape.getMyFont().getStyle(), shape.fontConfiguration.font.size),
                        HColorSimple.create(shape.fontConfiguration.color),
                        HColorSimple.create(Color.BLACK),
                        null,
                        8
                    )))
            }
            is Drawable -> {
                shape.draw(this)
            }
            else ->{
                println("wrong shape type $shape")
            }
        }
    }

    //
    fun apply(change: Change) : Graphic {
        val copy = copy(this)
        when(change) {
            is Position -> copy.position = copy.position.add(change)
            is OColor -> copy.color = change
            is BackColor -> copy.backColor = change.getBackColor()
            is OStroke -> copy.stroke = change
        }
        return copy
    }



    private fun copy(graphic: Graphic) : Graphic {
        return Graphic(graphic)
    }

    fun getColor() : OColor {
        return color
    }

    fun getStringBounder() : StringBounder {
        return stringBounder
    }

    fun getUg(): UGraphic {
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