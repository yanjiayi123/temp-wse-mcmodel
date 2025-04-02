package org.wse.modelcopilot.util.model2diagramgenerator.diagram.parsetest

import org.junit.Assert.assertEquals
import org.junit.Test
import org.wse.modelcopilot.util.model2diagramgenerator.diagram.TestUtil

class CommentTest {
    @Test
    fun commentTest(){
        val testResult = TestUtil.transTest("comment.sysml", "commentTest")
        assert(testResult.size == 1) { "Expected 1 diagram, but got ${testResult.size}" }
    }
}