
package org.wse.modelcopilot.util.diagrambase.diagram.notation

import org.wse.modelcopilot.util.diagrambase.diagram.atom.atomicShape.Polygon
import org.wse.modelcopilot.util.diagrambase.diagram.atom.text.AtomicText
import kotlin.math.max

class PackageNotation(packageName : String) : CompositeGraphicalElement() {
    val packageName : AtomicText
    private var header = Polygon()
    private val headerMarginWidth = 4.0
    private val headerMarginHeight = 1.0
    private var body = Polygon()
    private var bodyWidth = 10.0
    private var bodyHeight = 10.0

    init {
        this.packageName = AtomicText(packageName)
        buildNotation()
    }

    fun setBodyWidth(width : Double) {
        this.bodyWidth = width
    }