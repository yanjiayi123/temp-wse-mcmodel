package org.wse.modelcopilot.util.model2diagramgenerator.atom

import net.atmp.ImageBuilder
import net.sourceforge.plantuml.FileFormat
import net.sourceforge.plantuml.FileFormatOption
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
import org.wse.modelcopilot.util.model2diagramgenerator.enum.FileFormatType

class Figure(fileFormat: FileFormatType, private val graphicalElements: MutableList<GraphicalElement>) {
    private val defaultStyle: Shape.Style = Shape.Style(MCColor.black(), MCColor.white())
    private val skinParam = SkinParam.create(UmlDiagramType.CLASS)
    private var uGraphic: UGraphic= when(fileFormat) {
        FileFormatType.SVG -> createGraphicSVG(skinParam)
        else -> createGraphicSVG(skinParam)
    }

    fun draw(graphicalElement: GraphicalElement) {
        var newUGraphic = uGraphic
        if(graphicalElement.startingPoint!=null) {
            newUGraphic = uGraphic
                .apply(UTranslate(graphicalElement.getStartingPoint()!!.getX(), graphicalElement.getStartingPoint()!!.getY()))
        }
        when (graphicalElement) {
            is Ellipse -> {
                if (graphicalElement.getFill()) newUGraphic = newUGraphic.apply(HColorSimple.create(
                    graphicalElement.getStyle()?.getMCColor()?.getColor()).bg())
                newUGraphic.draw(
                    UEllipse(
                        graphicalElement.getWidth(),
                        graphicalElement.getHeight(),
                        graphicalElement.getStart(),
                        graphicalElement.getExtend()
                    )
                )
            }

            is Line -> {
                newUGraphic.draw(ULine(graphicalElement.getEndingPoint().first, graphicalElement.getEndingPoint().second))
            }

            is Curve -> {
                newUGraphic.draw(DotPath.fromBeziers(graphicalElement.getCubicList().stream().map { o ->
                    XCubicCurve2D(
                        o.p1.getX(),
                        o.p1.getY(),
                        o.ctrl1.getX(),
                        o.ctrl1.getY(),
                        o.ctrl2.getX(),
                        o.ctrl2.getY(),
                        o.p2.getX(),
                        o.p2.getY()
                    )
                }.toList()))
            }

            is Polygon -> {
                val uPolygon = UPolygon()
                for (pair in graphicalElement.getPoints()) {
                    uPolygon.addPoint(pair.getX(), pair.getY())
                }
                newUGraphic.draw(uPolygon)
            }

            is Rectangle -> {
                newUGraphic.draw(
                    URectangle.build(graphicalElement.getWidth(), graphicalElement.getHeight()).rounded(graphicalElement.getRounded())
                )
            }

            is AtomicText -> {
                newUGraphic.draw(
                    UText.build(
                        graphicalElement.getText(),
                        FontConfiguration.create(
                            UFont.build(
                                graphicalElement.getFontStyle().name,
                                graphicalElement.getFontStyle().style,
                                graphicalElement.getFontSize()
                            ),
                            HColorSimple.create(graphicalElement.getStyle()?.getMCColor()?.getColor()),
                            HColorSimple.create(MCColor.black().getColor()),
                            null,
                            8
                        )
                    )
                )
            }

            else -> {
                println("wrong shape type $graphicalElement")
            }
        }
    }

    private fun createGraphicSVG(skinParam : SkinParam): UGraphic {
        val fileFormatOption = FileFormatOption(FileFormat.SVG, false)
        val scaleFactor = 1.0
        val imageBuilder: ImageBuilder = ImageBuilder.imageBuilder(fileFormatOption)
        var option: SvgOption = SvgOption.basic().withPreserveAspectRatio(imageBuilder.preserveAspectRatio)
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
}