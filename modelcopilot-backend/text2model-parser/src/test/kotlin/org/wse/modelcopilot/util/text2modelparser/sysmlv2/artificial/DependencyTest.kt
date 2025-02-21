package org.wse.modelcopilot.util.text2modelparser.sysmlv2.artificial

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.wse.modelcopilot.util.text2modelparser.sysmlv2.TestUtil

class DependencyTest {
    @Test
    fun dependencyTest() {
        val parser = TestUtil.getParser("SysMLv2/artificial/dependency/dependency.sysml")
        val root = parser!!.root()

        val dependencyNode1 = root.rootNamespace().packageBodyElement(0).packageMember().definitionElement().dependency()
        assertEquals("Package2", dependencyNode1.dependencyDeclaration().client[0].text)
        assertEquals("Package1", dependencyNode1.dependencyDeclaration().supplier[0].text)

        val dependencyNode2 = root.rootNamespace().packageBodyElement(1).packageMember().definitionElement().dependency()
        assertEquals("Package1", dependencyNode2.dependencyDeclaration().client[0].text)
        assertEquals("Package2", dependencyNode2.dependencyDeclaration().client[1].text)
        assertEquals("Package3", dependencyNode2.dependencyDeclaration().supplier[0].text)
        assertEquals("Package4", dependencyNode2.dependencyDeclaration().supplier[1].text)
    }

    @Test
    fun dependencyDefTest() {
        val parser = TestUtil.getParser("SysMLv2/artificial/dependency/dependencyDef.sysml")
        val root = parser!!.root()

        val dependencyNode1 = root.rootNamespace().packageBodyElement(0).packageMember().definitionElement().dependency()
        assertEquals("Use", dependencyNode1.dependencyDeclaration().identification().text)
        assertEquals("'Application Layer'", dependencyNode1.dependencyDeclaration().client[0].text)
        assertEquals("'Service Layer'", dependencyNode1.dependencyDeclaration().supplier[0].text)

        val dependencyNode2 = root.rootNamespace().packageBodyElement(1).packageMember().definitionElement().dependency()
        assertEquals("'Service Layer'", dependencyNode2.dependencyDeclaration().client[0].text)
        assertEquals("'Data Layer'", dependencyNode2.dependencyDeclaration().supplier[0].text)

        val dependencyNode3 = root.rootNamespace().packageBodyElement(2).packageMember().definitionElement().dependency()
        assertEquals("'testDependency'", dependencyNode3.dependencyDeclaration().identification().text)
        assertEquals(2, dependencyNode3.dependencyDeclaration().client.size)
        assertEquals("'f1'", dependencyNode3.dependencyDeclaration().client[0].text)
        assertEquals("'f2'", dependencyNode3.dependencyDeclaration().client[1].text)
        assertEquals(2, dependencyNode3.dependencyDeclaration().supplier.size)
        assertEquals("'t1'", dependencyNode3.dependencyDeclaration().supplier[0].text)
        assertEquals("'t2'", dependencyNode3.dependencyDeclaration().supplier[1].text)
    }
}