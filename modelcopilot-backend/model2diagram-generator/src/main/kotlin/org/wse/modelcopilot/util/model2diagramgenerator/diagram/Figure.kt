package org.wse.modelcopilot.util.model2diagramgenerator.diagram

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
import org.wse.modelcopilot.util.model2diagramgenerator.diagram.enum.FileFormatType
import org.wse.modelcopilot.util.model2diagramgenerator.diagram.atom.*
import org.wse.modelcopilot.util.model2diagramgenerator.diagram.atom.line.Curve
import org.wse.modelcopilot.util.model2diagramgenerator.diagram.atom.line.Line
import org.wse.modelcopilot.util.model2diagramgenerator.diagram.atom.atomicShape.Ellipse
import org.wse.modelcopilot.util.model2diagramgenerator.diagram.atom.atomicShape.Polygon
import org.wse.modelcopilot.util.model2diagramgenerator.diagram.atom.atomicShape.Rectangle
import org.wse.modelcopilot.util.model2diagramgenerator.diagram.atom.style.Style
import org.wse.modelcopilot.util.model2diagramgenerator.diagram.atom.text.AtomicText
import org.wse.modelcopilot.util.model2diagramgenerator.diagram.notation.CompartmentLineNotation
import org.wse.modelcopilot.util.model2diagramgenerator.diagram.notation.FeatureNotation
import org.wse.modelcopilot.util.model2diagramgenerator.diagram.notation.GraphicalNotation
import java.awt.Color
import java.io.OutputStream

/**
 * this class is used to draw diagrams
 */
class Figure(fileFormat: FileFormatType = FileFormatType.SVG,
             val graphicalElements: MutableList<GraphicalElement> = mutableListOf()) {
    private val defaultStyle: Style = Style.default()
    private val skinParam = SkinParam.create(UmlDiagramType.CLASS)
    private var uGraphic: UGraphic= when(fileFormat) {
        FileFormatType.SVG -> createGraphicSVG(skinParam)
        else -> createGraphicSVG(skinParam)
    }

    fun draw() {
        for (graphicalElement in graphicalElements) draw(graphicalElement)
    }

    private fun draw(graphicalElement: GraphicalElement) {
        val newUGraphic = uGraphic.apply(UTranslate(graphicalElement.startingPoint.x, graphicalElement.startingPoint.y))

        when (graphicalElement) {
            is AtomicGraphicalElement -> drawAtomic(graphicalElement, newUGraphic)
//            is FeatureNotation -> drawFeatureNotation(graphicalElement,newUGraphic)
            is GraphicalNotation -> {
                for(item in graphicalElement.elements) {
                    draw(item)
                }
            }
        }
    }

    private fun drawFeatureNotation(featureNotation: FeatureNotation, uGraphic: UGraphic){
        if(featureNotation.compartmentName != null){
            val compartmentLineNotation = CompartmentLineNotation(featureNotation.width)
        }
    }

    //Each element has its own drawing
    private fun drawAtomic(atomicGraphicalElement: AtomicGraphicalElement, uGraphic: UGraphic) {
        var newUGraphic = uGraphic
        newUGraphic.apply(UTranslate(atomicGraphicalElement.startingPoint.x, atomicGraphicalElement.startingPoint.y))
        newUGraphic = newUGraphic
            .apply(UStroke(atomicGraphicalElement.style.stroke.dashVisible, atomicGraphicalElement.style.stroke.dashSpace, atomicGraphicalElement.style.stroke.thickness))
            .apply(HColorSimple.create(atomicGraphicalElement.style.backgroundColor).bg())
            .apply(HColorSimple.create(atomicGraphicalElement.style.color))

        when(atomicGraphicalElement) {
            is Ellipse -> {
//                if (graphicalElement.getFill()) newUGraphic = newUGraphic.apply(HColorSimple.create(
//                    graphicalElement.getStyle()?.getMCColor()?.getColor()).bg())
                newUGraphic.draw(
                    UEllipse(
                        atomicGraphicalElement.width,
                        atomicGraphicalElement.height,
                        atomicGraphicalElement.start,
                        atomicGraphicalElement.extend
                    )
                )
            }

            is Line -> {
                newUGraphic.draw(ULine(atomicGraphicalElement.endingPoint.x - atomicGraphicalElement.startingPoint.x
                    , 0.0))
            }

            is Curve -> {
                newUGraphic.draw(DotPath.fromBeziers(atomicGraphicalElement.cubicList.stream().map { o ->
                    XCubicCurve2D(
                        o.p1.x,
                        o.p1.y,
                        o.ctrl1.x,
                        o.ctrl1.y,
                        o.ctrl2.x,
                        o.ctrl2.y,
                        o.p2.x,
                        o.p2.y
                    )
                }.toList()))
            }

            is Polygon -> {
                val uPolygon = UPolygon()
                for (pair in atomicGraphicalElement.points) {
                    uPolygon.addPoint(pair.x, pair.y)
                }
                newUGraphic.draw(uPolygon)
            }

            is Rectangle -> {
                newUGraphic.draw(
                    URectangle.build(atomicGraphicalElement.width, atomicGraphicalElement.height).rounded(atomicGraphicalElement.rounded)
                )
            }

            is AtomicText -> {
                newUGraphic.draw(
                    UText.build(
                        atomicGraphicalElement.text,
                        FontConfiguration.create(
                            UFont.build(
                                atomicGraphicalElement.fontConfig.font.fontName,
                                atomicGraphicalElement.fontConfig.font.style,
                                atomicGraphicalElement.fontConfig.font.size
                            ),
                            HColorSimple.create(atomicGraphicalElement.style.color),
                            HColorSimple.create(Color.BLACK),
                            null,
                            8
                        )
                    )
                )
            }

            else -> {
                println("wrong shape type $atomicGraphicalElement")
            }
        }
    }

    fun addGraphicalElement(graphicalElement: GraphicalElement) {
        graphicalElements.add(graphicalElement)
    }

    //Generate svg canvas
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

    fun flush(os : OutputStream) {
        uGraphic.flushUg()
        uGraphic.writeToStream(os, null, 96)
        os.flush()
    }
}