package org.wse.modelcopilot.util.text2modelparser.sysmlv2

import org.antlr.v4.runtime.CharStreams
import org.antlr.v4.runtime.CommonTokenStream
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.wse.modelcopilot.text2modelparser.SysmlParserLexer
import org.wse.modelcopilot.text2modelparser.SysmlParserParser
import java.nio.file.Files
import java.nio.file.Paths

class PackageTest {
    @Test
    fun packageDefTest() {
        val resource = javaClass.classLoader.getResource("package/packageDef.sysml")
        val path = Paths.get(resource.toURI())
        val sysmlText = Files.readString(path)

        val lexer = SysmlParserLexer(CharStreams.fromString(sysmlText))
        val tokens = CommonTokenStream(lexer)
        val parser = SysmlParserParser(tokens)
        val packageMemberNode = parser.packageMember()
        assertEquals("public", packageMemberNode.memberPrefix().text)
        val outerPackageNode = packageMemberNode.definitionElement().package_()
        assertEquals("outerPackage", outerPackageNode.packageDeclaration().identification().text)
        val innerPackageNode = outerPackageNode.packageBody().packageMember(0).definitionElement().package_()
        assertEquals("innerPackage", innerPackageNode.packageDeclaration().identification().text)

    }

    @Test
    fun singleQuotePackageDefTest() {
        val resource = javaClass.classLoader.getResource("package/singleQuotePackageDef.sysml")
        val path = Paths.get(resource.toURI())
        val sysmlText = Files.readString(path)

        val lexer = SysmlParserLexer(CharStreams.fromString(sysmlText))
        val tokens = CommonTokenStream(lexer)
        val parser = SysmlParserParser(tokens)
        val packageNode = parser.package_()
        assertEquals("'Test Package'", packageNode.packageDeclaration().identification().text)

    }

    @Test
    fun libraryPackageDefTest() {
        val resource = javaClass.classLoader.getResource("package/libraryPackageDef.sysml")
        val path = Paths.get(resource.toURI())
        val sysmlText = Files.readString(path)

        val lexer = SysmlParserLexer(CharStreams.fromString(sysmlText))
        val tokens = CommonTokenStream(lexer)
        val parser = SysmlParserParser(tokens)
        val libraryPackageNode = parser.libraryPackage()
        assertEquals("test", libraryPackageNode.packageDeclaration().identification().text)
    }
}