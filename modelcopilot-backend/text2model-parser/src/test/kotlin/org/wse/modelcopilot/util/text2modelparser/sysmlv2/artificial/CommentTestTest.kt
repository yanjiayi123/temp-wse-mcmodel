package org.wse.modelcopilot.util.text2modelparser.sysmlv2.artificial

import org.junit.jupiter.api.Test
import org.wse.modelcopilot.util.text2modelparser.sysmlv2.TestUtil

class CommentTestTest {
    @Test
    fun commentTest(){
        val parser = TestUtil.getParser("SysMLv2/artificial/comment/comment.sysml")

        val root = parser!!.rootNamespace()
        
    }
}