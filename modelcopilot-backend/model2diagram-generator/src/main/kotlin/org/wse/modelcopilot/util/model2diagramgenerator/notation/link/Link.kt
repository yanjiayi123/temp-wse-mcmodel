package org.wse.modelcopilot.util.model2diagramgenerator.notation.link

import net.sourceforge.plantuml.decoration.Rainbow
import net.sourceforge.plantuml.skin.UmlDiagramType
import net.sourceforge.plantuml.stereo.Stereotype
import net.sourceforge.plantuml.style.*
import net.sourceforge.plantuml.svek.SvekEdge
import org.wse.modelcopilot.util.model2diagramgenerator.Drawable
import org.wse.modelcopilot.util.model2diagramgenerator.atom.Curve
import org.wse.modelcopilot.util.model2diagramgenerator.change.BackColor
import org.wse.modelcopilot.util.model2diagramgenerator.change.OColor
import org.wse.modelcopilot.util.model2diagramgenerator.change.Position
import org.wse.modelcopilot.util.model2diagramgenerator.diagram.ColorCounter
import org.wse.modelcopilot.util.model2diagramgenerator.draw.Graphic
import org.wse.modelcopilot.util.model2diagramgenerator.enum.ExtremityType
import org.wse.modelcopilot.util.model2diagramgenerator.font.StringBounder
import org.wse.modelcopilot.util.model2diagramgenerator.geometry.CubicCurve
import org.wse.modelcopilot.util.model2diagramgenerator.geometry.Dimension
import org.wse.modelcopilot.util.model2diagramgenerator.geometry.Point
import org.wse.modelcopilot.util.model2diagramgenerator.notation.Node
import org.wse.modelcopilot.util.model2diagramgenerator.notation.part.Text
import org.wse.modelcopilot.util.model2diagramgenerator.utils.DotUtils
import org.wse.modelcopilot.util.model2diagramgenerator.utils.StringUtils
import java.awt.Color
import java.lang.Math.PI
import java.lang.Math.atan2


class Link (node1 : Node, node2 : Node, extremityType: ExtremityType, stringBounder: StringBounder): Drawable {
    private var dx : Double
    private var dy : Double

    private var curve : Curve? = null

    private var node1 : Node
    private var node2 : Node

    private var extremity : Extremity? = null
    private var extremityType : ExtremityType
    private var extremityStartPoint : Point = Point(0.0, 0.0)

    private var labelText : Text? = null
    var labelTextColor : Int = 0
    private var labelTextDimension : Point? = null
    private var startText : Text? = null
    var startTextColor : Int = 0
    private var startTextDimension : Point? = null
    private var endText : Text? = null
    var endTextColor : Int = 0
    private var endTextDimension : Point? = null

    private var stringBounder : StringBounder

    var node1Port : Point? = null
    var node2Port : Point? = null

    private val color : Int //todo 表示node和link的编号，不过为啥叫color呢

    init {
        this.dx = 0.0
        this.dy = 0.0

        this.node1 = node1
        this.node2 = node2

        this.color = ColorCounter.get()

        this.extremityType = extremityType

        this.stringBounder = stringBounder
    }

    constructor(node1 : Node, node2 : Node, extremityType: ExtremityType, stringBounder: StringBounder
                , labelText: Text?, startText: Text?, endText: Text?)
            : this(node1, node2, extremityType, stringBounder) {
        this.labelText = labelText
        this.labelTextColor = ColorCounter.get()
        this.startText = startText
        this.startTextColor = ColorCounter.get()
        this.endText = endText
        this.endTextColor = ColorCounter.get()
            }

    fun setCurve(p0 : Point, p1 : Point, p2 : Point, p3 : Point) {
        curve = Curve(arrayListOf(CubicCurve(p0,p1,p2,p3)))
        setPort(p3, p0, p1)
    }

    fun setPort(p0 : Point, p1 : Point, p2 : Point) {
        var angle = calculateAngleInPi(p0.getX(), p0.getY(), p2.getX(), p2.getY())

        val length = 12.0

        val x = length * Math.cos(angle)
        val y = length * Math.sin(angle)

        extremityStartPoint = Point(p0.getX(), p0.getY())
        node1Port = p0
        node2Port = p1

        setExtremity(angle)
    }

    fun setExtremity(angle : Double) {
        var angle = angle

        extremity = when(extremityType) {
            ExtremityType.NONCOMPOSITE -> DiamondExtremity(false, Point(0.0, 0.0), angle)
            ExtremityType.COMPOSITE -> DiamondExtremity(true, Point(0.0, 0.0), angle)
            ExtremityType.SUBCLASSIFICATION -> TriangleExtremity(false, Point(0.0, 0.0), angle)
            ExtremityType.DEFINITION -> DefExtremity(false, Point(0.0, 0.0), angle)
            ExtremityType.REF_SUBSETTING -> RefExtremity(false, Point(0.0, 0.0), angle)
            ExtremityType.REDEFINITION -> ReDefExtremity(false, Point(0.0, 0.0), angle)
            ExtremityType.UNOWNED ->  UnownedExtremity(false, angle)
            ExtremityType.OWNED -> OwnedExtremity(false, angle)
            else -> DiamondExtremity(true, Point(0.0, 0.0), angle)
        }
    }

    fun calculateAngleInPi(x1: Double, y1: Double, x2: Double, y2: Double): Double {
        val deltaX = x2 - x1
        val deltaY = y2 - y1
        var angleInRadians = atan2(deltaY, deltaX) // atan2 计算角度（弧度）
        angleInRadians = -angleInRadians
        return if (angleInRadians >= 0) angleInRadians else angleInRadians + 2 * PI // 确保弧度在 [0, 2π) 范围
    }

    fun setDx(dx : Double) {
        this.dx = dx
    }

    fun setDy(dy : Double) {
        this.dy = dy
    }

    fun getColor() : Int {
        return color
    }

    override fun draw(graphic: Graphic) {
        var graphic = graphic
        var x = dx
        var y = dy

        val currentStyleBuilder: StyleBuilder = graphic.getSkinParam().currentStyleBuilder
        val styleLine: Style = getDefaultStyleDefinition(null, graphic.getDiagramType()).getMergedStyle(currentStyleBuilder)
        val rainbow = Rainbow.build(styleLine, graphic.getSkinParam().getIHtmlColorSet())

        var arrowHeadColor = rainbow.arrowHeadColor
        var color = rainbow.color

        graphic = graphic.apply(BackColor.WHITE()).apply(OColor(Color.BLACK))

        val todraw = curve

//        todraw.moveStartPoint(UTranslate(node1Port.first, node1Port.second))

//        todraw.moveEndPoint(UTranslate(node2Port.first, node2Port.second))

        graphic.apply(Position(x, y))

        graphic.draw(todraw!!)
        extremity!!.draw(graphic.apply(Position(extremityStartPoint.getX(), extremityStartPoint.getY())))

        if(labelText != null) {
            labelText!!.draw(graphic.apply(Position(labelTextDimension!!.getX(), labelTextDimension!!.getY())))
        }
        if(startText != null) {
            startText!!.draw(graphic.apply(Position(startTextDimension!!.getX(), startTextDimension!!.getY())))
        }
        if(endText != null) {
            endText!!.draw(graphic.apply(Position(endTextDimension!!.getX(), endTextDimension!!.getY())))
        }
    }

    private fun getDefaultStyleDefinition(stereotype: Stereotype?, diagramType: UmlDiagramType): StyleSignature {
        val result: StyleSignature = StyleSignatureBasic.of(
            SName.root, SName.element, diagramType.getStyleName(),
            SName.arrow
        )
        return result.withTOBECHANGED(stereotype)
    }

    fun appendLink(sb : StringBuilder) {
        sb.append(node1.getUID())
        sb.append("->")
        sb.append(node2.getUID())
        sb.append("[arrowtail=none, arrowhead=none, minlen=1,")
        sb.append("color=\"" + DotUtils.formatColor(color) + "\"")


        if(labelText != null) {
            sb.append(",label=<")
            val textDimension = labelText!!.calculateDimension(stringBounder)
            appendTable(sb, textDimension.width.toInt(), textDimension.height.toInt(), labelTextColor)
            sb.append(">")
        }

        if(startText != null) {
            sb.append(",taillabel=<")
            val textDimension = startText!!.calculateDimension(stringBounder)
            appendTable(sb, textDimension.width.toInt(), textDimension.height.toInt(), startTextColor)
            sb.append(">")
        }

        if(endText != null) {
            sb.append(",headlabel=<")
            val textDimension = endText!!.calculateDimension(stringBounder)
            appendTable(sb, textDimension.width.toInt(), textDimension.height.toInt(), endTextColor)
            sb.append(">")
        }

        sb.append("];\n")
    }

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

    fun setLabelTextDimension(d : Point) {
        this.labelTextDimension = d
    }

    fun setStartTextDimension(d : Point) {
        this.startTextDimension = d
    }

    fun setEndTextDimension(d : Point) {
        this.endTextDimension = d
    }
}