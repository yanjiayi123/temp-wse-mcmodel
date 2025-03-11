package org.wse.modelcopilot.util.text2modelparser.sysmlv2.real

import org.junit.jupiter.api.Test
import org.junit.jupiter.api.fail
import org.wse.modelcopilot.util.text2modelparser.base.ModelCodeParser
import org.wse.modelcopilot.util.text2modelparser.base.ParseUtil
import org.wse.modelcopilot.util.text2modelparser.base.Scope
import org.wse.modelcopilot.util.text2modelparser.sysmlv2.SysMLV2File
import org.wse.modelcopilot.util.text2modelparser.sysmlv2.TestUtil
import java.nio.file.Files
import java.nio.file.Paths

class RealExampleTest {
    @Test
    fun main() {
        val resourcePath = Paths.get(javaClass.classLoader.getResource("SysMLv2/real")!!.toURI())
        Files.walk(resourcePath).use { paths ->
            paths.filter { Files.isRegularFile(it) }.forEach { filePath ->
                val relativePath = resourcePath.relativize(filePath).toString().replace("\\", "/")
                val parser = TestUtil.getParser("SysMLv2/real/$relativePath")
                try {
                    parser!!.root()
                }
                catch (e: TestUtil.Companion.MyErrorListener.ParseException) {
                    fail("Error parsing file $relativePath \nError message : ${e.message}")
                }
            }
        }
    }

    /*@Test
    fun visitorTest() {
        val scope = Scope()
        ParseUtil.parseLibrary(scope)

        val resourcePath = Paths.get(javaClass.classLoader.getResource("SysMLv2/real")!!.toURI())
        Files.walk(resourcePath).use { paths ->
            paths.filter { Files.isRegularFile(it) }.forEach { filePath ->
                val relativePath = resourcePath.relativize(filePath).toString().replace("\\", "/")
                val resource = javaClass.classLoader.getResource("SysMLv2/real/$relativePath")
                val file = Paths.get(resource!!.toURI())
                val text = Files.readString(file)
                val primaryFile = SysMLV2File(text, relativePath)
                val parser = ModelCodeParser()
                try {
                    parser.loadProject(primaryFile, mutableListOf(), scope)
                    println("Test Pass File:${file.fileName}")
                } catch (e: Exception) {
                    fail("Error parsing file $relativePath \nError message : ${e.message}")
                }
            }
        }
    }*/
}