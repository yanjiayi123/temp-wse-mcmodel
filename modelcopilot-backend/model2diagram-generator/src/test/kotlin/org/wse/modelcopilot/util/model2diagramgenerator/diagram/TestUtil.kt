package org.wse.modelcopilot.util.model2diagramgenerator.diagram

import junit.framework.Assert.assertTrue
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

        fun assert(filePath : String) {
            val picFolder = File("$OUTPUT_PATH/$filePath")

            assertTrue(picFolder.exists())
        }
    }
}