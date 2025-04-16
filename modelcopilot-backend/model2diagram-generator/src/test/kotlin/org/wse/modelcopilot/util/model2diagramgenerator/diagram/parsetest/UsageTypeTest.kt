package org.wse.modelcopilot.util.model2diagramgenerator.diagram.parsetest

import org.junit.Test
import org.wse.modelcopilot.util.model2diagramgenerator.diagram.TestUtil

class UsageTypeTest {
    @Test
    fun modelCopilotTest() {
        val testResult = TestUtil.transTest("UsageTypeTest.sysml", "usageTypeTest")
        assert(testResult.size == 1) { "Expected 1 diagram, but got ${testResult.size}" }
    }
}