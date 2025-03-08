package org.wse.modelcopilot.util.model2diagramgenerator.diagram.notation.link.extremity

import org.junit.Test
import org.wse.modelcopilot.util.model2diagramgenerator.diagram.Figure
import org.wse.modelcopilot.util.model2diagramgenerator.diagram.TestUtil
import org.wse.modelcopilot.util.diagrambase.diagram.atom.geometry.MCPoint
import org.wse.modelcopilot.util.diagrambase.diagram.atom.line.Line


class LinkTest {
    @Test
    fun test() {
        val filePath = "extremity.svg"
        val figure = Figure()

        val line = Line(MCPoint(50.0, 0.0))

//        val diamondExtremity = DiamondExtremity(0.0)
//        val link1 = Link(line, diamondExtremity)
//        link1.startingPoint = MCPoint(10.0,10.0)
//        figure.addGraphicalElement(link1)
//
//        val defExtremity = TriangleWithTwoPointsExtremity(0.0)
//        val link2 = Link(line, defExtremity)
//        link2.startingPoint = MCPoint(10.0,30.0)
//        figure.addGraphicalElement(link2)
//
//        val triangleExtremity = TriangleExtremity(0.0)
//        val link3 = Link(line, triangleExtremity)
//        link3.startingPoint = MCPoint(10.0,50.0)
//        figure.addGraphicalElement(link3)
//
//        val ownedExtremity = CircleWithCrossExtremity(0.0)
//        val link4 = Link(line, ownedExtremity)
//        link4.startingPoint = MCPoint(10.0,70.0)
//        figure.addGraphicalElement(link4)
//
//        val reDefExtremity = TriangleWithLineExtremity(0.0)
//        val link5 = Link(line, reDefExtremity)
//        link5.startingPoint = MCPoint(20.0,90.0)
//        figure.addGraphicalElement(link5)

        figure.draw()

        TestUtil.run(filePath, figure)
        TestUtil.verifyFileExists(filePath)
    }
}