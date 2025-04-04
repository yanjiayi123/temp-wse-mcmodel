package org.wse.modelcopilot.util.model2diagramgenerator.diagram

import net.atmp.ImageBuilder
import net.sourceforge.plantuml.FileFormat
import net.sourceforge.plantuml.FileFormatOption
import net.sourceforge.plantuml.klimt.*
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
import org.wse.modelcopilot.util.diagrambase.diagram.GraphicalElement
import org.wse.modelcopilot.util.diagrambase.diagram.enum.FileFormatType
import org.wse.modelcopilot.util.diagrambase.diagram.atom.*
import org.wse.modelcopilot.util.diagrambase.diagram.atom.line.Curve
import org.wse.modelcopilot.util.diagrambase.diagram.atom.line.Line
import org.wse.modelcopilot.util.diagrambase.diagram.atom.atomicShape.Ellipse
import org.wse.modelcopilot.util.diagrambase.diagram.atom.atomicShape.Polygon
import org.wse.modelcopilot.util.diagrambase.diagram.atom.atomicShape.Rectangle
import org.wse.modelcopilot.util.diagrambase.diagram.atom.geometry.Dimension
import org.wse.modelcopilot.util.diagrambase.diagram.atom.style.Style
import org.wse.modelcopilot.util.diagrambase.diagram.atom.text.AtomicText
import org.wse.modelcopilot.util.diagrambase.diagram.notation.CompositeGraphicalElement
import org.wse.modelcopilot.util.model2diagramgenerator.diagram.config.SVGConfig
import java.awt.Color
import java.io.OutputStream

/**
 * A class used to render diagrams by drawing graphical elements.
 *
 * @param fileFormat The file format for the output (default is [FileFormatType.SVG]).
 * @param graphicalElements A list of graphical elements to render (default is empty).
 */
class Figure(
    val fileFormat: FileFormatType = FileFormatType.SVG,
    val maxDimension: Dimension = Dimension(10.0, 10.0),
    val graphicalElements: MutableList<GraphicalElement> = mutableListOf()
) {
    private val defaultStyle: Style = Style.default()
    private val skinParam = SkinParam.create(UmlDiagramType.CLASS)

    // UGraphic is the main drawing context used for rendering elements on canvas
    // It is initialized based on the file format type. It is possible that formats such as PNG will be added in the future.
    private var uGraphic: UGraphic = when (fileFormat) {
        FileFormatType.SVG -> createGraphicSVG(skinParam)
        else -> createGraphicSVG(skinParam)
    }

    /**
     * Draws all graphical elements in the diagram.
     */
    fun draw() {
        for (graphicalElement in graphicalElements) draw(graphicalElement, uGraphic)
    }

    /**
     * Draws a single graphical element.
     *
     * @param graphicalElement The graphical element to draw.
     * @param tmpUGraphic The UGraphic context for drawing.
     */
    private fun draw(graphicalElement: GraphicalElement, tmpUGraphic: UGraphic) {
        val newUGraphic = tmpUGraphic.apply(UTranslate(graphicalElement.startingPoint.x, graphicalElement.startingPoint.y))
        when (graphicalElement) {
            is AtomicGraphicalElement -> drawAtomic(graphicalElement, newUGraphic)
            is CompositeGraphicalElement -> {
                for (item in graphicalElement.elements) {
                    draw(item, newUGraphic)
                }
            }
        }
    }

    /**
     * Draws an atomic graphical element.
     *
     * @param atomicGraphicalElement The atomic graphical element to draw.
     * @param uGraphic The UGraphic context for drawing.
     */
    private fun drawAtomic(atomicGraphicalElement: AtomicGraphicalElement, uGraphic: UGraphic) {
        // Apply translation, stroke, fill, and border colors to the drawing context
        var newUGraphic = uGraphic
        newUGraphic.apply(UTranslate(atomicGraphicalElement.startingPoint.x, atomicGraphicalElement.startingPoint.y))
        newUGraphic = newUGraphic
            .apply(UStroke(atomicGraphicalElement.style.stroke.dashVisible, atomicGraphicalElement.style.stroke.dashSpace, atomicGraphicalElement.style.stroke.thickness))
            .apply(HColorSimple.create(atomicGraphicalElement.style.backgroundColor).bg())
            .apply(HColorSimple.create(atomicGraphicalElement.style.color))

        // Determine the type of shape and draw it accordingly
        when (atomicGraphicalElement) {
            is Ellipse -> {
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
                newUGraphic.draw(ULine(atomicGraphicalElement.endingPoint.x - atomicGraphicalElement.startingPoint.x, 0.0))
            }

            is Curve -> {
                newUGraphic.draw(DotPath.fromBeziers(atomicGraphicalElement.cubicList.stream().map { o ->
                    XCubicCurve2D(
                        o.list[0].x,
                        o.list[0].y,
                        o.list[1].x,
                        o.list[1].y,
                        o.list[2].x,
                        o.list[2].y,
                        o.list[3].x,
                        o.list[3].y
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

    /**
     * Adds a graphical element to the diagram.
     *
     * @param graphicalElement The graphical element to add.
     */
    fun addGraphicalElement(graphicalElement: GraphicalElement) {
        graphicalElements.add(graphicalElement)
    }

    /**
     * Creates an SVG canvas for rendering.
     *
     * @param skinParam The skin parameters for the diagram.
     * @return A UGraphic context for SVG rendering.
     */
    private fun createGraphicSVG(skinParam: SkinParam): UGraphic {
        val fileFormatOption = FileFormatOption(SVGConfig.fileFormat, SVGConfig.withMetadata)
        val imageBuilder: ImageBuilder = ImageBuilder.imageBuilder(fileFormatOption)
        var option: SvgOption = SvgOption.basic().withPreserveAspectRatio(imageBuilder.preserveAspectRatio)
        option = option.withHoverPathColorRGB(SVGConfig.hoverPathColorRGB)
        option = option.withBackcolor(SVGConfig.backColor)
        option = option.withScale(SVGConfig.scaleFactor)
        option = option.withMinDim(XDimension2D(maxDimension.width + 4.0, maxDimension.height + 4.0))
        option = option.withColorMapper(fileFormatOption.colorMapper)
        option = option.withLinkTarget(skinParam.svgLinkTarget)
        option = option.withLengthAdjust(skinParam.getlengthAdjust())
        option = option.withSvgDimensionStyle(skinParam.svgDimensionStyle())

        // Build the actual UGraphic context
        return UGraphicSvg.build(option, false, 0, fileFormatOption.getDefaultStringBounder(SvgCharSizeHack.NO_HACK))
    }

    /**
     * Flushes the rendered diagram to an output stream.
     *
     * @param os The output stream to write the diagram to.
     */
    fun flush(os: OutputStream) {
        uGraphic.flushUg()
        uGraphic.writeToStream(os, null, 96)
        os.flush()
    }
}