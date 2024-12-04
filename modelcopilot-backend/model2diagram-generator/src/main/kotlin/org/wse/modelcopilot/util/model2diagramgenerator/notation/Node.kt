package org.wse.modelcopilot.util.model2diagramgenerator.notation

import net.sourceforge.plantuml.klimt.geom.MagneticBorder
import net.sourceforge.plantuml.klimt.geom.MagneticBorderNone
import org.wse.modelcopilot.util.model2diagramgenerator.Drawable
import org.wse.modelcopilot.util.model2diagramgenerator.withDimension

class Node(image : withDimension) {
    private var minX : Double = 0.0
    private var minY : Double = 0.0

    private var image : withDimension

    init {
        this.image = image
    }

    fun getMagneticBorder(): MagneticBorder {
        return MagneticBorder { stringBounder, position ->
            val orig: MagneticBorder = MagneticBorderNone()
            orig.getForceAt(stringBounder, position.move(-minX, -minY))
        }
    }
}