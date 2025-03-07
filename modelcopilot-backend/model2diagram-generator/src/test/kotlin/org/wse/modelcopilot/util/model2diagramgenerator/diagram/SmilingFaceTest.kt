package org.wse.modelcopilot.util.model2diagramgenerator.diagram

import org.junit.Test
import org.wse.modelcopilot.util.model2diagramgenerator.smile.SmilingFace

class SmilingFaceTest {
    @Test
    fun test() {
        val filePath = "smilingFace.svg"
        val smilingFace = SmilingFace()
        val figure = Figure()
        figure.addGraphicalElement(smilingFace)
        figure.draw()


        TestUtil.run(filePath, figure)
        TestUtil.verifyFileExists(filePath)
    }
}