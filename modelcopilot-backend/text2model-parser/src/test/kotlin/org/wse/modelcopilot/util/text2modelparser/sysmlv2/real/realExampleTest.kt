package org.wse.modelcopilot.util.text2modelparser.sysmlv2.real

import org.junit.jupiter.api.Test
import org.junit.jupiter.api.fail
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
}