package org.wse.modelcopilot.util.model2diagramgenerator.diagram

import net.sourceforge.plantuml.StringUtils
import org.jsoup.Jsoup
import org.jsoup.nodes.Document
import org.jsoup.select.Elements
import org.wse.modelcopilot.util.model2diagramgenerator.EntityImage
import org.wse.modelcopilot.util.model2diagramgenerator.atom.Rectangle
import org.wse.modelcopilot.util.model2diagramgenerator.change.Change
import org.wse.modelcopilot.util.model2diagramgenerator.change.OColor
import org.wse.modelcopilot.util.model2diagramgenerator.change.Position
import org.wse.modelcopilot.util.model2diagramgenerator.draw.Graphic
import org.wse.modelcopilot.util.model2diagramgenerator.enum.ShapeType
import org.wse.modelcopilot.util.model2diagramgenerator.font.StringBounder
import org.wse.modelcopilot.util.model2diagramgenerator.geometry.Dimension
import org.wse.modelcopilot.util.model2diagramgenerator.geometry.Point
import org.wse.modelcopilot.util.model2diagramgenerator.notation.Node
import org.wse.modelcopilot.util.model2diagramgenerator.notation.defAndUsage.CompartmentLine
import org.wse.modelcopilot.util.model2diagramgenerator.notation.link.Link
import org.wse.modelcopilot.util.model2diagramgenerator.notation.part.Header
import org.wse.modelcopilot.util.model2diagramgenerator.utils.DotUtils
import java.awt.Color
import java.io.ByteArrayOutputStream
import java.io.OutputStream
import java.nio.charset.StandardCharsets
import java.util.regex.Pattern
import kotlin.math.max

class StateUsageDiagram(name : String) : EntityImage{
    private val stereo = Char(171) + "state" + Char(187)
    private val name : String
    private val header : Header
    private val nodes = mutableListOf<Node>()
    private val links = mutableListOf<Link>() // todo 目前的link只支持内部link，不支持跨state层级的link

    private var startPosition = Position(0.0,0.0)
    private var dimension : Dimension? = null

    private var fullWidth = 0.0
    private var fullHeight = 0.0

    private var totalWidth = 0.0
    private var totalHeight = 0.0

    init {
        this.name = name
        this.header = Header(stereo, name)
    }

    override fun getShapeType(): ShapeType {
        return ShapeType.RECTANGLE
    }

    fun layout(graphic: Graphic) {
        for(node in nodes) {
            when(node.image) {
                is StateUsageDiagram -> {
                    (node.image as StateUsageDiagram).layout(graphic)
                }
            }
        }

        val sb = StringBuilder()
        sb.append("digraph unix {\n")
        sb.append("remincross=true;\n")
        sb.append("searchsize=500;\n")
        sb.append("graph [splines=line];\n")

        for (node in nodes) {
            node.calculateDimension(graphic.getStringBounder())
            node.appendShape(sb)
        }

        for (link in links) {
            link.appendLink(sb, graphic.getStringBounder())
        }

        sb.append("}")

        val baos = ByteArrayOutputStream()
        val cmd  = DotUtils.getCommand()
        run(sb.toString().toByteArray(), baos, cmd)
        baos.close()
        val result = baos.toByteArray()
        val svg = String(result, StandardCharsets.UTF_8)
        println(svg)

        val pGraph = Pattern.compile("(?m)\\<svg\\s+width=\"(\\d+)pt\"\\s+height=\"(\\d+)pt\"")
        val mGraph = pGraph.matcher(svg)
        check(mGraph.find())

        fullWidth = mGraph.group(1).toDouble()
        fullHeight = mGraph.group(2).toDouble()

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
                startPosition = Position(strlist[0].toDouble(), strlist[1].toDouble())
            } else {
                var classStr = paragraph.attr("class")
                if(classStr.equals("node")) {
                    var titles = paragraph.select("title")
                    var title = titles[0].text()

                    for(node in nodes) {
                        if(node.getUID().equals(title)) {
                            if(paragraph.select("polygon").isNotEmpty()) {
                                var polygons = paragraph.select("polygon")
                                var points = polygons[0].attr("points")
                                var pointStr1 = points.split(" ")[0].split(",")
                                var pointStr2 = points.split(" ")[1].split(",")
                                node.moveDelta(pointStr2[0].toDouble(), pointStr1[1].toDouble())
                                break
                            }
                            if(paragraph.select("ellipse").isNotEmpty()) {
                                var ellipse = paragraph.select("ellipse")
                                var cx = ellipse[0].attr("cx")
                                var cy = ellipse[0].attr("cy")
                                var rx = ellipse[0].attr("rx")
                                var ry = ellipse[0].attr("ry")
                                node.moveDelta(cx.toDouble() - rx.toDouble(), cy.toDouble() - ry.toDouble())
                            }
                        }
                    }
                } else if(classStr.equals("edge")){
                    //todo 可能会有多个path，目前只解析了一个path，所以会断开

                    // todo 不管link的两个断点，只在乎path
                    var paths = paragraph.select("path")
                    var str = paths[0].attr("stroke")
                    str = str.replace("#", "")
                    var color = str.toInt(16)
                    var d = paths[0].attr("d")
                    //todo 正则表达式咋就是不能用，先用笨方法了
                    d = d.replace("M", "")
                    d = d.replace(" ", ",")
                    d = d.replace("C", ",")
                    var pointStr = d.split(",")
                    //todo 先写着看看能不能跑通

                    for(link in links) {
                        if(link.getColor().equals(color)) {
                            link.setCurve(
                                Point(pointStr[0].toDouble(), pointStr[1].toDouble()),
                                Point(pointStr[2].toDouble(), pointStr[3].toDouble()),
                                Point(pointStr[4].toDouble(), pointStr[5].toDouble()),
                                Point(pointStr[6].toDouble(), pointStr[7].toDouble())
                            )

                            // 添加label
                            if(link.labelTextColor != 0) {
                                link.setLabelTextDimension(getLabelPoint(svg, link.labelTextColor))
                            }
                            if(link.startTextColor != 0) {
                                link.setStartTextDimension(getLabelPoint(svg, link.startTextColor))
                            }
                            if(link.endTextColor != 0) {
                                link.setEndTextDimension(getLabelPoint(svg, link.endTextColor))
                            }
                            break
                        }
                    }
                }
            }
        }

    }

    private fun getLabelPoint(svg : String, color: Int) : Point {
        val index = getIndexFromColor(svg, color)
        if(index == -1) return Point(0.0,0.0)
        var tmp = svg.substring(index)
        var start = tmp.indexOf("points=\"")
        var end = tmp.indexOf("\"/>")
        tmp = tmp.substring(start+8, end).replace(" ", ",")
        val pointlist = tmp.split(",")
        //具体point选取哪个 end合适，start有问题，label可能有问题
        return Point(pointlist[2].toDouble(), (pointlist[1].toDouble() + pointlist[3].toDouble()) / 2)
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

    fun run (input : ByteArray?, redirection: OutputStream, cmd : Array<String?>) {
        var process: Process
        val builder = ProcessBuilder(cmd.toList())
        builder.redirectErrorStream(true)
        process = builder.start()
        process.getOutputStream().use { os -> os.write(input!!) }
        process.inputStream.use { item ->
            val buffer = ByteArray(1024)
            var length: Int
            while (item.read(buffer).also { length = it } != -1) {
                redirection.write(buffer, 0, length)
            }
        }
    }

    fun addNode(node : Node) {
        nodes.add(node)
    }

    fun addLink(link : Link) {
        links.add(link)
    }

    override fun calculateDimension(stringBounder: StringBounder): Dimension {
        if(totalWidth == 0.0) {
            val headerDimension = header.calculateDimension(stringBounder)
            totalWidth = max(headerDimension.width, fullWidth)
            totalHeight = headerDimension.height + fullHeight
        }
        return Dimension(totalWidth, totalHeight)
    }

    override fun draw(graphic: Graphic) {
        var graphic = graphic
        val headerDimension = header.calculateDimension(graphic.getStringBounder())
        totalWidth = max(headerDimension.width, fullWidth)
        totalHeight = headerDimension.height + fullHeight

        val oColor = OColor(Color(0,0,0))
        val backColor = OColor(Color(209,223,242))
        val border = Rectangle(totalWidth, totalHeight,25.0)
        graphic.apply(backColor.back()).apply(oColor).draw(border)
        header.draw(graphic, totalWidth, headerDimension.height)

        if(nodes.isNotEmpty()) {
            val compartmentLine = CompartmentLine(totalWidth)
            graphic.apply(backColor.back()).apply(oColor).apply(Position(0.0, headerDimension.height)).draw(compartmentLine)
        }

        graphic = graphic.apply(Position(max(0.0, (headerDimension.width - fullWidth) / 2), headerDimension.height))
        graphic = graphic.apply(startPosition)
        for(node in nodes) {
            node.draw(graphic.apply(node.getPosition()))
        }
        for(link in links) {
            link.draw(graphic)
        }
    }

}