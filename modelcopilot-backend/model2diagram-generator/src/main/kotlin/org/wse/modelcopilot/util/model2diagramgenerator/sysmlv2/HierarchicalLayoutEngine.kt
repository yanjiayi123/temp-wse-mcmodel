package org.wse.modelcopilot.util.model2diagramgenerator.sysmlv2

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
import org.wse.modelcopilot.util.model2diagramgenerator.sysmlv2.utils.StringUtils
import java.io.ByteArrayOutputStream
import java.io.IOException
import java.nio.charset.StandardCharsets
import java.util.regex.Pattern

/**
 * A layout engine for arranging hierarchical diagrams using Graphviz.
 * This class handles the layout and rendering of hierarchical graphical elements.
 */
class HierarchicalLayoutEngine {

    /**
     * Performs layout on the root composite graphical element.
     *
     * @param root The root composite graphical element to layout.
     */
    fun performLayout(root: CompositeGraphicalElement) {
        if(root is Link) return

        // Recursively layout child nodes
        for (it in root.elements) {
            if(it is CompositeGraphicalElement)  performLayout(it)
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
    private fun buildDot(node: CompositeGraphicalElement): String {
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
    private fun appendLink(sb: StringBuilder, link: Link) {
        sb.append(getNodeUID(link.start))
        sb.append("->")
        sb.append(getNodeUID(link.end))
        sb.append("[arrowtail=none, arrowhead=none, minlen=1,")
        sb.append("color=\"" + DotUtils.formatColor(link.id) + "\"")
        if(link.labelText != null) {
            sb.append(",label=<")
            val textDimension = link.labelText!!.calculateDimension()
            appendTable(sb, textDimension.width.toInt(), textDimension.height.toInt(), link.labelTextColor)
            sb.append(">")
        }

        if(link.startText != null) {
            sb.append(",taillabel=<")
            val textDimension = link.startText!!.calculateDimension()
            appendTable(sb, textDimension.width.toInt(), textDimension.height.toInt(), link.startTextColor)
            sb.append(">")
        }

        if(link.endText != null) {
            sb.append(",headlabel=<")
            val textDimension = link.endText!!.calculateDimension()
            appendTable(sb, textDimension.width.toInt(), textDimension.height.toInt(), link.endTextColor)
            sb.append(">")
        }
        sb.append("];\n")
    }

    /**
     * Appends a table to the DOT content.
     * The table is used to represent the link's label or text in a specific format.
     *
     * @param sb The StringBuilder to append to.
     * @param w The width of the table.
     * @param h The height of the table.
     * @param col The color of the table (in hexadecimal format).
     */
    private fun appendTable(sb: StringBuilder, w: Int, h: Int, col: Int) {
        sb.append("<TABLE ")
        sb.append("BGCOLOR=\"" + StringUtils.sharp000000(col) + "\" ")
        sb.append("FIXEDSIZE=\"TRUE\" WIDTH=\"$w\" HEIGHT=\"$h\">")
        sb.append("<TR")
        sb.append(">")
        sb.append("<TD")
        sb.append(">")
        sb.append("</TD>")
        sb.append("</TR>")
        sb.append("</TABLE>")
    }

    /**
     * Generates a unique node ID for a graphical element.
     *
     * @param node The graphical element.
     * @return The unique node ID as a string.
     */
    private fun getNodeUID(node: GraphicalElement): String {
        return String.format("node%04d", node.id)
    }

    /**
     * Appends a shape to the DOT content.
     *
     * @param sb The StringBuilder to append to.
     * @param node The graphical element to append.
     */
    private fun appendShape(sb: StringBuilder, node: GraphicalElement) {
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
    private fun renderWithDot(dotContent: String): String {
        try {
            val process = ProcessBuilder("dot", "-Tsvg")
                .redirectErrorStream(false)  // 分开处理 stdout 和 stderr
                .start()

            process.outputStream.use { it.write(dotContent.toByteArray()) }

            val outputStream = ByteArrayOutputStream()
            val errorStream = ByteArrayOutputStream()

            val stdoutThread = Thread {
                process.inputStream.transferTo(outputStream)
            }
            val stderrThread = Thread {
                process.errorStream.transferTo(errorStream)
            }

            stdoutThread.start()
            stderrThread.start()

            stdoutThread.join()
            stderrThread.join()

            val exitCode = process.waitFor()
            return if (exitCode == 0) {
                String(outputStream.toByteArray(), StandardCharsets.UTF_8)
            } else {
                "dot 命令执行失败，错误信息: ${String(errorStream.toByteArray(), StandardCharsets.UTF_8)}"
            }

        } catch (e: IOException) {
            return "dot 命令未安装或无法执行: ${e.message}"
        } catch (e: Exception) {
            return "执行 dot 命令时发生未知错误: ${e.message}"
        }
    }

    /**
     * Parses the SVG result and updates the positions of graphical elements.
     *
     * @param svg The SVG content to parse.
     * @param node The composite graphical element to update.
     */
    //todo 可考虑拆分逻辑
    private fun parseSvgResult(svg: String, node: CompositeGraphicalElement) {
        val pGraph = Pattern.compile("(?m)<svg\\s+width=\"(\\d+)pt\"\\s+height=\"(\\d+)pt\"")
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
                                for(i in 8 until pointStr.size step 6) {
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

                            //  add label
                            if(link.labelText != null) {
                                link.labelText!!.startingPoint =
                                    getLabelPoint(svg, link.labelTextColor).add(translateX, translateY)
                            }
                            if(link.startText != null) {
                                link.startText!!.startingPoint =
                                    getLabelPoint(svg, link.startTextColor).add(translateX, translateY).add(-2.0, 2.0)
                            }
                            if(link.endText != null) {
                                link.endText!!.startingPoint =
                                    getLabelPoint(svg, link.endTextColor).add(translateX, translateY).add(-2.0, -8.0)
                            }

                            link.build()
                        }
                    }
                }
            }
        }
    }

    /**
     * Retrieves the label point from the SVG for a given color.
     * This point is used to position text labels in the diagram.
     *
     * @param svg The SVG content.
     * @param color The color of the label.
     * @return The MCPoint representing the label's position.
     */
    private fun getLabelPoint(svg : String, color: Int) : MCPoint {
        val index = getIndexFromColor(svg, color)
        if(index == -1) return MCPoint(0.0,0.0)
        var tmp = svg.substring(index)
        val start = tmp.indexOf("points=\"")
        val end = tmp.indexOf("\"/>")
        tmp = tmp.substring(start+8, end).replace(" ", ",")
        val pointlist = tmp.split(",")
        return MCPoint(pointlist[2].toDouble(), (pointlist[1].toDouble() + pointlist[3].toDouble()) / 2)
    }

    /**
     * Retrieves the index of a specific color from the SVG content.
     * The color is used to identify a specific graphical element.
     *
     * @param svg The SVG content.
     * @param color The color to search for.
     * @return The index of the color, or -1 if not found.
     */
    private fun getIndexFromColor(svg : String, color: Int): Int {
        var s = "stroke=\"" + (StringUtils.sharp000000(color)).lowercase() + "\""
        var idx: Int = svg.indexOf(s)
        if (idx != -1) return idx
        s = ";stroke:" + (StringUtils.sharp000000(color)).lowercase() + ";"
        idx = svg.indexOf(s)
        if (idx != -1) return idx
        s = "fill=\"" + (StringUtils.sharp000000(color)).lowercase() + "\""
        idx = svg.indexOf(s)
        return if (idx != -1) idx else -1
    }

}