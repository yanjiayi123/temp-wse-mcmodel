package org.wse.modelcopilot.util.text2modelparser.sysmlv2.AST2model.real

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Test
import org.wse.modelcopilot.util.text2modelparser.base.ModelCodeFile
import org.wse.modelcopilot.util.text2modelparser.base.ModelCodeParser
import org.wse.modelcopilot.util.text2modelparser.base.ParseUtil
import org.wse.modelcopilot.util.text2modelparser.base.Scope
import org.wse.modelcopilot.util.text2modelparser.sysmlv2.SysMLV2File
import org.wse.modelcopilot.util.text2modelparser.sysmlv2.TestUtil
import java.nio.file.Files
import java.nio.file.Paths

class IndividualsExamplesTest {
    @Test
    fun individualsExamples() {
        val results = TestUtil.parseSysmlProject("SysMLv2/AST2model/real/Individuals Examples")
        assertEquals(2, results.size)
        results.forEach {
            assertNotNull(it)
        }
    }
}