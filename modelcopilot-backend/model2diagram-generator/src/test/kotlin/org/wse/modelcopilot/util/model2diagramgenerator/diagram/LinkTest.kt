package org.wse.modelcopilot.util.model2diagramgenerator.diagram

import org.junit.Test
import org.wse.modelcopilot.util.model2diagramgenerator.diagram.atom.geometry.MCPoint
import org.wse.modelcopilot.util.model2diagramgenerator.diagram.atom.line.Line
import org.wse.modelcopilot.util.model2diagramgenerator.sysmlv2.Link
import org.wse.modelcopilot.util.model2diagramgenerator.diagram.notation.link.extremity.*

class LinkTest {
    @Test
    fun test() {
        val filePath = "extremity.svg"
        val figure = Figure()

        val line = Line(MCPoint(50.0, 0.0))

        figure.draw()

        TestUtil.run(filePath, figure)
        TestUtil.assert(filePath)
    }
}