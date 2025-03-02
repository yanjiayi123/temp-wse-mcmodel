import org.jsoup.Jsoup
import org.jsoup.nodes.Document
import org.jsoup.select.Elements
import org.wse.modelcopilot.util.diagrambase.diagram.GraphicalElement
import org.wse.modelcopilot.util.diagrambase.diagram.atom.geometry.CubicCurve
import org.wse.modelcopilot.util.diagrambase.diagram.atom.geometry.MCPoint
import org.wse.modelcopilot.util.diagrambase.diagram.enum.ShapeType
import org.wse.modelcopilot.util.diagrambase.diagram.notation.CompositeGraphicalElement
import org.wse.modelcopilot.util.diagrambase.diagram.notation.link.Link
import org.wse.modelcopilot.util.model2diagramgenerator.diagram.notation.InnerDiagram
import org.wse.modelcopilot.util.model2diagramgenerator.sysmlv2.utils.DotUtils
import org.wse.modelcopilot.util.model2diagramgenerator.sysmlv2.utils.StringUtils
import java.io.ByteArrayOutputStream
import java.nio.charset.StandardCharsets
import java.util.regex.Pattern

class HierarchicalLayoutEngine {
    fun performLayout(root: CompositeGraphicalElement) {
        // 递归布局子节点
        for(it in root.elements) {
            if (it is InnerDiagram) {
                performLayout(it)
            }
        }

        // build Notation
        root.build()

        if(root is InnerDiagram) {
            // 生成 DOT 文件并调用 Graphviz
            val dotContent = buildDot(root)
            val svgContent = renderWithDot(dotContent)

            // 解析 SVG 结果
            parseSvgResult(svgContent, root)
        }
    }

    fun buildDot(node: CompositeGraphicalElement): String {
        val sb = StringBuilder()
        sb.append("digraph unix {\n")
        sb.append("remincross=true;\n")
        sb.append("searchsize=500;\n")
        sb.append("rankdir=BT;\n")
        sb.append("graph [splines=line];\n")

        for (child in node.elements) {
            if(child is Link) {
                appendLink(sb, child)
            } else {
                appendShape(sb, child)
            }
        }

        sb.append("}")
        return sb.toString()
    }

    fun appendLink(sb : StringBuilder, link: Link) {
        sb.append(getNodeUID(link.start))
        sb.append("->")
        sb.append(getNodeUID(link.end))
        sb.append("[arrowtail=none, arrowhead=none, minlen=1,")
        sb.append("color=\"" + DotUtils.formatColor(link.id) + "\"")

        sb.append("];\n")
    }

    fun getNodeUID(node: GraphicalElement) : String {
        return String.format("node%04d", node.id)
    }

    fun appendShape(sb: StringBuilder, node : GraphicalElement) {
        sb.append(getNodeUID(node))
        sb.append(" [")
        sb.append("shape=rect") // todo 目前所有元素只有矩形，此处后续会扩展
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

    fun renderWithDot(dotContent: String): String {
        val outputStream = ByteArrayOutputStream()
        val process = ProcessBuilder("dot", "-Tsvg").start()
        process.outputStream.use { it.write(dotContent.toByteArray()) }
        process.inputStream.transferTo(outputStream)
        return String(outputStream.toByteArray(), StandardCharsets.UTF_8)
    }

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
            if(paragraph.attr("id").equals("graph0")) {
                var str = paragraph.attr("transform")
                str = str.substring(str.indexOf("translate("))
                var end = str.indexOf(")")
                str = str.substring("translate(".length, end)
                var strlist = str.split(" ")
                translateX = strlist[0].toDouble()
                translateY = strlist[1].toDouble()
            } else {
                var classStr = paragraph.attr("class")
                if(classStr.equals("node")) {
                    var titles = paragraph.select("title")
                    var title = titles[0].text()

                    for(child in node.elements) {
                        if(getNodeUID(child).equals(title)) {
                            var polygons = paragraph.select("polygon")
                            var points = polygons[0].attr("points")
                            var pointStr1 = points.split(" ")[0].split(",")
                            var pointStr2 = points.split(" ")[1].split(",")
                            child.moveDelta(pointStr2[0].toDouble() + translateX, pointStr1[1].toDouble() + translateY)
                            break
                        }
                    }
                } else if(classStr.equals("edge")){
                    // todo 不管link的两个断点，只在乎path
                    var paths = paragraph.select("path")
                    var str = paths[0].attr("stroke")
                    str = str.replace("#", "")
                    var color = str.toInt(16)
                    var d = paths[0].attr("d")
                    d = d.replace("M", "")
                    d = d.replace(" ", ",")
                    d = d.replace("C", ",")
                    var pointStr = d.split(",")

                    for(link in node.elements) {
                        if(link.id.equals(color)) {
                            (link as Link).setCurve(MCPoint(pointStr[0].toDouble() + translateX, pointStr[1].toDouble() + translateY),
                                MCPoint(pointStr[2].toDouble() + translateX, pointStr[3].toDouble() + translateY),
                                MCPoint(pointStr[4].toDouble() + translateX, pointStr[5].toDouble() + translateY),
                                MCPoint(pointStr[6].toDouble() + translateX, pointStr[7].toDouble() + translateY))

                            // todo 添加label

                            link.build()
                        }
                    }
                }
            }
        }
    }

    // ======== 解析工具方法 ========

    private fun getLabelPoint(svg : String, color: Int) : MCPoint {
        val index = getIndexFromColor(svg, color)
        if(index == -1) return MCPoint(0.0,0.0)
        var tmp = svg.substring(index)
        var start = tmp.indexOf("points=\"")
        var end = tmp.indexOf("\"/>")
        tmp = tmp.substring(start+8, end).replace(" ", ",")
        val pointlist = tmp.split(",")
        //具体point选取哪个 end合适，start有问题，label可能有问题
        return MCPoint(pointlist[2].toDouble(), (pointlist[1].toDouble() + pointlist[3].toDouble()) / 2)
    }

    private fun getIndexFromColor(svg : String, color: Int): Int {
        var s = "stroke=\"" + StringUtils.goLowerCase(StringUtils.sharp000000(color)) + "\""
        var idx: Int = svg.indexOf(s)
        if (idx != -1) return idx
        s = ";stroke:" + StringUtils.goLowerCase(StringUtils.sharp000000(color)) + ";"
        idx = svg.indexOf(s)
        if (idx != -1) return idx
        s = "fill=\"" + StringUtils.goLowerCase(StringUtils.sharp000000(color)) + "\""
        idx = svg.indexOf(s)
        return if (idx != -1) idx else -1
    }

    private fun parseTransform(value: String): MCPoint {
        val regex = "translate\\(([\\d.]+),([\\d.]+)\\)".toRegex()
        return regex.find(value)?.let {
            MCPoint(it.groupValues[1].toDouble(), it.groupValues[2].toDouble())
        } ?: MCPoint.ZERO
    }

    private fun parseBezierCurves(d: String): List<CubicCurve> {
        return "C([\\d.]+),([\\d.]+) ([\\d.]+),([\\d.]+) ([\\d.]+),([\\d.]+)".toRegex()
            .findAll(d)
            .map {
                CubicCurve(
                    listOf(
                        MCPoint(it.groupValues[1].toDouble(), it.groupValues[2].toDouble()),
                        MCPoint(it.groupValues[3].toDouble(), it.groupValues[4].toDouble()),
                        MCPoint(it.groupValues[5].toDouble(), it.groupValues[6].toDouble()),
                        MCPoint(it.groupValues[7].toDouble(), it.groupValues[8].toDouble())
                    )
                )
            }.toList()
    }

    private fun parseTextPosition(text: org.jsoup.nodes.Element): MCPoint {
        val transform = text.attr("transform")
        return parseTransform(transform)
    }

    private fun parseArrowAngle(polygon: org.jsoup.nodes.Element?): Double {
        return polygon?.attr("transform")?.let {
            "rotate\\(([\\d.]+)\\)".toRegex().find(it)?.groupValues?.get(1)?.toDouble()
        } ?: 0.0
    }

    private fun escape(text: String): String {
        return text.replace("\"", "\\\"")
    }
}