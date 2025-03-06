package org.wse.modelcopilot.util.model2diagramgenerator.diagram

import junit.framework.Assert.assertTrue
import org.wse.modelcopilot.util.model2diagramgenerator.sysmlv2.ImageGenerator
import org.wse.modelcopilot.util.model2diagramgenerator.sysmlv2.InstanceParse
import org.wse.modelcopilot.util.text2modelparser.sysmlv2.SysMLV2CodeParser
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.nio.file.Files
import java.nio.file.Paths

class TestUtil {
    companion object {
        private const val OUTPUT_PATH = "target/pic"

        fun run(filePath : String, figure: Figure) {
            val targetDir = File(OUTPUT_PATH)
            targetDir.mkdirs()

            try {
                val resourcePath = Paths.get("$OUTPUT_PATH/$filePath")

                // 创建文件
                if (!Files.exists(resourcePath)) {
                    Files.createFile(resourcePath)
                    println("File created at: $filePath")
                }

                val os = FileOutputStream(resourcePath.toFile())
                figure.flush(os)
            } catch (e: IOException) {
                println("Failed to create file: ${e.message}")
            }
        }

        fun transTest(path : String){
            //READ FILE
            val resource = TestUtil::class.java.classLoader.getResource(path)
            val sysmlText : String
            if (resource != null) {
                try {
                    val file = Paths.get(resource.toURI())
                    sysmlText = Files.readString(file)
                } catch (e: Exception) {
                    println("Error reading file: ${e.message}")
                    return
                }
            } else {
                println("Resource not found: $path")
                return
            }
            val targetDir = File(OUTPUT_PATH)
            targetDir.mkdirs()
            try {
                val sysMLV2CodeParser = SysMLV2CodeParser()
                val instance = sysMLV2CodeParser.parse(sysmlText) ?: return
                val packageNotationList = InstanceParse.parseInstance(instance)
                for(packageNotation in packageNotationList){
                    val filePath = packageNotation.first + ".svg"
                    val resourcePath = Paths.get("${OUTPUT_PATH}/$filePath")
                    // 创建文件
                    if (!Files.exists(resourcePath)) {
                        Files.createFile(resourcePath)
                        println("File created at: $resourcePath")
                    }
                    ImageGenerator().generateSvg(packageNotation.second,resourcePath.toFile())
                }
                return
            } catch (e: IOException) {
                println("Failed to create file: ${e.message}")
            }
            return
        }

        fun assert(filePath : String) {
            val picFolder = File("$OUTPUT_PATH/$filePath")

            assertTrue(picFolder.exists())
        }
    }
}