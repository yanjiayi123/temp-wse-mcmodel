package org.wse.modelcopilot.util.model2diagramgenerator.config

/**
 * Set the output path and automatic layout
 */

object Config {
    private const val outputPath: String = "modelcopilot-backend/model2diagram-generator/src/main/kotlin/org/wse/modelcopilot/util/model2diagramgenerator/pic/test.svg"
//    private const val graphicEnv: String = "D:\\Graphviz\\bin\\dot.exe"
//    private const val graphicEnv: String ="/opt/homebrew/Cellar/graphviz/12.2.0/bin/dot"
    private const val graphicEnv: String ="C:\\Users\\86135\\AppData\\Local\\Temp\\_graphviz\\dot.exe"//getenvGraphvizDot()

    fun getOutputPath(): String {
        return outputPath
    }

    fun getGraphicEnv(): String {
        return graphicEnv
    }
}