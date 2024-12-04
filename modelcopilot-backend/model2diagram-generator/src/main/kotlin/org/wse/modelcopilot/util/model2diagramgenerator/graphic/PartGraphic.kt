package org.wse.modelcopilot.util.model2diagramgenerator.graphic

import org.wse.modelcopilot.util.model2diagramgenerator.Drawable
import org.wse.modelcopilot.util.model2diagramgenerator.draw.Graphic
import org.wse.modelcopilot.util.model2diagramgenerator.notation.link.Link
import org.wse.modelcopilot.util.model2diagramgenerator.notation.part.Part
import org.wse.modelcopilot.util.model2diagramgenerator.notation.part.PartDef

class PartGraphic : Drawable {
    var partDefList : List<PartDef>
    var partList : List<Part>
    var linkList : List<Link>

    init {
        partDefList = ArrayList()
        partList = ArrayList()
        linkList = ArrayList()
    }

    override fun draw(graphic: Graphic) {
        TODO("Not yet implemented")
    }
}