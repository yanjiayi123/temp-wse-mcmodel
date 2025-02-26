package org.wse.modelcopilot.util.model2diagramgenerator.sysmlv2

import org.wse.modelcopilot.util.model2diagramgenerator.diagram.atom.atomicShape.Circle
import org.wse.modelcopilot.util.model2diagramgenerator.diagram.atom.atomicShape.Rectangle
import org.wse.modelcopilot.util.model2diagramgenerator.diagram.notation.FeatureNotation
import java.io.File

fun main() {
    // 构建节点层次结构
    val root = Node(graphicalElement = PackageNotation("ModelCopilot"))
    root.addChild(Node(graphicalElement = GeneralViewNotation(
        mutableListOf("stereos"), "A", mutableListOf(FeatureNotation("features", mutableListOf("a : A();"))))))
    root.addChild(Node(graphicalElement = GeneralViewNotation(
        mutableListOf("stereos"), "B", mutableListOf(FeatureNotation("features", mutableListOf("b : B();"))))))
    // 生成 SVG 图片
    val outputFile = File("output.svg")
    ImageGenerator().generateSvg(root, outputFile)

    println("SVG 文件已生成: ${outputFile.absolutePath}")
}