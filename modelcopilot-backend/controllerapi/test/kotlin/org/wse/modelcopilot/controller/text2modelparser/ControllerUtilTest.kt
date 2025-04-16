package org.wse.modelcopilot.controller.text2modelparser
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.wse.modelcopilot.controller.text2modelparser.dto.LibraryDto
import org.wse.modelcopilot.controller.text2modelparser.dto.SysMLV2ModelDto
import org.wse.modelcopilot.util.text2modelparser.base.ParseUtil
import org.wse.modelcopilot.util.text2modelparser.base.Scope
import org.wse.modelcopilot.util.text2modelparser.sysmlv2.SysMLV2CodeParser
import org.wse.modelcopilot.util.text2modelparser.sysmlv2.SysMLV2File
import java.nio.file.Files
import java.nio.file.Paths

class ControllerUtilTest {
    @Test
    fun constructJsonTreeTest() {
        val resource = javaClass.classLoader.getResource("test.sysml")
        val file = Paths.get(resource!!.toURI())
        val text = Files.readString(file)

        val parser = SysMLV2CodeParser()
        val codeFile = SysMLV2File(text, "test.sysml")
        parser.resolveSingleFile(codeFile, listOf())
        val jsonRoot = SysMLV2ModelDto("path", "rootNamespace", "Namespace")
        ControllerUtil.constructJsonTree(codeFile.rootDecl!!, jsonRoot)

        assertEquals(2, jsonRoot.children.size)
        assertEquals("a", jsonRoot.children[0].name)
        assertEquals("AttributeUsage", jsonRoot.children[0].children[0].type)
        assertEquals("c", jsonRoot.children[1].name)
    }

    @Test
    fun constructLibraryJsonTreeTest() {
        val scope = Scope()
        val parser = SysMLV2CodeParser()
        ParseUtil.parseLibrary(scope)
        val root = LibraryDto("")
        ControllerUtil.constructLibraryJsonTree(scope, root)
        assertEquals(2, root.children.size)
    }
}