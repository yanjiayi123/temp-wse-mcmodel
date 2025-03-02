package org.wse.modelcopilot.util.model2diagramgenerator.sysmlv2

import HierarchicalLayoutEngine
import org.wse.modelcopilot.util.diagrambase.diagram.GraphicalElement
import org.wse.modelcopilot.util.model2diagramgenerator.diagram.Figure
import org.wse.modelcopilot.util.diagrambase.diagram.atom.geometry.Dimension
import org.wse.modelcopilot.util.diagrambase.diagram.atom.geometry.MCPoint
import org.wse.modelcopilot.util.diagrambase.diagram.notation.CompositeGraphicalElement
import java.io.File
import java.io.FileOutputStream

class ImageGenerator {
    fun generateSvg(root: CompositeGraphicalElement, outputFile: File) {
        val layoutEngine = HierarchicalLayoutEngine()
        layoutEngine.performLayout(root)

        val figure = Figure()
        root.startingPoint = MCPoint(10.0, 10.0)
        figure.addGraphicalElement(root)

        val os = FileOutputStream(outputFile)
        figure.draw()
        figure.flush(os)
    }

}