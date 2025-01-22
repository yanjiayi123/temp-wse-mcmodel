package org.wse.modelcopilot.util.model2diagramgenerator.diagram

import java.io.FileOutputStream
import java.io.IOException
import java.nio.file.Files
import java.nio.file.Paths

class TestUtil {
    companion object {
        fun run(filePath : String, figure: Figure) {
            val resourceUrl = TestUtil::class.java.classLoader.getResource(filePath)

            if (resourceUrl == null) {
                println("Resource not found, creating the file at: $filePath")

                try {
                    val resourcePath = Paths.get("src/test/resources/$filePath")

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
            } else {
                val resourcePath = Paths.get("src/test/resources/$filePath")
                val os = FileOutputStream(resourcePath.toFile())
                figure.flush(os)
            }
        }
    }
}