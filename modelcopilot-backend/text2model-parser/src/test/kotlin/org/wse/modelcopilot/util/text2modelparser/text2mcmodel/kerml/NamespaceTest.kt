package org.wse.modelcopilot.util.text2modelparser.text2mcmodel.kerml

import org.junit.jupiter.api.Test
import org.wse.modelcopilot.text2modelparser.protobuf.MCElementPb
import org.wse.modelcopilot.text2modelparser.protobuf.MCNamespacePb
import org.wse.modelcopilot.util.text2modelparser.mcmodel.MCElement
import org.wse.modelcopilot.util.text2modelparser.mcmodel.MCNamespace
import org.wse.modelcopilot.util.text2modelparser.text2mcmodel.TestUtil

class NamespaceTest {
    @Test
    fun singleNamespaceTest() {
        val mcModel = TestUtil.parseSingleFile2MCModel("text2mcmodel/kerml/namespace/singleNamespace.kerml")

        println(mcModel.dumpTree())
        println(mcModel.elementID)
        val s = mcModel.serialize()
        val pb = MCNamespacePb.parseFrom(s.toByteArray())
        println(MCNamespace(mcModel.parseContext, pb).elementID)
    }
}