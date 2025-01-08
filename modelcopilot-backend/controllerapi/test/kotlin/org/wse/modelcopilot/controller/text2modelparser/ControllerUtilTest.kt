package org.wse.modelcopilot.controller.text2modelparser
import org.junit.jupiter.api.Test
import org.wse.modelcopilot.controller.text2modelparser.dto.SysMLV2ModelDto
import org.wse.modelcopilot.util.text2modelparser.sysmlv2.SysMLV2CodeParser
import java.nio.file.Files
import java.nio.file.Paths

class ControllerUtilTest {
    @Test
    fun constructJsonTreeTest() {
        val resource = javaClass.classLoader.getResource("test.sysml")
        val file = Paths.get(resource!!.toURI())
        val text = Files.readString(file)

        val parser = SysMLV2CodeParser()
        val jsonRoot = SysMLV2ModelDto("path", "rootNamespace", "Namespace")
        val rootNamespace = parser.parse(text)
        ControllerUtil.constructJsonTree("path", rootNamespace!!, jsonRoot)
        println(jsonRoot)
    }
}