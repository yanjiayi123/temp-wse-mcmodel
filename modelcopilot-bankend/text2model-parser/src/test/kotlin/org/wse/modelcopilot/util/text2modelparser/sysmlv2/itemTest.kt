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

class itemTest {
    @Test
    fun itemDefTest() {
        val resource = javaClass.classLoader.getResource("item/itemDef.sysml")
        val path = Paths.get(resource.toURI())
        val sysmlText = Files.readString(path)

        val lexer = SysmlParserLexer(CharStreams.fromString(sysmlText))
        val tokens = CommonTokenStream(lexer)
        val parser = SysmlParserParser(tokens)
        val root = parser.rootNamespace()
        val itemDefNode = root.packageBodyElement(0).packageMember().definitionElement().itemDefinition()
        assertEquals("itemDef", itemDefNode.definition().definitionDeclaration().identification().text)
        val itemUsageNode = root.packageBodyElement(1).packageMember().usageElement().occurrenceUsageElement().structureUsageElement().itemUsage()
        assertEquals("itemUsage", itemUsageNode.usage().usageDeclaration().featureDeclaration().identification().text)
    }
}