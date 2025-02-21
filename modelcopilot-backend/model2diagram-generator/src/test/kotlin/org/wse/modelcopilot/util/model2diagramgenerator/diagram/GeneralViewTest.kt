package org.wse.modelcopilot.util.model2diagramgenerator.diagram

import org.junit.Test
import org.wse.modelcopilot.util.model2diagramgenerator.diagram.atom.geometry.MCPoint
import org.wse.modelcopilot.util.model2diagramgenerator.diagram.notation.FeatureNotation
import org.wse.modelcopilot.util.model2diagramgenerator.sysmlv2.GeneralViewNotation

class GeneralViewTest {
    @Test
    fun test() {
        val filePath = "nativeTest.svg"
//        val stereoList: MutableList<String> = mutableListOf("aaaaaaaaaaaaa", "bana", "cccccc")
//        val headerNotation = HeaderNotation(stereoList,"test")
//        headerNotation.setPosition()
        val figure = Figure()
//        figure.addGraphicalElement(headerNotation)

        val generalViewNotationTest = GeneralViewNotation(mutableListOf("Part"),"model:Model", mutableListOf(
            FeatureNotation("attributes", mutableListOf("attr:A","attribute:B"))
        ))
        generalViewNotationTest.startingPoint = MCPoint(100.0,100.0)
        figure.addGraphicalElement(generalViewNotationTest)

        figure.draw()


        TestUtil.run(filePath, figure)
        TestUtil.assert(filePath)
    }
}