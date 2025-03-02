package org.wse.modelcopilot.util.model2diagramgenerator.sysmlv2

import org.wse.modelcopilot.util.diagrambase.diagram.enum.ExtremityType
import org.wse.modelcopilot.util.diagrambase.diagram.notation.FeatureNotation
import org.wse.modelcopilot.util.diagrambase.diagram.notation.link.Link
import org.wse.modelcopilot.util.model2diagramgenerator.diagram.notation.InnerDiagram
import org.wse.modelcopilot.util.model2diagramgenerator.diagram.notation.PackageNotation
import java.io.File

fun main() {
    // 构建节点层次结构
    val a = GeneralViewNotation(mutableListOf("stereos"),
        "A", mutableListOf(FeatureNotation("features", mutableListOf("a : A();"))))
    val b = GeneralViewNotation(mutableListOf("stereos"),
        "B", mutableListOf(FeatureNotation("features", mutableListOf("b : B();"))))
    val c = GeneralViewNotation(mutableListOf("stereos"),
        "C", mutableListOf(FeatureNotation("features", mutableListOf("c : C();"))))

    val l1 = Link(a, b, ExtremityType.COMPOSITE)
    val l2 = Link(a,c, ExtremityType.OWNED)

    val innerDiagram = InnerDiagram()
    innerDiagram.elements.add(a)
    innerDiagram.elements.add(b)
    innerDiagram.elements.add(c)
    innerDiagram.elements.add(l1)
    innerDiagram.elements.add(l2)

    val  packageNotation = PackageNotation("ModelCopilot")
    packageNotation.setInnerDiagram(innerDiagram)

    // 生成 SVG 图片
    val outputFile = File("output.svg")
    ImageGenerator().generateSvg(packageNotation, outputFile)

    println("SVG 文件已生成: ${outputFile.absolutePath}")
}