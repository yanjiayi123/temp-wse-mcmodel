import org.jsoup.Jsoup
import org.jsoup.nodes.Document
import org.jsoup.select.Elements
import org.wse.modelcopilot.util.diagrambase.diagram.GraphicalElement
import org.wse.modelcopilot.util.diagrambase.diagram.atom.geometry.CubicCurve
import org.wse.modelcopilot.util.diagrambase.diagram.atom.geometry.MCPoint
import org.wse.modelcopilot.util.diagrambase.diagram.atom.line.Curve
import org.wse.modelcopilot.util.diagrambase.diagram.notation.CompositeGraphicalElement
import org.wse.modelcopilot.util.diagrambase.diagram.notation.link.Link
import org.wse.modelcopilot.util.diagrambase.diagram.notation.InnerDiagram
import org.wse.modelcopilot.util.model2diagramgenerator.sysmlv2.utils.DotUtils
import java.io.ByteArrayOutputStream
import java.nio.charset.StandardCharsets
import java.util.regex.Pattern

/**
 * A layout engine for arranging hierarchical diagrams using Graphviz.
 */
class HierarchicalLayoutEngine {

    /**
     * Performs layout on the root composite graphical element.
     *
     * @param root The root composite graphical element to layout.
     */
    fun performLayout(root: CompositeGraphicalElement) {
        // Recursively layout child nodes
        for (it in root.elements) {
            if (it is InnerDiagram) {
                performLayout(it)
            }
        }

        // Build the notation
        root.build()

        if (root is InnerDiagram) {
            // Generate DOT file and render with Graphviz
            val dotContent = buildDot(root)
            val svgContent = renderWithDot(dotContent)

            // Parse the SVG result
            parseSvgResult(svgContent, root)
        }
    }

    /**
     * Builds a DOT representation of the composite graphical element.
     *
     * @param node The composite graphical element to convert to DOT.
     * @return The DOT content as a string.
     */
    fun buildDot(node: CompositeGraphicalElement): String {
        val sb = StringBuilder()
        sb.append("digraph unix {\n")
        sb.append("remincross=true;\n")
        sb.append("searchsize=500;\n")
        sb.append("nodesep=1.0;\n")
        sb.append("ranksep=1.0;\n")
        sb.append("overlap=false;\n")
        sb.append("rankdir=TB;\n")
        sb.append("graph [splines=polyline];\n")

        for (child in node.elements) {
            if (child is Link) {
                appendLink(sb, child)
            } else {
                appendShape(sb, child)
            }
        }

        sb.append("}")
        return sb.toString()
    }

    /**
     * Appends a link to the DOT content.
     *
     * @param sb The StringBuilder to append to.
     * @param link The link to append.
     */
    fun appendLink(sb: StringBuilder, link: Link) {
        sb.append(getNodeUID(link.start))
        sb.append("->")
        sb.append(getNodeUID(link.end))
        sb.append("[arrowtail=none, arrowhead=none, minlen=1,")
        sb.append("color=\"" + DotUtils.formatColor(link.id) + "\"")
        sb.append("];\n")
    }

    /**
     * Generates a unique node ID for a graphical element.
     *
     * @param node The graphical element.
     * @return The unique node ID as a string.
     */
    fun getNodeUID(node: GraphicalElement): String {
        return String.format("node%04d", node.id)
    }

    /**
     * Appends a shape to the DOT content.
     *
     * @param sb The StringBuilder to append to.
     * @param node The graphical element to append.
     */
    fun appendShape(sb: StringBuilder, node: GraphicalElement) {
        sb.append(getNodeUID(node))
        sb.append(" [")
        sb.append("shape=rect") // Currently, all elements are rectangles
        sb.append(",")
        sb.append("label=\"\"")
        sb.append(",")
        sb.append("width=" + DotUtils.pixelToInches(node.dimension.width))
        sb.append(",")
        sb.append("height=" + DotUtils.pixelToInches(node.dimension.height))
        sb.append(",")
        sb.append("color=\"" + DotUtils.formatColor(node.id) + "\"")
        sb.append("];")
        sb.append("\n")
    }

    /**
     * Renders the DOT content into an SVG using Graphviz.
     *
     * @param dotContent The DOT content to render.
     * @return The rendered SVG content as a string.
     */
    fun renderWithDot(dotContent: String): String {
        val outputStream = ByteArrayOutputStream()
        val process = ProcessBuilder("dot", "-Tsvg").start()
        process.outputStream.use { it.write(dotContent.toByteArray()) }
        process.inputStream.transferTo(outputStream)
        return String(outputStream.toByteArray(), StandardCharsets.UTF_8)
    }

    /**
     * Parses the SVG result and updates the positions of graphical elements.
     *
     * @param svg The SVG content to parse.
     * @param node The composite graphical element to update.
     */
    private fun parseSvgResult(svg: String, node: CompositeGraphicalElement) {
        val pGraph = Pattern.compile("(?m)\\<svg\\s+width=\"(\\d+)pt\"\\s+height=\"(\\d+)pt\"")
        val mGraph = pGraph.matcher(svg)
        check(mGraph.find())

        val fullWidth = mGraph.group(1).toInt()
        val fullHeight = mGraph.group(2).toInt()

        node.dimension.width = fullWidth.toDouble()
        node.dimension.height = fullHeight.toDouble()

        val doc: Document = Jsoup.parse(svg)
        val paragraphs: Elements = doc.select("g")
        var translateX = 0.0
        var translateY = 0.0
        for (paragraph in paragraphs) {
            if (paragraph.attr("id") == "graph0") {
                var str = paragraph.attr("transform")
                str = str.substring(str.indexOf("translate("))
                val end = str.indexOf(")")
                str = str.substring("translate(".length, end)
                val strlist = str.split(" ")
                translateX = strlist[0].toDouble()
                translateY = strlist[1].toDouble()
            } else {
                val classStr = paragraph.attr("class")
                if (classStr == "node") {
                    val titles = paragraph.select("title")
                    val title = titles[0].text()

                    for (child in node.elements) {
                        if (getNodeUID(child) == title) {
                            val polygons = paragraph.select("polygon")
                            val points = polygons[0].attr("points")
                            val pointStr1 = points.split(" ")[0].split(",")
                            val pointStr2 = points.split(" ")[1].split(",")
                            child.moveDelta(pointStr2[0].toDouble() + translateX, pointStr1[1].toDouble() + translateY)
                            break
                        }
                    }
                } else if (classStr == "edge") {
                    // Handle link paths
                    val paths = paragraph.select("path")
                    var str = paths[0].attr("stroke")
                    str = str.replace("#", "")
                    val color = str.toInt(16)
                    var d = paths[0].attr("d")
                    d = d.replace("M", "")
                    d = d.replace(" ", ",")
                    d = d.replace("C", ",")
                    val pointStr = d.split(",")

                    for (link in node.elements) {
                        if (link.id == color) {
                            val curve = Curve(mutableListOf())
                            curve.cubicList.add(CubicCurve(listOf(
                                MCPoint(pointStr[0].toDouble() + translateX, pointStr[1].toDouble() + translateY),
                                MCPoint(pointStr[2].toDouble() + translateX, pointStr[3].toDouble() + translateY),
                                MCPoint(pointStr[4].toDouble() + translateX, pointStr[5].toDouble() + translateY),
                                MCPoint(pointStr[6].toDouble() + translateX, pointStr[7].toDouble() + translateY)
                            )))
                            if(pointStr.size > 8) {
                                for(i in 8..pointStr.size-1 step 6) {
                                    curve.cubicList.add(
                                        CubicCurve(
                                            listOf(
                                                MCPoint(
                                                    pointStr[-2 + i].toDouble() + translateX,
                                                    pointStr[-1 + i].toDouble() + translateY
                                                ),
                                                MCPoint(
                                                    pointStr[0 + i].toDouble() + translateX,
                                                    pointStr[1 + i].toDouble() + translateY
                                                ),
                                                MCPoint(
                                                    pointStr[2 + i].toDouble() + translateX,
                                                    pointStr[3 + i].toDouble() + translateY
                                                ),
                                                MCPoint(
                                                    pointStr[4 + i].toDouble() + translateX,
                                                    pointStr[5 + i].toDouble() + translateY
                                                ),
                                            )
                                        )
                                    )
                                }
                            }
                            (link as Link).setCurveAndExtremity(curve)

                            // TODO: Add label support

                            link.build()
                        }
                    }
                }
            }
        }
    }
}