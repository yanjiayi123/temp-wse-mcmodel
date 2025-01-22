package org.wse.modelcopilot.util.model2diagramgenerator.diagram.atom.shape

class Circle(var half : Double, override var start : Double = 0.0,
             override var extend : Double = 0.0) : Ellipse(half, half) {

}