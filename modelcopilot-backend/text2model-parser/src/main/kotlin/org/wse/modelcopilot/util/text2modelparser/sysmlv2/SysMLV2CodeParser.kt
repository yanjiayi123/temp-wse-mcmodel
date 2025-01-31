package org.wse.modelcopilot.util.text2modelparser.sysmlv2

import org.antlr.v4.runtime.*
import org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.Element
import org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.Import
import org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.MembershipImport
import org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.Namespace
import org.wse.modelcopilot.text2modelparser.SysmlParserLexer
import org.wse.modelcopilot.text2modelparser.SysmlParserParser
import org.wse.modelcopilot.util.text2modelparser.exceptions.SemanticException

class SysMLV2CodeParser {
    class MyErrorListener : BaseErrorListener() {
        val errors = mutableListOf<String>()
        override fun syntaxError(
            recognizer: Recognizer<*, *>?,
            offendingSymbol: Any?,
            line: Int,
            charPositionInLine: Int,
            msg: String?,
            e: RecognitionException?
        ) {
            println("Syntax error detected: Line:${line}, error:${msg}")
            errors.add("Line:${line},error:${msg}")
        }
    }

    class ParseResult (val fileName: String,
                       val rootScope: Scope,
                       val referenceAssignmentList: List<ReferenceAssignment<*>>) {

    }

    val parseResults = mutableListOf<ParseResult>()

    fun parse(text: String) : Element? {
        val lexer = SysmlParserLexer(CharStreams.fromString(text))
        val tokens = CommonTokenStream(lexer)
        val parser = SysmlParserParser(tokens)
        val visitor = SysmlVisitor()
        parser.removeErrorListeners()
        val errorListener = MyErrorListener()
        parser.addErrorListener(errorListener)
        parser.errorHandler= DefaultErrorStrategy()
        val root = parser.root()
        if (errorListener.errors.isNotEmpty()){
            val errorMessages = errorListener.errors.joinToString("\n")
            throw Exception(errorMessages)
        }

        val rootNamespace = visitor.visitRootNamespace(root.rootNamespace())
        if (rootNamespace != null) SysmlParseUtil.processElement(rootNamespace)
        val scope = visitor.process()
        parseImport(scope)
        val referenceList = visitor.getReferenceAssignments()
        referenceList.forEach { referenceAssignment ->
            referenceAssignment.setProperty()
        }

        return rootNamespace
    }

    fun parseOtherFile(fileName: String, text: String) {
        val lexer = SysmlParserLexer(CharStreams.fromString(text))
        val tokens = CommonTokenStream(lexer)
        val parser = SysmlParserParser(tokens)
        val visitor = SysmlVisitor()
        parser.removeErrorListeners()
        val errorListener = MyErrorListener()
        parser.addErrorListener(errorListener)
        parser.errorHandler= DefaultErrorStrategy()
        val root = parser.root()
        visitor.visitRootNamespace(root.rootNamespace())
        val scope = visitor.process()
        val referenceList = visitor.getReferenceAssignments()
        parseResults.add(ParseResult(fileName, scope, referenceList))
    }

    // 递归处理作用域中的import
    fun parseImport(scope: Scope){
        // 遍历作用域内所有import
        scope.symbols.forEach {
            if (it.key is Import) {
                parseImport(it.value)
            }
        }
        scope.children.forEach {
            parseImport(it)
        }
    }

    // 处理一个Import element
    fun parseImport(importDecl: Decl){
        if (importDecl.element is MembershipImport) {
            val names = importDecl.element.importedMembership.declaredName!!.split("::")
            if (names.size == 1) {
                //TODO 未从其他文件查找
                importDecl.scope.lookup(names[0]).firstOrNull()?.let {
                    //TODO 名称重复怎么处理
                    importDecl.scope.addSymbol(it.element, it)
                    importDecl.scope.nameMap.getOrPut(it.element.declaredName!!){ mutableListOf() }.add(it)
                }?:run {
                    throw SemanticException("Import ${names[0]} not found.")
                }
            } else {
                //TODO
                // 逐个查找
            }
        } else {
            //TODO namespaceImport
        }
    }
}