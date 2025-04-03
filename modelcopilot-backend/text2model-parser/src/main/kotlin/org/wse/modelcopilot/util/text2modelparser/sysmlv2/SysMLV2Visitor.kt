package org.wse.modelcopilot.util.text2modelparser.sysmlv2

import org.antlr.v4.runtime.CharStreams
import org.antlr.v4.runtime.CommonTokenStream
import org.antlr.v4.runtime.DefaultErrorStrategy
import org.wse.modelcopilot.metamodel.generated.kerml.elements.*
import org.wse.modelcopilot.text2modelparser.SysmlParserLexer
import org.wse.modelcopilot.text2modelparser.SysmlParserParser
import org.wse.modelcopilot.text2modelparser.SysmlParserParser.*
import org.wse.modelcopilot.util.text2modelparser.base.*
import org.wse.modelcopilot.util.text2modelparser.base.finder.ReferenceAssignment

/**
 * 将SysMLV2代码文件解析为model instance
 */
//TODO this class can be optimized
class SysMLV2Visitor : BaseVisitor() {

    /**
     * 入口函数
     * @param file 要解析的文件
     * @param errorListener 解析的错误监听器，保存解析遇到的错误
     * @param globalScope 顶层作用域
     */
    override fun parse(file: ModelCodeFile, errorListener: ErrorListener, globalScope: Scope): Element? {
        val lexer = SysmlParserLexer(CharStreams.fromString(file.content))
        val tokens = CommonTokenStream(lexer)
        val parser = SysmlParserParser(tokens)

        // 错误监听
        parser.removeErrorListeners()
        parser.addErrorListener(errorListener)
        parser.errorHandler = DefaultErrorStrategy()
        // 词法解析
        val root = parser.root()
        if (errorListener.errors.isNotEmpty()) {
            throw Exception(errorListener.errors.joinToString("\n"))
        }

        // 设置一个空的scope作为rootNamespace的scope 方便处理 没有实际作用
        val rootNamespaceScope = Scope()
        registry.init(rootNamespaceScope, file)

        // rootNamespace作为固定入口
        val rootNamespace = visitRootNamespace(root.rootNamespace())
        file.isParsed = true

        // 将需要延迟处理的内容保存进file
        registry.importList.forEach {
            file.importList.add(registry.getDecl(it)!!)
        }
        file.referenceList.addAll(registry.getReferenceAssignments())

        file.rootDecl = rootNamespace?.let { rootNamespaceScope.findDecl(it) } // 保存文件的rootNamespace对应的Decl
        file.rootDecl?.owningScope = globalScope
        file.rootDecl?.let { globalScope.merge(it.ownedScope) } // 将该文件下的内容加入全局作用域
        file.globalSymbolTable.putAll(registry.globalSymbolTable)

        return rootNamespace
    }


    /**
     * 按spec章节划分
     * 拆分各文法的visitor到包内各文件中
     */
    companion object {

        /// 用于创建和维护element instance 每次解析新的文件会进行初始化
        val registry = ElementRegistry()

        internal fun visitMemberPrefix(ctx: MemberPrefixContext?, membership: Membership) {
            if (ctx?.visibilityIndicator() != null) {
                membership.visibility = SysMLV2ParseUtil.visibilityFromStr(ctx.visibilityIndicator().text)
            } else {
                membership.visibility = VisibilityKind.PUBLIC
            }
        }

        internal fun visitIdentification(ctx: IdentificationContext?, element: Element) {
            if (ctx == null) return

            ctx.declaredShortName?.let { element.declaredShortName = ctx.declaredShortName.text }
            ctx.declaredName?.let { element.declaredName = ctx.declaredName.text }
        }

        internal fun visitRelationshipBody(ctx: RelationshipBodyContext?, relationship: Relationship) {
            if (ctx == null) return
            ctx.ownedAnnotation().forEach { ownedAnnotationContext ->
                visitOwnedAnnotation(ownedAnnotationContext)?.let {
                    ParseUtil.addRelationship(
                        relationship,
                        it as Relationship
                    )
                }
            }
        }

        internal fun visitDependency(ctx: DependencyContext?): Element? {
            if (ctx == null) return null
            val dependency = registry.registerDependency(ctx)
            ctx.prefixMetadataAnnotation().forEach { prefixMetadataAnnotationContext ->
                ParseUtil.addRelationship(
                    dependency,
                    visitPrefixMetadataAnnotation(prefixMetadataAnnotationContext) as Relationship
                )
            }
            visitDependencyDeclaration(ctx.dependencyDeclaration(), dependency)
            visitRelationshipBody(ctx.relationshipBody(), dependency)
            return dependency
        }

        internal fun visitDependencyDeclaration(ctx: DependencyDeclarationContext?, dependency: Dependency) {
            if (ctx == null) return
            if (ctx.identification() != null) visitIdentification(ctx.identification(), dependency)
            ctx.client.forEach { qualifiedNameContext ->
                registry.addReferenceAssignment(
                    ReferenceAssignment(
                        registry.getDecl(dependency)!!,
                        "client",
                        qualifiedNameContext.text,
                        Element::class
                    ), ctx
                )
            }
            ctx.supplier.forEach { qualifiedNameContext ->
                registry.addReferenceAssignment(
                    ReferenceAssignment(
                        registry.getDecl(dependency)!!,
                        "supplier",
                        qualifiedNameContext.text,
                        Element::class
                    ), ctx
                )
            }
        }


        //TODO delete
        internal fun visitTargetExpression(ctx: TargetExpressionContext?): Element? {
            if (ctx == null) return null

            var targetExpression = visitBaseExpression(ctx.baseExpression()) as Expression
            var index = 1
            while (index < ctx.children.size) {
                when (ctx.children[index].text) {
                    "." -> {
                        when (val tree = ctx.children[index + 1]) {
                            is FeatureChainMemberContext -> {
                                val newExpression = registry.registerFeatureChainExpression(ctx)
                                newExpression.argument.add(targetExpression)
                                newExpression.ownedRelationship.add(visitFeatureChainMember(tree) as Relationship)
                                targetExpression = newExpression
                                index += 2
                            }

                            is ExpressionBodyMemberContext -> {
                                val newExpression = registry.registerCollectExpression(ctx)
                                newExpression.argument.add(targetExpression)
                                newExpression.ownedRelationship.add(visitExpressionBodyMember(tree) as Relationship)
                                targetExpression = newExpression
                                index += 2
                            }
                        }
                    }

                    "[" -> {
                        val newExpression = registry.registerOperatorExpression(ctx)
                        newExpression.argument.add(targetExpression)
                        newExpression.operator = "["
                        newExpression.argument.add(visitSequenceExpression(ctx.children[index + 2] as SequenceExpressionContext) as Expression)
                        targetExpression = newExpression
                        index += 4
                    }

                    "->" -> {
                        val newExpression = registry.registerInvocationExpression(ctx)
                        newExpression.argument.add(targetExpression)
                        newExpression.ownedRelationship.add(visitReferenceTyping(ctx.children[index + 1] as ReferenceTypingContext) as Relationship)
                        when (val tree = ctx.children[index + 2]) {
                            is ExpressionBodyMemberContext -> newExpression.ownedRelationship.add(
                                visitExpressionBodyMember(
                                    tree
                                ) as Relationship
                            )

                            is FunctionReferenceMemberContext -> newExpression.ownedRelationship.add(
                                visitFunctionReferenceMember(tree) as Relationship
                            )

                            is ArgumentListContext -> visitArgumentList(tree, newExpression)
                        }
                        targetExpression = newExpression
                        index += 3
                    }

                    ".?" -> {
                        val newExpression = registry.registerSelectExpression(ctx)
                        newExpression.argument.add(targetExpression)
                        newExpression.ownedRelationship.add(visitExpressionBodyMember(ctx.children[index + 1] as ExpressionBodyMemberContext) as Relationship)
                        targetExpression = newExpression
                        index += 2
                    }
                }
            }

            return null
        }

        fun visitExpressionBody(ctx: ExpressionBodyContext?): Element? {
            if (ctx == null) return null

            val expression = registry.registerExpression(ctx)
            visitCalculationBody(ctx.calculationBody(), expression)
            return expression
        }
    }
}