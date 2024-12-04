package org.wse.modelcopilot.util.model2diagramgenerator.notation.link

import net.sourceforge.plantuml.decoration.Rainbow
import net.sourceforge.plantuml.klimt.UStroke
import net.sourceforge.plantuml.klimt.UTranslate
import net.sourceforge.plantuml.klimt.color.HColors
import net.sourceforge.plantuml.klimt.geom.MagneticBorder
import net.sourceforge.plantuml.klimt.geom.XPoint2D
import net.sourceforge.plantuml.klimt.shape.DotPath
import net.sourceforge.plantuml.skin.UmlDiagramType
import net.sourceforge.plantuml.stereo.Stereotype
import net.sourceforge.plantuml.style.*
import org.wse.modelcopilot.util.model2diagramgenerator.Drawable
import org.wse.modelcopilot.util.model2diagramgenerator.atom.OurDotPath
import org.wse.modelcopilot.util.model2diagramgenerator.draw.Graphic
import org.wse.modelcopilot.util.model2diagramgenerator.notation.Node
import java.lang.Math.PI
import java.lang.Math.atan2
import java.util.*

class Link (node1 : Node, node2 : Node, extremityType : String): Drawable {
    private var dx : Double
    private var dy : Double

    private var dotPath : OurDotPath

    private var node1 : Node
    private var node2 : Node

    private var extremity : Extremity

    init {
        this.dx = 0.0
        this.dy = 0.0

        this.node1 = node1
        this.node2 = node2

        // TODO
        var node1Port = Pair(10.0, 10.0)
        var node2Port = Pair(20.0, 20.0)

        dotPath = OurDotPath(node1Port, node2Port)

        var angle = calculateAngleInPi(node1Port.first, node1Port.second, node2Port.first, node2Port.second)

        extremity = when(extremityType) {
            "contain" -> ContainExtremity(true, XPoint2D(12.0, 12.0), angle)
            else -> ContainExtremity(true, XPoint2D(12.0, 12.0), angle)
        }
    }

    fun calculateAngleInPi(x1: Double, y1: Double, x2: Double, y2: Double): Double {
        val deltaX = x2 - x1
        val deltaY = y2 - y1
        val angleInRadians = atan2(deltaY, deltaX) // atan2 计算角度（弧度）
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

        graphic = graphic.apply(HColors.none().bg()).apply(color)
        var stroke = UStroke(0.0, 0.0, 1.0)
        graphic = graphic.apply(stroke)

        val todraw = dotPath

        var magneticForce1 = UTranslate.none()
        val magneticBorder1: MagneticBorder = node1.getMagneticBorder()
        magneticForce1 = magneticBorder1.getForceAt(graphic.getStringBounder(), todraw.getStartPoint().move(dx, dy))
        todraw.moveStartPoint(magneticForce1)

        var magneticForce2 = UTranslate.none()
        val magneticBorder2: MagneticBorder = node2.getMagneticBorder()
        magneticForce2 = magneticBorder2.getForceAt(graphic.getStringBounder(), todraw.getEndPoint().move(dx, dy))
        todraw.moveEndPoint(magneticForce2)

        graphic.apply(UTranslate(x, y))

        graphic.drawShape(todraw)
        extremity.draw(graphic.apply(magneticForce1))
    }

    private fun getDefaultStyleDefinition(stereotype: Stereotype?, diagramType: UmlDiagramType): StyleSignature {
        val result: StyleSignature = StyleSignatureBasic.of(
            SName.root, SName.element, diagramType.getStyleName(),
            SName.arrow
        )
        return result.withTOBECHANGED(stereotype)
    }
}