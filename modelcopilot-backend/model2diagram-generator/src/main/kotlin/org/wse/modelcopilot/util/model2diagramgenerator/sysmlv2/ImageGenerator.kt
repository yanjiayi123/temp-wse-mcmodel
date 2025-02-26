package org.wse.modelcopilot.util.model2diagramgenerator.sysmlv2

import HierarchicalLayoutEngine
import org.wse.modelcopilot.util.model2diagramgenerator.diagram.Figure
import org.wse.modelcopilot.util.model2diagramgenerator.diagram.atom.geometry.Dimension
import java.io.File
import java.io.FileOutputStream

class ImageGenerator {
    fun generateSvg(root: Node, outputFile: File) {
        val layoutEngine = HierarchicalLayoutEngine()
        layoutEngine.performLayout(root)

        val figure = Figure()
        add2Figure(root, figure, Dimension())

        val os = FileOutputStream(outputFile)
        figure.draw()
        figure.flush(os)
    }

    private fun add2Figure(root: Node, figure: Figure, dimension: Dimension) {
        root.moveDelta(dimension.width, dimension.height)
        figure.addGraphicalElement(root.graphicalElement)
        for(node in root.children) {
            add2Figure(node, figure, root.graphicalElement.dimension)
        }

        for(link in root.links) {
            link.add2Figure(figure, root.graphicalElement.dimension)
        }
    }


}