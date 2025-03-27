package org.wse.modelcopilot.util.model2diagramgenerator.diagram

import org.junit.Test
import org.wse.modelcopilot.util.diagrambase.diagram.atom.geometry.MCPoint
import org.wse.modelcopilot.util.model2diagramgenerator.sysmlv2.GeneralViewNotation

class GeneralViewNotationTest {
    @Test
    fun test() {
        val filePath = "nativeTest.svg"
        val figure = Figure()

        val generalViewNotationTest = GeneralViewNotation(mutableListOf("Part"), "model:Model")
        generalViewNotationTest.addFeatures("attributes", mutableListOf(Pair("A", "attr:A")))
        generalViewNotationTest.startingPoint = MCPoint(100.0,100.0)
        figure.addGraphicalElement(generalViewNotationTest)

        figure.draw()


        TestUtil.run(filePath, figure)
        TestUtil.verifyFileExists(filePath)
    }
}