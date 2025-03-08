package org.wse.modelcopilot.util.model2diagramgenerator.diagram.parsetest

import org.junit.Test
import org.wse.modelcopilot.util.model2diagramgenerator.diagram.TestUtil
import java.nio.file.Files
import java.nio.file.Paths

class AST2ModelTest {
    @Test
    fun testAllAST2ModelFiles() {
        val ast2ModelDir = Paths.get("../text2model-parser/src/test/resources/AST2model")
        val prefix = "AST2model_"

        // Check if the directory exists
        if (Files.exists(ast2ModelDir) && Files.isDirectory(ast2ModelDir)) {
            // Recursively process all files in the directory
            Files.walk(ast2ModelDir).use { paths ->
                paths.filter { Files.isRegularFile(it) }.forEach { path ->
                    // Process each file using transTest method
                    if (!ast2ModelDir.relativize(path).toString().contains("Error") && ast2ModelDir.relativize(path).toString() != "View/viewPointDef.sysml") {
                        println(ast2ModelDir.relativize(path).toString())
                        TestUtil.transTest(ast2ModelDir.relativize(path).toString(), prefix)
                    }

                }
            }
        } else {
            throw IllegalArgumentException("Directory not found: $ast2ModelDir")
        }
    }
}