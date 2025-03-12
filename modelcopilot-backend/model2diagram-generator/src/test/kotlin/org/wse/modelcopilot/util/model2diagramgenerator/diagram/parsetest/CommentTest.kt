package org.wse.modelcopilot.util.model2diagramgenerator.diagram.parsetest

import org.junit.Test
import org.wse.modelcopilot.util.model2diagramgenerator.diagram.TestUtil

class CommentTest {
    @Test
    fun commentTest(){
        TestUtil.transTest("comment.sysml", "commentTest")
    }
}