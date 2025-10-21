package org.wse.modelcopilot.util.text2modelparser.frontend.kerml

import org.antlr.v4.runtime.CharStreams
import org.antlr.v4.runtime.CommonTokenStream
import org.antlr.v4.runtime.DefaultErrorStrategy
import org.wse.modelcopilot.text2modelparser.KerMLParserLexer
import org.wse.modelcopilot.text2modelparser.KerMLParserParser
import org.wse.modelcopilot.util.text2modelparser.base.ParseContext
import org.wse.modelcopilot.util.text2modelparser.base.Pass
import org.wse.modelcopilot.util.text2modelparser.frontend.FrontendPass
import org.wse.modelcopilot.util.text2modelparser.frontend.TextualModel
import org.wse.modelcopilot.util.text2modelparser.mcmodel.MCElement
import org.wse.modelcopilot.util.text2modelparser.mcmodel.MCNamespace

class KermlFrontendPass(
    override val parseContext: ParseContext
) : FrontendPass() {
    val visitor = KermlMCModelBuilder(parseContext)

    override fun run(input: TextualModel): MCElement {
        parseContext.logger.info("Parsing Kerml textual model to MCModel", this::class)

        val mcModels = mutableListOf<MCNamespace>() // 每个文件的rootNamespace MCElement
        input.files.forEach { file -> // 遍历所有textual model file 每个文件解析出一个rootNamespace
            // update context
            parseContext.fileName = file.name

            // antlr parse
            val lexer = KerMLParserLexer(CharStreams.fromString(file.text))
            val tokens = CommonTokenStream(lexer)
            val parser = KerMLParserParser(tokens)

            // 错误监听
            parser.removeErrorListeners()
            parser.addErrorListener(errorListener)
            parser.errorHandler = DefaultErrorStrategy()

            val cst = parser.root().rootNamespace()
            mcModels.add(visitor.visit(cst) as MCNamespace)
        }

        // 合并到primary file的namespace中
        val primaryNamespace = mcModels.first()
        mcModels.drop(1).forEach {
            primaryNamespace.memberships.addAll(it.memberships)
        }

        parseContext.logger.info("Generate MCModel completed", this::class)
        return primaryNamespace
    }
}