package org.wse.modelcopilot

import com.google.gson.JsonObject
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.BeforeAll
import org.junit.jupiter.api.Test
import org.wse.modelcopilot.handling.handlers.SysMLV2SchemaHandler
import java.io.File

class SysMLV2SchemaHandlerTest {

    companion object {
        val SYSMLV2_JSON_SCHEMA_PATH = "schema/SysML.json"

        lateinit var sysmlv2SchemaObject: JsonObject

        @BeforeAll
        @JvmStatic
        fun setup() {
            sysmlv2SchemaObject = SysMLV2SchemaHandler.loadSysMLV2JsonSchema(
                this::class.java.classLoader.getResourceAsStream(SYSMLV2_JSON_SCHEMA_PATH)!!.readAllBytes().toString(Charsets.UTF_8))
            assertNotNull(sysmlv2SchemaObject)
        }
    }

    @Test
    fun testPackageInfoAsPath(){
        val path = SysMLV2SchemaHandler.handlePackageInfoAsFilePath("foo.bar.xyz")
        assertEquals(listOf("foo","bar","xyz").joinToString(File.separatorChar.toString()), path)
    }


}