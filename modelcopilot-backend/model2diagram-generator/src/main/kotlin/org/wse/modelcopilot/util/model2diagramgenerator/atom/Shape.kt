package org.wse.modelcopilot.util.model2diagramgenerator.atom

abstract class Shape : GraphicalElement() {
    data class Style(private var color : MCColor, private var backColor: MCColor){
        //todo: val border
        fun getMCColor() : MCColor {
            return color
        }
        fun getBackColor() : MCColor {
            return backColor
        }
        fun setBackColor(color: MCColor) {
            this.backColor = color
        }
        fun setColor(color: MCColor) {
            this.color = color
        }
    }
    data class Dimension(private var height : Double,private var width : Double, private var rotateDegree : Double) {
        fun getHeight() : Double{
            return height
        }
        fun getWidth() : Double{
            return width
        }
        fun getRotateDegree() : Double{
            return rotateDegree
        }
        fun setRotateDegree(degree : Double) {
            this.rotateDegree = degree
        }
        fun setHeight(height : Double){
            this.height = height
        }
        fun setWidth(width: Double){
            this.width = width
        }
    }
    abstract fun getStyle() : Style?
    abstract fun setStyle(style : Style)
    abstract fun setDimension(dimension : Dimension)
    abstract fun getDimension() : Dimension?
}