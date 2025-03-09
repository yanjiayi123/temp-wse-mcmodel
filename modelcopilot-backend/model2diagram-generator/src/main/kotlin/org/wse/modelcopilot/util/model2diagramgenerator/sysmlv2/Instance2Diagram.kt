package org.wse.modelcopilot.util.model2diagramgenerator.sysmlv2

import org.wse.modelcopilot.metamodel.generated.kerml.elements.Element
import java.io.*
import java.nio.file.Files
import java.nio.file.Paths
import java.util.*

/**
 * The `Instance2Diagram` class is responsible for converting SysML v2 model text
 * into a graphical representation and saving it as an SVG image.
 */
class Instance2Diagram {
    companion object {
        private const val DIAGRAMS_OUTPUT_PATH = "target/pic"

        fun transFromInstance(instance: Element, prefix: String): MutableList<ImageMessage> {
            val targetDir = File(DIAGRAMS_OUTPUT_PATH)
            val result: MutableList<ImageMessage> = mutableListOf()

            try {
                targetDir.mkdirs() // 创建输出目录，如果不存在
                val packageNotationList = InstanceParse.parseInstance(instance)

                for (packageNotation in packageNotationList) {
                    val imageMessage = ImageMessage()
                    val filePath = "$prefix${packageNotation.first}.svg"
                    val resourcePath = Paths.get("${DIAGRAMS_OUTPUT_PATH}/$filePath")

                    try {
                        // 确保目录存在，如果目录不存在则递归创建
                        val parentDir = resourcePath.parent
                        if (parentDir != null && !Files.exists(parentDir)) {
                            Files.createDirectories(parentDir) // 创建所有缺失的父目录
                            println("Directories created at: $parentDir")
                        }
                        // 创建文件
                        if (!Files.exists(resourcePath)) {
                            Files.createFile(resourcePath)
                            println("File created at: $resourcePath")
                        }

                        try {
                            // 生成 SVG 图像
                            ImageGenerator().generateSvg(packageNotation.second, resourcePath.toFile())
                        } catch (e: Exception) {
                            println("Error generating SVG for ${packageNotation.first}: ${e.message}")
                            continue // 跳过当前图像生成
                        }

                        try {
                            // 将 SVG 转换为 base64 字符串
                            imageMessage.imageData = svg2Base64(resourcePath.toString())
                        } catch (e: Exception) {
                            println("Error converting SVG to base64 for ${packageNotation.first}: ${e.message}")
                            continue // 跳过当前图像处理
                        }

                        imageMessage.imageFilePath = prefix
                        imageMessage.imageStruPath = packageNotation.first
                        result.add(imageMessage)

                    } catch (e: Exception) {
                        println("Error processing packageNotation ${packageNotation.first}: ${e.message}")
                        continue // 跳过当前文件的处理，继续下一个 packageNotation
                    }
                }
            } catch (e: Exception) {
                println("Error parsing instance or processing diagram: ${e.message}")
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
//        @JvmStatic
//        fun main(args: Array<String>){
//
//            val sysmlText = "package ModelCopilot{\n" +
//                    "    part def A {\n" +
//                    "        part def b{\n" +
//                    "            attribute A;\n" +
//                    "        }\n" +
//                    "        part def c;\n" +
//                    "    }\n" +
//                    "}"
//            try {
//                val sysMLV2CodeParser = SysMLV2CodeParser()
//                val instance = sysMLV2CodeParser.parse(sysmlText) ?: return
//                val result = Instance2Diagram.transFromInstance(instance,"apiTest")
//                println()
//            } catch (e: IOException) {
//                throw e
//            }
//        }
    }
}