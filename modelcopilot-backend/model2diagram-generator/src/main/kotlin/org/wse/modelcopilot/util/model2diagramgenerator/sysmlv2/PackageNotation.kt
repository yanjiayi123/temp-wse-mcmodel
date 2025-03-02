package org.wse.modelcopilot.util.model2diagramgenerator.diagram.notation

import org.wse.modelcopilot.util.diagrambase.diagram.atom.atomicShape.Polygon
import org.wse.modelcopilot.util.diagrambase.diagram.atom.text.AtomicText
import org.wse.modelcopilot.util.diagrambase.diagram.notation.CompositeGraphicalElement

class PackageNotation(packageNameString : String) : CompositeGraphicalElement() {
    val packageName : AtomicText
    var headerBorder = Polygon()
    var bodyBorder = Polygon()

    val innerDiagram = InnerDiagram()

    val headerMarginWidth = 4.0
    val headerMarginHeight = 1.0

    init {
        this.packageName = AtomicText(packageNameString)
    }


}