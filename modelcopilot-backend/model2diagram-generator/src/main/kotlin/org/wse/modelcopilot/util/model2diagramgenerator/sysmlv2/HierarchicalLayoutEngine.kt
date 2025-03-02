import org.jsoup.Jsoup
import org.jsoup.nodes.Document
import org.jsoup.select.Elements
import org.wse.modelcopilot.util.model2diagramgenerator.diagram.atom.geometry.CubicCurve
import org.wse.modelcopilot.util.model2diagramgenerator.diagram.atom.geometry.MCPoint
import org.wse.modelcopilot.util.model2diagramgenerator.diagram.notation.PackageNotation
import org.wse.modelcopilot.util.model2diagramgenerator.sysmlv2.Node
import org.wse.modelcopilot.util.model2diagramgenerator.sysmlv2.utils.StringUtils
import java.io.ByteArrayOutputStream
import java.nio.charset.StandardCharsets
import java.util.regex.Pattern

class HierarchicalLayoutEngine {
    fun performLayout(root: Node) {
        if(root.children.isEmpty()) {
            return
        }
        // 1. 递归布局子节点
        root.children.forEach { performLayout(it) }

        // 2. 生成 DOT 文件并调用 Graphviz
        val dotContent = buildDot(root)
        val svgContent = renderWithDot(dotContent)

        // 3. 解析 SVG 结果
        parseSvgResult(svgContent, root)

        setChildrenStartingPoint(root)
    }

    fun setChildrenStartingPoint(node : Node) {
        for(child in node.children) {
            child.moveDelta(node.graphicalElement.startingPoint.x, node.graphicalElement.startingPoint.y)
            setChildrenStartingPoint(child)
        }
    }

    fun buildDot(node: Node): String {
        val sb = StringBuilder()
        sb.append("digraph unix {\n")
        sb.append("remincross=true;\n")
        sb.append("searchsize=500;\n")
        sb.append("rankdir=BT;\n")
        sb.append("graph [splines=line];\n")

        for (child in node.children) {
            child.appendShape(sb)
        }

        for (link in node.links) {
            link.appendLink(sb)
        }

        sb.append("}")
        return sb.toString()
    }

    fun renderWithDot(dotContent: String): String {
        val outputStream = ByteArrayOutputStream()
        val process = ProcessBuilder("dot", "-Tsvg").start()
        process.outputStream.use { it.write(dotContent.toByteArray()) }
        process.inputStream.transferTo(outputStream)
        return String(outputStream.toByteArray(), StandardCharsets.UTF_8)
    }

    private fun parseSvgResult(svg: String, node: Node) {

        val pGraph = Pattern.compile("(?m)\\<svg\\s+width=\"(\\d+)pt\"\\s+height=\"(\\d+)pt\"")
        val mGraph = pGraph.matcher(svg)
        check(mGraph.find())

        val fullWidth = mGraph.group(1).toInt()
        val fullHeight = mGraph.group(2).toInt()

        (node.graphicalElement as PackageNotation).setBodyWidth(fullWidth.toDouble() + 5.0) // todo 确定到底margin都少
        node.graphicalElement.setBodyHeight(fullHeight.toDouble())
//        node.graphicalElement.buildNotation()

        //todo 之后需要写一个详细的svg解析函数，目前解析结构是固定的
        val doc: Document = Jsoup.parse(svg)
        val paragraphs: Elements = doc.select("g")
        for (paragraph in paragraphs) {
            if(paragraph.attr("id").equals("graph0")) {
                var str = paragraph.attr("transform")
                str = str.substring(str.indexOf("translate("))
                var end = str.indexOf(")")
                str = str.substring("translate(".length, end)
                var strlist = str.split(" ")
                node.graphicalElement.startingPoint = MCPoint(strlist[0].toDouble(), strlist[1].toDouble())
            } else {
                var classStr = paragraph.attr("class")
                if(classStr.equals("node")) {
                    var titles = paragraph.select("title")
                    var title = titles[0].text()

                    for(child in node.children) {
                        if(child.id.equals(title)) {
                            var polygons = paragraph.select("polygon")
                            var points = polygons[0].attr("points")
                            var pointStr1 = points.split(" ")[0].split(",")
                            var pointStr2 = points.split(" ")[1].split(",")
                            child.moveDelta(pointStr2[0].toDouble(), pointStr1[1].toDouble())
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
                    //todo 麻了，正则表达式咋就是不能用，先用笨方法了
                    d = d.replace("M", "")
                    d = d.replace(" ", ",")
                    d = d.replace("C", ",")
                    var pointStr = d.split(",")
                    //todo 先写着看看能不能跑通

                    for(link in node.links) {
                        if(link.color.equals(color)) {
                            link.setCurve(MCPoint(pointStr[0].toDouble(), pointStr[1].toDouble()),
                                MCPoint(pointStr[2].toDouble(), pointStr[3].toDouble()),
                                MCPoint(pointStr[4].toDouble(), pointStr[5].toDouble()),
                                MCPoint(pointStr[6].toDouble(), pointStr[7].toDouble()))

                            // todo 添加label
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