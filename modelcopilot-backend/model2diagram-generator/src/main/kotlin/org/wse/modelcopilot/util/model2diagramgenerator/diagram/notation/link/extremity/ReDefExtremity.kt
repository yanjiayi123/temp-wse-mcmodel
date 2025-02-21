package org.wse.modelcopilot.util.model2diagramgenerator.diagram.notation.link.extremity

import org.wse.modelcopilot.util.model2diagramgenerator.diagram.atom.atomicShape.Polygon
import org.wse.modelcopilot.util.model2diagramgenerator.diagram.atom.geometry.MCPoint
import java.awt.geom.AffineTransform


class ReDefExtremity(angle : Double) : Extremity(angle) {
    private var polygon = Polygon()
    private var linePoints = ArrayList<MCPoint>()
    private val xWing = 12.0
    private val yAperture = 5.0

    init {
        val angle = manageRound()

        polygon.addPoint(0.0, yAperture)
        polygon.addPoint(0.0, -yAperture)
        polygon.addPoint(xWing, 0.0)
        polygon.addPoint(0.0, yAperture)
        polygon.rotate(Math.PI - angle)

        linePoints.add(MCPoint(-3.0, yAperture))
        linePoints.add(MCPoint(-3.0, -yAperture))
        val rotate = AffineTransform.getRotateInstance(Math.PI - angle)
        for (i in linePoints.indices) linePoints[i] = linePoints[i].transform(rotate)

        val line = Polygon()
        line.addPoint(linePoints[0])
        line.addPoint(linePoints[1])

        elements.add(polygon)
        elements.add(line)
    }
}
