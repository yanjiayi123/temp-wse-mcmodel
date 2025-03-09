package org.wse.modelcopilot.util.model2diagramgenerator.sysmlv2

import org.wse.modelcopilot.metamodel.generated.kerml.elements.Element
import org.wse.modelcopilot.util.text2modelparser.sysmlv2.SysMLV2CodeParser
import java.io.*
import java.nio.file.Files
import java.nio.file.Paths
import java.security.SecureRandom
import java.util.*

/**
 * The `Instance2Diagram` class is responsible for converting SysML v2 model text
 * into a graphical representation and saving it as an SVG image.
 */
class Instance2Diagram {
    companion object {
        private const val DIAGRAMS_OUTPUT_PATH = "target/pic"

        fun transFromInstance(instance : Element,prefix : String) : MutableList<ImageMessage>{
            val packageNotationList = InstanceParse.parseInstance(instance)
            val result : MutableList<ImageMessage> = mutableListOf()
            for(packageNotation in packageNotationList){
                val imageMessage = ImageMessage()
                val filePath = prefix + packageNotation.first + ".svg"
                val resourcePath = Paths.get("${DIAGRAMS_OUTPUT_PATH}/$filePath")
                // 创建文件
                if (!Files.exists(resourcePath)) {
                    Files.createFile(resourcePath)
                    println("File created at: $resourcePath")
                }
                ImageGenerator().generateSvg(packageNotation.second,resourcePath.toFile())
                imageMessage.imageData = svg2Base64(resourcePath.toString())
                imageMessage.imageFilePath = prefix
                imageMessage.imageStruPath = packageNotation.first
                result.add(imageMessage)
            }
            return result
        }

        /**
         * svg转换成Base64字符串
         */
        private fun svg2Base64(svgFilePath: String): String {
            val inputStream = FileInputStream(svgFilePath)
            val byteArray = inputStream.readBytes()
            inputStream.close()
            return Base64.getEncoder().encodeToString(byteArray)
        }
    }
}