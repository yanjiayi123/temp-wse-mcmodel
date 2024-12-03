package org.wse.modelcopilot.util.model2diagramgenerator.atom

import net.sourceforge.plantuml.klimt.UShape

interface Shape : UShape {

    fun getShape() : UShape
}