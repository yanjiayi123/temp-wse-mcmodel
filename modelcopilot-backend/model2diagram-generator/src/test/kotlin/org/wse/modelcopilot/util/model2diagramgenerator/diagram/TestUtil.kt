package org.wse.modelcopilot.util.model2diagramgenerator.diagram

import junit.framework.Assert.assertTrue
import org.wse.modelcopilot.util.diagrambase.diagram.GraphicalElement
import org.wse.modelcopilot.util.diagrambase.diagram.notation.CompositeGraphicalElement
import org.wse.modelcopilot.util.model2diagramgenerator.sysmlv2.ImageGenerator
import org.wse.modelcopilot.util.model2diagramgenerator.sysmlv2.ImageMessage
import org.wse.modelcopilot.util.model2diagramgenerator.sysmlv2.Instance2Diagram
import org.wse.modelcopilot.util.model2diagramgenerator.sysmlv2.InstanceParse
import org.wse.modelcopilot.util.text2modelparser.base.ModelCodeParser
import org.wse.modelcopilot.util.text2modelparser.base.ParseUtil
import org.wse.modelcopilot.util.text2modelparser.base.Scope
import org.wse.modelcopilot.util.text2modelparser.sysmlv2.SysMLV2File
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.nio.file.Files
import java.nio.file.Paths

/**
 * Utility class for handling diagram-related operations, such as generating diagrams
 * from SysMLv2 models and verifying file existence.
 */
class TestUtil {
    companion object {
        private const val DIAGRAMS_OUTPUT_PATH = "target/pic"

        /**
         * Saves a given figure as a file in the designated output directory.
         *
         * @param filePath The file name where the figure should be saved.
         * @param figure The figure to be saved.
         */
        fun run(filePath : String, figure: Figure) {
            val targetDir = File(DIAGRAMS_OUTPUT_PATH)
            targetDir.mkdirs()


            try {
                val resourcePath = Paths.get("$DIAGRAMS_OUTPUT_PATH/$filePath")

                // 创建文件
                if (!Files.exists(resourcePath)) {
                    Files.createFile(resourcePath)
                    println("File created at: $filePath")
                }

                val os = FileOutputStream(resourcePath.toFile())
                figure.flush(os)
            } catch (e: IOException) {
                throw e
            }
        }

        /**
         * Parses a SysMLv2 model from a given file path, generates diagrams, and saves them as SVG files.
         *
         * @param path The path to the SysMLv2 model file.
         * @param prefix A prefix to be added to the generated diagram file names.
         */
        fun transTest(path : String, prefix : String) : MutableList<Pair<String, GraphicalElement>>{
            //READ FILE
            val resource = TestUtil::class.java.classLoader.getResource(path)
            val sysmlText : String
            if (resource != null) {
                try {
                    val file = Paths.get(resource.toURI())
                    sysmlText = Files.readString(file)
                } catch (e: Exception) {
                    throw e
                }
            } else {
                val relativePath = Paths.get("../text2model-parser/src/test/resources/SysMLv2/AST2model/$path")
                if (Files.exists(relativePath)) {
                    sysmlText = Files.readString(relativePath)
                } else {
                    throw IllegalArgumentException("Resource not found: $path")
                }
            }

            val targetDir = File(DIAGRAMS_OUTPUT_PATH)
            targetDir.mkdirs()
            try {
                val codeFile = SysMLV2File(sysmlText, path.split("/").last())
                val sysMLV2CodeParser = ModelCodeParser()
                val scope = Scope()
                ParseUtil.parseLibrary(scope)
                val instance = sysMLV2CodeParser.resolveSingleFile(codeFile, mutableListOf(),scope) ?: return mutableListOf()
                val graphicalElementList = InstanceParse.parseRoot(instance)
                for(graphicalElement in graphicalElementList){
                    val filePath = prefix + graphicalElement.first + ".svg"
                    val resourcePath = Paths.get("${DIAGRAMS_OUTPUT_PATH}/$filePath")
                    // create file
                    if (!Files.exists(resourcePath)) {
                        Files.createFile(resourcePath)
                        println("File created at: $resourcePath")
                    }
                    ImageGenerator().generateSvg(graphicalElement.second as CompositeGraphicalElement,resourcePath.toFile())
                }
                return graphicalElementList
            } catch (e: IOException) {
                throw e
            }
        }

        /**
         * This function tests an API that processes a SysML file, parses it, and returns a list of ImageMessages.
         * It reads the SysML file from a specified path, parses it, and generates a diagram based on the model.
         *
         * @param path The path to the SysML file to be processed.
         * @return A mutable list of ImageMessage objects representing the diagram generated from the SysML model, or null if parsing fails.
         * @throws IllegalArgumentException If the resource file is not found at the specified path.
         * @throws IOException If there is an error during file reading or diagram generation.
         */
        fun apiTest(path : String) : MutableList<ImageMessage>?{
            //READ FILE
            val resource = TestUtil::class.java.classLoader.getResource(path)
            val sysmlText : String
            if (resource != null) {
                try {
                    val file = Paths.get(resource.toURI())
                    sysmlText = Files.readString(file)
                } catch (e: Exception) {
                    throw e
                }
            } else {
                val relativePath = Paths.get("../text2model-parser/src/test/resources/AST2model/$path")
                if (Files.exists(relativePath)) {
                    sysmlText = Files.readString(relativePath)
                } else {
                    throw IllegalArgumentException("Resource not found: $path")
                }
            }

            val targetDir = File(DIAGRAMS_OUTPUT_PATH)
            targetDir.mkdirs()
            try {
                val codeFile = SysMLV2File(sysmlText, path.split("/").last())
                val sysMLV2CodeParser = ModelCodeParser()
                val scope = Scope()
                ParseUtil.parseLibrary(scope)
                val instance = sysMLV2CodeParser.resolveSingleFile(codeFile, mutableListOf(),scope) ?: return mutableListOf()
                val result = Instance2Diagram.transFromInstance(instance,"apiTest")

                return result
            } catch (e: IOException) {
                throw e
            }
        }

        /**
         * Verifies whether a given file exists in the designated output directory.
         *
         * @param filePath The relative path to the file.
         */
        fun verifyFileExists(filePath : String) {
            val picFolder = File("$DIAGRAMS_OUTPUT_PATH/$filePath")

            assertTrue(picFolder.exists())
        }
    }
}