package org.wse.modelcopilot.util.model2diagramgenerator.diagram.config

import net.sourceforge.plantuml.FileFormat
import net.sourceforge.plantuml.klimt.color.HColors

class SVGConfig {
    companion object {
        val fileFormat = FileFormat.SVG
        val withMetadata = false
        val scaleFactor = 1.0
        val backColor = HColors.WHITE
        val hoverPathColorRGB = null
    }
}
