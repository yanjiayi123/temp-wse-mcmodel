package org.wse.modelcopilot.util.model2diagramgenerator.sysmlv2

import org.wse.modelcopilot.metamodel.generated.kerml.elements.Element
import org.wse.modelcopilot.util.diagrambase.diagram.ColorCounter
import org.wse.modelcopilot.util.diagrambase.diagram.notation.CompositeGraphicalElement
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

        /**
         * Converts an instance of SysML model to a list of `ImageMessage` objects containing
         * the SVG images and their base64 encoded data.
         *
         * @param instance The SysML model instance to be converted.
         * @param prefix The prefix to be used for the file names.
         * @return A list of `ImageMessage` objects containing the generated image data and file paths.
         */
        fun transFromInstance(instance: Element, prefix: String): MutableList<ImageMessage> {
            val targetDir = File(DIAGRAMS_OUTPUT_PATH)
            val result: MutableList<ImageMessage> = mutableListOf()

            // reset graphicalElement ID
            ColorCounter.reset()

            try {
                targetDir.mkdirs()
                val graphicalElementList = InstanceParse.parseRoot(instance)

                for (graphicalElementPair in graphicalElementList) {
                    val imageMessage = ImageMessage()
                    val filePath = "$prefix${graphicalElementPair.first}.svg"
                    val resourcePath = Paths.get("${DIAGRAMS_OUTPUT_PATH}/$filePath")

                    try {
                        val parentDir = resourcePath.parent
                        if (parentDir != null && !Files.exists(parentDir)) {
                            Files.createDirectories(parentDir)
                        }
                        if (!Files.exists(resourcePath)) {
                            Files.createFile(resourcePath)
                        }

                        try {
                            // Generate SVG
                            ImageGenerator().generateSvg(graphicalElementPair.second as CompositeGraphicalElement, resourcePath.toFile())
                        } catch (e: Exception) {
                            imageMessage.errorMessage = "SVG generation failed for ${graphicalElementPair.first}: ${e.message}"
                            result.add(imageMessage)
                            continue
                        }

                        try {
                            imageMessage.imageData = svg2Base64(resourcePath.toString())
                        } catch (e: Exception) {
                            imageMessage.errorMessage = "Base64 encoding failed for ${graphicalElementPair.first}: ${e.message}"
                            result.add(imageMessage)
                            continue
                        }

                        imageMessage.imageFilePath = prefix
                        imageMessage.imageStruPath = graphicalElementPair.first
                        result.add(imageMessage)

                    } catch (e: Exception) {
                        val failedMsg = ImageMessage()
                        failedMsg.imageStruPath = graphicalElementPair.first
                        failedMsg.errorMessage = "File processing error for ${graphicalElementPair.first}: ${e.message}"
                        result.add(failedMsg)
                        continue
                    }
                }

            } catch (e: Exception) {
                val errorMsg = ImageMessage()
                errorMsg.errorMessage = "Parsing error: ${e.message}"
                result.add(errorMsg)
            }

            return result
        }

        /**
         * Converts an SVG file to a Base64 encoded string.
         *
         * @param svgFilePath The path to the SVG file.
         * @return A Base64 encoded string representing the SVG file's contents.
         */
        private fun svg2Base64(svgFilePath: String): String {
            val inputStream = FileInputStream(svgFilePath)
            val byteArray = inputStream.readBytes()
            inputStream.close()
            return Base64.getEncoder().encodeToString(byteArray)
        }
    }
}