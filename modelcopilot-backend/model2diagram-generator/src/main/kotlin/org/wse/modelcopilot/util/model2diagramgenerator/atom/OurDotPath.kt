package org.wse.modelcopilot.util.model2diagramgenerator.atom

import net.sourceforge.plantuml.klimt.UShape
import net.sourceforge.plantuml.klimt.geom.XCubicCurve2D
import net.sourceforge.plantuml.klimt.shape.DotPath

class OurDotPath(cubicList : List<XCubicCurve2D>): Shape {
    var dotPath : DotPath

    init {
        dotPath = DotPath.fromBeziers(cubicList)
    }

    override fun getShape(): UShape {
        return dotPath
    }
}