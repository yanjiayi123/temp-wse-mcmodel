package org.wse.modelcopilot.util.model2diagramgenerator.notation.link

import net.sourceforge.plantuml.decoration.LinkType
import net.sourceforge.plantuml.decoration.Rainbow
import net.sourceforge.plantuml.skin.UmlDiagramType
import net.sourceforge.plantuml.stereo.Stereotype
import net.sourceforge.plantuml.style.*
import org.wse.modelcopilot.util.model2diagramgenerator.Drawable
import org.wse.modelcopilot.util.model2diagramgenerator.atom.Curve
import org.wse.modelcopilot.util.model2diagramgenerator.change.BackColor
import org.wse.modelcopilot.util.model2diagramgenerator.change.OColor
import org.wse.modelcopilot.util.model2diagramgenerator.change.Position
import org.wse.modelcopilot.util.model2diagramgenerator.diagram.ColorCounter
import org.wse.modelcopilot.util.model2diagramgenerator.draw.Graphic
import org.wse.modelcopilot.util.model2diagramgenerator.enum.ExtremityType
import org.wse.modelcopilot.util.model2diagramgenerator.geometry.CubicCurve
import org.wse.modelcopilot.util.model2diagramgenerator.geometry.Point
import org.wse.modelcopilot.util.model2diagramgenerator.notation.Node
import org.wse.modelcopilot.util.model2diagramgenerator.utils.DotUtils
import java.awt.Color
import java.lang.Math.PI
import java.lang.Math.atan2

class Link (node1 : Node, node2 : Node,
            node1Port : Point, node2Port:Point,
            ang : Double?, extremityType: ExtremityType): Drawable {
    private var dx : Double
    private var dy : Double

    private var curve : Curve? = null

    private var node1 : Node
    private var node2 : Node

    private var extremity : Extremity

    var node1Port : Point
    var node2Port : Point

    private val color : Int

    init {
        this.dx = 0.0
        this.dy = 0.0

        this.node1 = node1
        this.node2 = node2

        this.node1Port = node1Port
        this.node2Port = node2Port

        this.color = ColorCounter.get()

        var angle = ang
        if(angle == null) {
            angle = calculateAngleInPi(node1Port.getX(), node1Port.getY(), node2Port.getX(), node2Port.getY())
        }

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

    fun setCurve(p0 : Point, p1 : Point, p2 : Point, p3 : Point) {
        curve = Curve(arrayListOf(CubicCurve(p0,p1,p2,p3)))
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
        extremity.draw(graphic.apply(Position(node1Port.getX(), node1Port.getY())))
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
        sb.append("];\n")
    }
}