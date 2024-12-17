package org.wse.modelcopilot.util.model2diagramgenerator

import org.wse.modelcopilot.util.model2diagramgenerator.enum.ShapeType

interface EntityImage : WithDimension {
    fun getShapeType() : ShapeType
}