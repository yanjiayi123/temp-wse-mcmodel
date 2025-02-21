package org.wse.modelcopilot.util.model2diagramgenerator.diagram.notation.link.extremity

import org.junit.Test
import org.wse.modelcopilot.util.model2diagramgenerator.diagram.Figure
import org.wse.modelcopilot.util.model2diagramgenerator.diagram.TestUtil
import org.wse.modelcopilot.util.model2diagramgenerator.diagram.atom.geometry.MCPoint

class ExtremityTest {
    @Test
    fun test() {
        val filePath = "diamondExtremity.svg"
        val diamondExtremity = DiamondExtremity(0.0)
        diamondExtremity.startingPoint = MCPoint(10.0,10.0)
        val figure = Figure()
        figure.addGraphicalElement(diamondExtremity)
        figure.draw()

        TestUtil.run(filePath, figure)
        TestUtil.assert(filePath)
    }
}