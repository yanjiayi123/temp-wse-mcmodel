package org.wse.modelcopilot.util.model2diagramgenerator.diagram

import net.sourceforge.plantuml.StringUtils
import org.jsoup.Jsoup
import org.jsoup.nodes.Document
import org.jsoup.select.Elements
import org.wse.modelcopilot.util.model2diagramgenerator.EntityImage
import org.wse.modelcopilot.util.model2diagramgenerator.change.Position
import org.wse.modelcopilot.util.model2diagramgenerator.draw.Graphic
import org.wse.modelcopilot.util.model2diagramgenerator.enum.ShapeType
import org.wse.modelcopilot.util.model2diagramgenerator.font.StringBounder
import org.wse.modelcopilot.util.model2diagramgenerator.geometry.Dimension
import org.wse.modelcopilot.util.model2diagramgenerator.geometry.Point
import org.wse.modelcopilot.util.model2diagramgenerator.notation.Node
import org.wse.modelcopilot.util.model2diagramgenerator.notation.PackageNotation
import org.wse.modelcopilot.util.model2diagramgenerator.notation.link.Link
import org.wse.modelcopilot.util.model2diagramgenerator.utils.DotUtils
import java.io.ByteArrayOutputStream
import java.io.OutputStream
import java.nio.charset.StandardCharsets
import java.util.*
import java.util.regex.Pattern

class PackageDiagram(packageName : String) : EntityImage {
    private var packagePic : PackageNotation
    private var nodes = ArrayList<Node>()
    private var links = ArrayList<Link>()

    private var startPosition = Position(0.0,0.0)

    init {
        this.packagePic = PackageNotation(packageName, false, true)
    }

    fun addNode(node : Node) {
        nodes.add(node)
    }

    fun addLink(link : Link) {
        links.add(link)
    }

    override fun calculateDimension(stringBounder: StringBounder): Dimension {
        return packagePic.calculateDimension(stringBounder)
    }

    // todo 布局算法先暂时写在这个类里面，应该抽象出来一个ImageBuilder类，里面实现布局算法
    fun layout(graphic: Graphic) {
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

        val fullWidth = mGraph.group(1).toInt()
        val fullHeight = mGraph.group(2).toInt()

        packagePic.setBodyWidth(fullWidth.toDouble() + 5.0) // todo 确定到底margin都少
        packagePic.setBodyHeight(fullHeight.toDouble())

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
                            var polygons = paragraph.select("polygon")
                            var points = polygons[0].attr("points")
                            var pointStr1 = points.split(" ")[0].split(",")
                            var pointStr2 = points.split(" ")[1].split(",")
                            node.moveDelta(pointStr2[0].toDouble(), pointStr1[1].toDouble())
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

                    for(link in links) {
                        if(link.getColor().equals(color)) {
                            link.setCurve(Point(pointStr[0].toDouble(), pointStr[1].toDouble()),
                                Point(pointStr[2].toDouble(), pointStr[3].toDouble()),
                                Point(pointStr[4].toDouble(), pointStr[5].toDouble()),
                                Point(pointStr[6].toDouble(), pointStr[7].toDouble()))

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

    override fun draw(graphic: Graphic) {
        layout(graphic)
        packagePic.draw(graphic)
        var graphic = graphic.apply(startPosition)
        for(node in nodes) {
            node.draw(graphic.apply(node.getPosition()))
        }
        for(link in links) {
            link.draw(graphic)
        }
    }

    override fun getShapeType(): ShapeType {
        return ShapeType.RECTANGLE
    }

}