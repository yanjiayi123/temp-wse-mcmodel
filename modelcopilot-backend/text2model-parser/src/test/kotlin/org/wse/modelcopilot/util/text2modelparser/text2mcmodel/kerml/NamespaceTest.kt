package org.wse.modelcopilot.util.text2modelparser.text2mcmodel.kerml

import org.junit.jupiter.api.Test
import org.wse.modelcopilot.util.text2modelparser.text2mcmodel.TestUtil

class NamespaceTest {
    @Test
    fun singleNamespaceTest() {
        val mcModel = TestUtil.getKermlAST("text2mcmodel/kerml/namespace/singleNamespace.kerml")

        println(mcModel.dumpTree())
    }
}