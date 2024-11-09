package org.wse.modelcopilot.util.text2modelparser.sysmlv2

import org.antlr.v4.runtime.CharStreams
import org.antlr.v4.runtime.CommonTokenStream
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.fail
import org.junit.jupiter.api.Test
import org.wse.modelcopilot.text2modelparser.SysmlParserLexer
import org.wse.modelcopilot.text2modelparser.SysmlParserParser
import org.wse.modelcopilot.text2modelparser.SysmlParserParser.DefinitionElementContext
import org.wse.modelcopilot.text2modelparser.SysmlParserParser.PackageBodyContext
import org.wse.modelcopilot.text2modelparser.SysmlParserParser.PackageDeclarationContext
import org.wse.modelcopilot.text2modelparser.SysmlParserParser.PackageMemberContext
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
        val namespaceNode = parser.packageBodyElement().children[0]
        if (namespaceNode is PackageMemberContext) {
            // 外层package
            assertEquals("public", namespaceNode.memberPrefix().text)
            namespaceNode.children.forEach {definitionElementNode ->
                if (definitionElementNode is DefinitionElementContext) {
                    val packageNode = definitionElementNode.package_()
                    packageNode.children.forEach{
                        if (it is PackageDeclarationContext) {
                            assertEquals("outerPackage", it.identification().text)
                        }
                        if (it is PackageBodyContext) {
                            // 内层package
                            it.packageMember().children.forEach{ innerDefinitionElementNode ->
                                if (innerDefinitionElementNode is DefinitionElementContext) {
                                    assertEquals("innerPackage", innerDefinitionElementNode.package_().packageDeclaration().identification().text)
                                }
                            }
                        }
                    }
                }
            }
        } else {
            fail()
        }
    }

    @Test
    fun singleQuotePackageDefTest() {
        val resource = javaClass.classLoader.getResource("package/singleQuotePackageDefTest.sysml")
        val path = Paths.get(resource.toURI())
        val sysmlText = Files.readString(path)

        val lexer = SysmlParserLexer(CharStreams.fromString(sysmlText))
        val tokens = CommonTokenStream(lexer)
        val parser = SysmlParserParser(tokens)
        val packageMemberNode = parser.packageMember()
        packageMemberNode.children.forEach { definitionElementNode ->
            if (definitionElementNode is DefinitionElementContext) {
                assertEquals("'Test Package'", definitionElementNode.package_().packageDeclaration().identification().text)
            }
        }
    }
}