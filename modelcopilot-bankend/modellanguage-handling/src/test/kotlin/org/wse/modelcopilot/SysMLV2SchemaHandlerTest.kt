package org.wse.modelcopilot

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.wse.modelcopilot.handling.handlers.SysMLV2SchemaHandler
import java.io.File

class SysMLV2SchemaHandlerTest {


    @Test
    fun testPackageInfoAsPath(){
        val path = SysMLV2SchemaHandler.handlePackageInfoAsFilePath("foo.bar.xyz")
        assertEquals(listOf("foo","bar","xyz").joinToString(File.separatorChar.toString()), path)
    }


}