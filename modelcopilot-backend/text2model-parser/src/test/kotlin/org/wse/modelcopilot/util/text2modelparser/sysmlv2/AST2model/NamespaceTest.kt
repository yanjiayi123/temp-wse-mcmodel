package org.wse.modelcopilot.util.text2modelparser.sysmlv2.AST2model

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.Namespace
import org.wse.modelcopilot.util.text2modelparser.sysmlv2.SysmlVisitor
import org.wse.modelcopilot.util.text2modelparser.sysmlv2.TestUtil

class NamespaceTest {
    @Test
    fun namespaceTest() {
        val parser = TestUtil.getParser("AST2model/NamespaceAndPackage/namespace.sysml")
        val visitor = SysmlVisitor()
        val root = parser!!.root()
        val namespace = visitor.visitRootNamespace(root.rootNamespace()) as Namespace
        assertEquals(1, namespace.ownedRelationship.size)
    }
}