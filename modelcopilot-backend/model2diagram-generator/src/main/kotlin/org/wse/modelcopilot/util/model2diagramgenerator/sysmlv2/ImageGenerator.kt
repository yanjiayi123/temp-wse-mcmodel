package org.wse.modelcopilot.util.model2diagramgenerator.sysmlv2

import HierarchicalLayoutEngine
import org.wse.modelcopilot.util.diagrambase.diagram.GraphicalElement
import org.wse.modelcopilot.util.model2diagramgenerator.diagram.Figure
import org.wse.modelcopilot.util.diagrambase.diagram.atom.geometry.MCPoint
import org.wse.modelcopilot.util.diagrambase.diagram.notation.CompositeGraphicalElement
import java.io.File
import java.io.FileOutputStream

/**
 * Generates SVG diagrams by arranging composite graphical elements using a hierarchical layout.
 *
 * This class coordinates layout calculation and rendering to produce final SVG output files.
 */
class ImageGenerator {
    /**
     * Generates an SVG diagram from a composite graphical element hierarchy.
     *
     * @param root The root composite graphical element containing the diagram structure
     * @param outputFile The target file where the SVG output will be written
     */
    fun generateSvg(root: CompositeGraphicalElement, outputFile: File) {
        // Calculate element positions using hierarchical layout
        val layoutEngine = HierarchicalLayoutEngine()
        layoutEngine.performLayout(root)

        // Create drawing context and configure output
        val figure = Figure(maxDimension = root.dimension)
        root.startingPoint = MCPoint(2.0, 2.0)
        figure.addGraphicalElement(root)

        // Render and write to file
        val os = FileOutputStream(outputFile)
        figure.draw()
        figure.flush(os)
    }
}