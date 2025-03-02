package org.wse.modelcopilot.util.model2diagramgenerator.diagram.notation

import org.wse.modelcopilot.util.model2diagramgenerator.diagram.atom.atomicShape.Polygon
import org.wse.modelcopilot.util.model2diagramgenerator.diagram.atom.text.AtomicText
import kotlin.math.max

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