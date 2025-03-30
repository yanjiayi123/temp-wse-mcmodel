package org.wse.modelcopilot.util.text2modelparser.sysmlv2.artificial


import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.wse.modelcopilot.util.text2modelparser.sysmlv2.TestUtil

class PackageTest {
    @Test
    fun packageDefTest() {
        val parser = TestUtil.getParser("SysMLv2/artificial/package/packageDef.sysml")

        val packageMemberNode = parser!!.packageMember()
        assertEquals("public", packageMemberNode.memberPrefix().text)
        val outerPackageNode = packageMemberNode.definitionElement().package_()
        assertEquals("outerPackage", outerPackageNode.packageDeclaration().identification().text)
        val innerPackageNode = outerPackageNode.packageBody().packageBodyElement(0).packageMember().definitionElement().package_()
        assertEquals("innerPackage", innerPackageNode.packageDeclaration().identification().text)
    }

    @Test
    fun singleQuotePackageDefTest() {
        val parser = TestUtil.getParser("SysMLv2/artificial/package/singleQuotePackageDef.sysml")

        val packageNode = parser!!.package_()
        assertEquals("'Test Package'", packageNode.packageDeclaration().identification().text)

    }

    @Test
    fun libraryPackageDefTest() {
        val parser = TestUtil.getParser("SysMLv2/artificial/package/libraryPackageDef.sysml")

        val libraryPackageNode = parser!!.libraryPackage()
        assertEquals("test", libraryPackageNode.packageDeclaration().identification().text)
    }
}