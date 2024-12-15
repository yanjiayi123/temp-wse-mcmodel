package org.wse.modelcopilot.util.model2diagramgenerator.notation.link

import org.wse.modelcopilot.util.model2diagramgenerator.atom.Ellipse
import org.wse.modelcopilot.util.model2diagramgenerator.change.BackColor
import org.wse.modelcopilot.util.model2diagramgenerator.change.Position
import org.wse.modelcopilot.util.model2diagramgenerator.draw.Graphic
import kotlin.math.PI

class UnownedExtremity(fill : Boolean, angle : Double): Extremity {
    private var ellipse : Ellipse
    private val fill: Boolean
    private val dia = 10.0
    private val angle : Double

    init {
        this.fill = fill
        this.angle = angle
        ellipse = Ellipse(dia,dia,false)
    }

    override fun draw(graphic: Graphic) {
        var point = ellipse.rotate(PI - angle)
        var graphic = graphic.apply(Position(point.getX(), -point.getY()))
        graphic = if (fill) graphic.apply(graphic.getColor().back()) else graphic.apply(BackColor.WHITE())
        graphic.draw(ellipse)
    }
}