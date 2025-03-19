package org.wse.modelcopilot.util.text2modelparser.base

import org.antlr.v4.runtime.ParserRuleContext
import org.wse.modelcopilot.metamodel.generated.kerml.elements.*
import org.wse.modelcopilot.text2modelparser.SysmlParserParser.*
import org.wse.modelcopilot.text2modelparser.SysmlParserParser
import org.wse.modelcopilot.util.text2modelparser.base.finder.FeatureChainAssignment
import org.wse.modelcopilot.util.text2modelparser.base.finder.FeatureTypingAssignment
import org.wse.modelcopilot.util.text2modelparser.base.finder.RedefineAssignment
import org.wse.modelcopilot.util.text2modelparser.base.finder.ReferenceAssignment
import org.wse.modelcopilot.util.text2modelparser.exceptions.ParsingException

/**
 * visitor基类，定义接口和KermlExpression的解析
 */
abstract class BaseVisitor {

    /// Element的创建和管理
    val registry = ElementRegistry()

    /**
     * 入口函数，实现对单个文件的解析
     * @param file 要解析的文件
     * @param errorListener 解析的错误监听器，保存解析遇到的错误
     * @param globalScope 顶层作用域
     */
    abstract fun parse(file: ModelCodeFile, errorListener: ErrorListener, globalScope: Scope): Element?


    /// 以下是KermlExpression的解析
    protected fun visitOwnedExpressionMember(ctx: SysmlParserParser.OwnedExpressionMemberContext?): Element? {
        if (ctx == null) return null

        val featureMembership = registry.registerFeatureMembership(ctx)
        visitOwnedExpression(ctx.ownedExpression())?.let {
            ParseUtil.addRelatedElement(featureMembership, it)
        }

        return featureMembership
    }

    protected fun visitOwnedExpression(ctx: SysmlParserParser.OwnedExpressionContext?): Element? {
        if (ctx == null) return null

        return visitConditionalExpression(ctx.conditionalExpression())
    }

    protected fun visitOwnedExpressionReference(ctx: SysmlParserParser.OwnedExpressionReferenceContext?): Element? {
        if (ctx == null) return null

        val featureReferenceExpression = registry.registerFeatureReferenceExpression(ctx)
        visitOwnedExpressionMember(ctx.ownedExpressionMember())?.let {
            ParseUtil.addRelationship(featureReferenceExpression, it as Relationship)
        }

        return featureReferenceExpression
    }

    protected fun visitConditionalExpression(ctx: SysmlParserParser.ConditionalExpressionContext?): Element? {
        if (ctx == null) return null

        ctx.nullCoalescingExpression()?.let {
            return visitNullCoalescingExpression(ctx.nullCoalescingExpression())
        }

        val operatorExpression = registry.registerOperatorExpression(ctx)
        operatorExpression.operator = "if"
        operatorExpression.argument.add(visitNullCoalescingExpression(ctx.nullCoalescingExpression()) as Expression)
        operatorExpression.argument.add(visitOwnedExpressionReference(ctx.ownedExpressionReference()[0]) as Expression)
        operatorExpression.argument.add(visitOwnedExpressionReference(ctx.ownedExpressionReference()[1]) as Expression)

        return operatorExpression
    }

    protected fun visitConditionalOperator(ctx: SysmlParserParser.ConditionalOperatorContext?): Element? {
        TODO()
    }

    //TODO 函数中的参数ctx是为了添加行号信息添加的 可能需要修改
    protected fun addBinaryExpression(ctx: ParserRuleContext, baseExpression: Expression, operator: String, operands: MutableList<Expression>): Expression {
        var currentExpression = baseExpression
        for (operand in operands) {
            val newExpression = registry.registerOperatorExpression(ctx)
            newExpression.argument.add(currentExpression)
            newExpression.operator = operator
            newExpression.argument.add(operand)
            currentExpression = newExpression
        }

        return currentExpression
    }

    protected fun visitNullCoalescingExpression(ctx: SysmlParserParser.NullCoalescingExpressionContext?): Element? {
        if (ctx == null) return null

        var nullCoalescingExpression = visitImpliesExpression(ctx.impliesExpression())
        val operands: MutableList<Expression> = mutableListOf()
        for (reference in ctx.impliesExpressionReference()) {
            operands.add(visitImpliesExpressionReference(reference) as Expression)
        }

        nullCoalescingExpression = addBinaryExpression(ctx, nullCoalescingExpression as Expression, "??", operands)

        return nullCoalescingExpression
    }

    protected fun visitNullCoalescingOperator(ctx: SysmlParserParser.NullCoalescingOperatorContext?): Element? {
        TODO()
    }

    protected fun visitImpliesExpressionReference(ctx: SysmlParserParser.ImpliesExpressionReferenceContext?): Element? {
        if (ctx == null) return null

        val featureReferenceExpression = registry.registerFeatureReferenceExpression(ctx)
        visitImpliesExpressionMember(ctx.impliesExpressionMember())?.let {
            ParseUtil.addRelationship(featureReferenceExpression, it as Relationship)
        }

        return featureReferenceExpression
    }

    protected fun visitImpliesExpressionMember(ctx: SysmlParserParser.ImpliesExpressionMemberContext?): Element? {
        if (ctx == null) return null

        val featureMembership = registry.registerFeatureMembership(ctx)
        visitImpliesExpression(ctx.impliesExpression())?.let {
            ParseUtil.addRelatedElement(featureMembership, it)
        }

        return featureMembership
    }

    protected fun visitImpliesExpression(ctx: SysmlParserParser.ImpliesExpressionContext?): Element? {
        if (ctx == null) return null

        var impliesExpression = visitOrExpression(ctx.orExpression())
        val operands: MutableList<Expression> = mutableListOf()
        for (reference in ctx.orExpressionReference()) {
            operands.add(visitOrExpressionReference(reference) as Expression)
        }

        impliesExpression = addBinaryExpression(ctx, impliesExpression as Expression, "implies", operands)

        return impliesExpression
    }

    protected fun visitImpliesOperator(ctx: SysmlParserParser.ImpliesOperatorContext?): Element? {
        TODO()
    }

    protected fun visitOrExpressionReference(ctx: SysmlParserParser.OrExpressionReferenceContext?): Element? {
        if (ctx == null) return null

        val featureReferenceExpression = registry.registerFeatureReferenceExpression(ctx)
        visitOrExpressionMember(ctx.orExpressionMember())?.let {
            ParseUtil.addRelationship(featureReferenceExpression, it as Relationship)
        }

        return featureReferenceExpression
    }

    protected fun visitOrExpressionMember(ctx: SysmlParserParser.OrExpressionMemberContext?): Element? {
        if (ctx == null) return null

        val featureMembership = registry.registerFeatureMembership(ctx)
        visitOrExpression(ctx.orExpression())?.let {
            ParseUtil.addRelatedElement(featureMembership, it)
        }

        return featureMembership
    }

    protected fun visitOrExpression(ctx: SysmlParserParser.OrExpressionContext?): Element? {
        if (ctx == null) return null

        var orExpression = visitXorExpression(ctx.xorExpression()[0])
        val operands: MutableList<Expression> = mutableListOf()
        for (i in 0 until ctx.orOperator().size) {
            operands.add(visitXorExpression(ctx.xorExpression()[i + 1]) as Expression)
        }
        orExpression = addBinaryExpression(ctx, orExpression as Expression, "|", operands)
        operands.clear()
        for (reference in ctx.xorExpressionReference()) {
            operands.add(visitXorExpressionReference(reference) as Expression)
        }
        orExpression = addBinaryExpression(ctx, orExpression, "or", operands)

        return orExpression
    }

    protected fun visitOrOperator(ctx: SysmlParserParser.OrOperatorContext?): Element? {
        TODO()
    }

    protected fun visitConditionalOrOperator(ctx: SysmlParserParser.ConditionalOrOperatorContext?): Element? {
        TODO()
    }

    protected fun visitXorExpressionReference(ctx: SysmlParserParser.XorExpressionReferenceContext?): Element? {
        if (ctx == null) return null

        val featureReferenceExpression = registry.registerFeatureReferenceExpression(ctx)
        visitXorExpressionMember(ctx.xorExpressionMember())?.let {
            ParseUtil.addRelationship(featureReferenceExpression, it as Relationship)
        }

        return featureReferenceExpression
    }

    protected fun visitXorExpressionMember(ctx: SysmlParserParser.XorExpressionMemberContext?): Element? {
        if (ctx == null) return null

        val featureMembership = registry.registerFeatureMembership(ctx)
        visitXorExpression(ctx.xorExpression())?.let {
            ParseUtil.addRelatedElement(featureMembership, it)
        }

        return featureMembership
    }

    protected fun visitXorExpression(ctx: SysmlParserParser.XorExpressionContext?): Element? {
        if (ctx == null) return null

        var xorExpression = visitAndExpression(ctx.andExpression()[0])
        val operands: MutableList<Expression> = mutableListOf()
        for (i in 0 until ctx.xorOperator().size) {
            operands.add(visitAndExpression(ctx.andExpression()[i + 1]) as Expression)
        }
        xorExpression = addBinaryExpression(ctx, xorExpression as Expression, "xor", operands)

        return xorExpression
    }

    protected fun visitXorOperator(ctx: SysmlParserParser.XorOperatorContext?): Element? {
        TODO()
    }

    protected fun visitAndExpression(ctx: SysmlParserParser.AndExpressionContext?): Element? {
        if (ctx == null) return null

        var andExpression = visitEqualityExpression(ctx.equalityExpression()[0])
        val operands: MutableList<Expression> = mutableListOf()
        for (i in 0 until ctx.andOperator().size) {
            operands.add(visitEqualityExpression(ctx.equalityExpression()[i + 1]) as Expression)
        }
        andExpression = addBinaryExpression(ctx, andExpression as Expression, "&", operands)
        operands.clear()
        for (reference in ctx.equalityExpressionReference()) {
            operands.add(visitEqualityExpressionReference(reference) as Expression)
        }
        andExpression = addBinaryExpression(ctx, andExpression, "and", operands)

        return andExpression
    }

    protected fun visitAndOperator(ctx: SysmlParserParser.AndOperatorContext?): Element? {
        TODO()
    }

    protected fun visitConditionalAndOperator(ctx: SysmlParserParser.ConditionalAndOperatorContext?): Element? {
        TODO()
    }

    protected fun visitEqualityExpressionReference(ctx: SysmlParserParser.EqualityExpressionReferenceContext?): Element? {
        if (ctx == null) return null

        val featureReferenceExpression = registry.registerFeatureReferenceExpression(ctx)
        ParseUtil.addRelationship(featureReferenceExpression, visitEqualityExpressionMember(ctx.equalityExpressionMember()) as Relationship)

        return featureReferenceExpression
    }

    protected fun visitEqualityExpressionMember(ctx: SysmlParserParser.EqualityExpressionMemberContext?): Element? {
        if (ctx == null) return null

        val featureMembership = registry.registerFeatureMembership(ctx)
        visitEqualityExpression(ctx.equalityExpression())?.let { ParseUtil.addRelatedElement(featureMembership, it) }

        return featureMembership
    }

    protected fun visitEqualityExpression(ctx: SysmlParserParser.EqualityExpressionContext?): Element? {
        if (ctx == null) return null

        var equalityExpression = visitClassificationExpression(ctx.classificationExpression()[0])
        for (i in 0 until ctx.equalityOperator().size) {
            val newExpression = registry.registerOperatorExpression(ctx)
            newExpression.argument.add(equalityExpression as Expression)
            newExpression.operator = ctx.equalityOperator()[i].text
            newExpression.argument.add(visitClassificationExpression(ctx.classificationExpression()[i + 1]) as Expression)
            equalityExpression = newExpression
        }

        return equalityExpression
    }

    protected fun visitEqualityOperator(ctx: SysmlParserParser.EqualityOperatorContext?): Element? {
        TODO()
    }

    protected fun visitClassificationExpression(ctx: SysmlParserParser.ClassificationExpressionContext?): Element? {
        if (ctx == null) return null

        ctx.relationalExpression()?.let {
            var classificationExpression = visitRelationalExpression(ctx.relationalExpression())
            ctx.classificationTestOperator()?.let {
                val newExpression = registry.registerOperatorExpression(ctx)
                newExpression.argument.add(classificationExpression as Expression)
                newExpression.operator = ctx.classificationTestOperator().text
                visitTypeReferenceMember(ctx.typeReferenceMember())?.let {
                    ParseUtil.addRelationship(newExpression, it as Relationship)
                }
                classificationExpression = newExpression
            }
            ctx.castOperator()?.let {
                val newExpression = registry.registerOperatorExpression(ctx)
                newExpression.argument.add(classificationExpression as Expression)
                newExpression.operator = "as"
                visitTypeResultMember(ctx.typeResultMember())?.let {
                    ParseUtil.addRelationship(newExpression, it as Relationship)
                }
                classificationExpression = newExpression
            }
            return classificationExpression
        }

        ctx.classificationTestOperator()?.let {
            val classificationExpression = registry.registerOperatorExpression(ctx)
            classificationExpression.argument.add(visitSelfReferenceExpression(ctx.selfReferenceExpression()) as Expression)
            classificationExpression.operator = ctx.classificationTestOperator().text
            visitTypeReferenceMember(ctx.typeReferenceMember())?.let {
                ParseUtil.addRelationship(classificationExpression, it as Relationship)
            }
            return classificationExpression
        }

        ctx.metaClassificationTestOperator()?.let {
            val classificationExpression = registry.registerOperatorExpression(ctx)
            classificationExpression.argument.add(visitMetadataReference(ctx.metadataReference()) as Expression)
            classificationExpression.operator = "@@"
            visitTypeReferenceMember(ctx.typeReferenceMember())?.let {
                ParseUtil.addRelationship(classificationExpression, it as Relationship)
            }
            return classificationExpression
        }

        ctx.castOperator()?.let {
            val classificationExpression = registry.registerOperatorExpression(ctx)
            classificationExpression.argument.add(visitSelfReferenceExpression(ctx.selfReferenceExpression()) as Expression)
            classificationExpression.operator = "as"
            visitTypeResultMember(ctx.typeResultMember())?.let {
                ParseUtil.addRelationship(classificationExpression, it as Relationship)
            }
            return classificationExpression
        }

        ctx.metaCastOperator()?.let {
            val classificationExpression = registry.registerOperatorExpression(ctx)
            classificationExpression.argument.add(visitMetadataReference(ctx.metadataReference()) as Expression)
            classificationExpression.operator = "meta"
            visitTypeResultMember(ctx.typeResultMember())?.let {
                ParseUtil.addRelationship(classificationExpression, it as Relationship)
            }
            return classificationExpression
        }

        return null
    }

    protected fun visitClassificationTestOperator(ctx: SysmlParserParser.ClassificationTestOperatorContext?): Element? {
        TODO()
    }

    protected fun visitMetaClassificationTestOperator(ctx: SysmlParserParser.MetaClassificationTestOperatorContext?): Element? {
        TODO()
    }

    protected fun visitCastOperator(ctx: SysmlParserParser.CastOperatorContext?): Element? {
        TODO()
    }

    protected fun visitMetaCastOperator(ctx: SysmlParserParser.MetaCastOperatorContext?): Element? {
        TODO()
    }

    protected fun visitMetadataReference(ctx: SysmlParserParser.MetadataReferenceContext?): Element? {
        if (ctx == null) return null

        val metadataAccessExpression = registry.registerMetadataAccessExpression(ctx)
        registry.addReferenceAssignment(
            ReferenceAssignment(
                registry.getDecl(metadataAccessExpression)!!,
                "referencedElement",
                ctx.qualifiedName().text,
                Element::class
            ), ctx
        )

        return metadataAccessExpression
    }

    protected fun visitTypeReferenceMember(ctx: SysmlParserParser.TypeReferenceMemberContext?): Element? {
        if (ctx == null) return null

        val featureMembership = registry.registerFeatureMembership(ctx)
        visitTypeReference(ctx.typeReference())?.let {
            ParseUtil.addRelatedElement(featureMembership, it)
        }

        return featureMembership
    }

    protected fun visitTypeResultMember(ctx: SysmlParserParser.TypeResultMemberContext?): Element? {
        if (ctx == null) return null

        val returnParameterMemberShip = registry.registerReturnParameterMembership(ctx)
        visitTypeReference(ctx.typeReference())?.let {
            ParseUtil.addRelatedElement(returnParameterMemberShip, it)
        }

        return returnParameterMemberShip
    }

    protected fun visitTypeReference(ctx: SysmlParserParser.TypeReferenceContext?): Element? {
        if (ctx == null) return null

        val feature = registry.registerFeature(ctx)
        visitReferenceTyping(ctx.referenceTyping())?.let {
            ParseUtil.addRelationship(feature, it as Relationship)
        }

        return feature
    }

    protected fun visitReferenceTyping(ctx: SysmlParserParser.ReferenceTypingContext?): Element? {
        if (ctx == null) return null

        val featureTyping = registry.registerFeatureTyping(ctx)
//        registry.addReferenceAssignment(
//            ReferenceAssignment(
//                featureTyping,
//                "type",
//                ctx.qualifiedName().text,
//                Type::class
//            )
//        ) TODO

        return featureTyping
    }

    protected fun visitSelfReferenceExpression(ctx: SysmlParserParser.SelfReferenceExpressionContext?): Element? {
        if (ctx == null) return null

        val featureReferenceExpression = registry.registerFeatureReferenceExpression(ctx)
        visitSelfReferenceMember(ctx.selfReferenceMember())?.let {
            ParseUtil.addRelationship(featureReferenceExpression, it as Relationship)
        }

        return featureReferenceExpression
    }

    protected fun visitSelfReferenceMember(ctx: SysmlParserParser.SelfReferenceMemberContext?): Element? {
        if (ctx == null) return null

        val returnParameterMembership = registry.registerReturnParameterMembership(ctx)
        visitEmptyFeature(ctx.emptyFeature())?.let {
            ParseUtil.addRelatedElement(returnParameterMembership, it)
        }

        return returnParameterMembership
    }

    protected fun visitEmptyFeature(ctx: SysmlParserParser.EmptyFeatureContext?): Element? {
        if (ctx == null) return null
        return registry.registerFeature(ctx)
    }

    protected fun visitRelationalExpression(ctx: SysmlParserParser.RelationalExpressionContext?): Element? {
        if (ctx == null) return null

        var relationalExpression = visitRangeExpression(ctx.rangeExpression()[0])
        for (i in 0 until ctx.relationalOperator().size) {
            val newExpression = registry.registerOperatorExpression(ctx)
            newExpression.argument.add(relationalExpression as Expression)
            newExpression.operator = ctx.relationalOperator()[i].text
            newExpression.argument.add(visitRangeExpression(ctx.rangeExpression()[i + 1]) as Expression)
            relationalExpression = newExpression
        }

        return relationalExpression
    }

    protected fun visitRelationalOperator(ctx: SysmlParserParser.RelationalOperatorContext?): Element? {
        TODO()
    }

    protected fun visitRangeExpression(ctx: SysmlParserParser.RangeExpressionContext?): Element? {
        if (ctx == null) return null

        var rangeExpression = visitAdditiveExpression(ctx.additiveExpression()[0])
        val operands: MutableList<Expression> = mutableListOf()
        for (i in 1 until ctx.additiveExpression().size) {
            operands.add(visitAdditiveExpression(ctx.additiveExpression()[i]) as Expression)
        }
        rangeExpression = addBinaryExpression(ctx, rangeExpression as Expression, "..", operands)

        return rangeExpression
    }

    protected fun visitAdditiveExpression(ctx: SysmlParserParser.AdditiveExpressionContext?): Element? {
        if (ctx == null) return null

        var additiveExpression = visitMultiplicativeExpression(ctx.multiplicativeExpression()[0])
        for (i in 0 until ctx.additiveOperator().size) {
            val newExpression = registry.registerOperatorExpression(ctx)
            newExpression.argument.add(additiveExpression as Expression)
            newExpression.operator = ctx.additiveOperator()[i].text
            newExpression.argument.add(visitMultiplicativeExpression(ctx.multiplicativeExpression()[i + 1]) as Expression)
            additiveExpression = newExpression
        }

        return additiveExpression
    }

    protected fun visitAdditiveOperator(ctx: SysmlParserParser.AdditiveOperatorContext?): Element? {
        TODO()
    }

    protected fun visitMultiplicativeExpression(ctx: SysmlParserParser.MultiplicativeExpressionContext?): Element? {
        if (ctx == null) return null

        var multiplicativeExpression = visitExponentiationExpression(ctx.exponentiationExpression()[0])
        for (i in 0 until ctx.multiplicativeOperator().size) {
            val newExpression = registry.registerOperatorExpression(ctx)
            newExpression.argument.add(multiplicativeExpression as Expression)
            newExpression.operator = ctx.multiplicativeOperator()[i].text
            newExpression.argument.add(visitExponentiationExpression(ctx.exponentiationExpression()[i + 1]) as Expression)
            multiplicativeExpression = newExpression
        }

        return multiplicativeExpression
    }

    protected fun visitMultiplicativeOperator(ctx: SysmlParserParser.MultiplicativeOperatorContext?): Element? {
        TODO()
    }

    protected fun visitExponentiationExpression(ctx: SysmlParserParser.ExponentiationExpressionContext?): Element? {
        if (ctx == null) return null

        var exponentiationExpression = visitUnaryExpression(ctx.unaryExpression())
        ctx.exponentiationOperator()?.let {
            val newExpression = registry.registerOperatorExpression(ctx)
            newExpression.argument.add(exponentiationExpression as Expression)
            newExpression.operator = ctx.exponentiationOperator().text
            newExpression.argument.add(visitExponentiationExpression(ctx.exponentiationExpression) as Expression)
            exponentiationExpression = newExpression
        }

        return exponentiationExpression
    }

    protected fun visitExponentiationOperator(ctx: SysmlParserParser.ExponentiationOperatorContext?): Element? {
        TODO()
    }

    protected fun visitUnaryExpression(ctx: SysmlParserParser.UnaryExpressionContext?): Element? {
        if (ctx == null) return null

        var unaryExpression = visitExtentExpression(ctx.extentExpression())
        ctx.unaryOperator()?.let {
            val newExpression = registry.registerOperatorExpression(ctx)
            newExpression.operator = ctx.unaryOperator().text
            newExpression.argument.add(unaryExpression as Expression)
            unaryExpression = newExpression
        }

        return unaryExpression
    }

    protected fun visitUnaryOperator(ctx: SysmlParserParser.UnaryOperatorContext?): Element? {
        TODO()
    }

    protected fun visitExtentExpression(ctx: SysmlParserParser.ExtentExpressionContext?): Element? {
        if (ctx == null) return null

        ctx.typeResultMember()?.let {
            val extentExpression = registry.registerOperatorExpression(ctx)
            extentExpression.operator = "all"
            visitTypeResultMember(ctx.typeResultMember)?.let {
                ParseUtil.addRelationship(extentExpression, it as Relationship)
            }
            return extentExpression
        }

        return visitPrimaryExpression(ctx.primaryExpression())
    }

    protected fun visitPrimaryExpression(ctx: SysmlParserParser.PrimaryExpressionContext?): Element? {
        if (ctx == null) return null

        var primaryExpression = visitBaseExpression(ctx.baseExpression()) as Expression
        var index = 1
        while (index < ctx.children.size) {
            when (ctx.children[index].text) {
                "." -> {
                    when (val tree = ctx.children[index + 1]) {
                        is SysmlParserParser.FeatureChainMemberContext -> {
                            val newExpression = registry.registerFeatureChainExpression(ctx)
                            newExpression.argument.add(primaryExpression)
                            visitFeatureChainMember(tree, ctx.baseExpression())?.let {
                                ParseUtil.addRelationship(newExpression, it as Relationship)
                            }
                            primaryExpression = newExpression
                            index += 2
                        }
                        is SysmlParserParser.BodyExpressionContext -> {
                            val newExpression = registry.registerCollectExpression(ctx)
                            newExpression.argument.add(primaryExpression)
                            newExpression.argument.add(visitBodyExpression(tree) as Expression)
                            primaryExpression = newExpression
                            index += 2
                        }
                    }
                }
                "#" -> {
                    val newExpression = registry.registerOperatorExpression(ctx)
                    newExpression.argument.add(primaryExpression)
                    newExpression.operator = "#"
                    newExpression.argument.add(visitSequenceExpression(ctx.children[index + 2] as SysmlParserParser.SequenceExpressionContext) as Expression)
                    primaryExpression = newExpression
                    index += 4
                }
                "[" -> {
                    val newExpression = registry.registerOperatorExpression(ctx)
                    newExpression.argument.add(primaryExpression)
                    newExpression.operator = "["
                    newExpression.argument.add(visitSequenceExpression(ctx.children[index + 1] as SysmlParserParser.SequenceExpressionContext) as Expression)
                    primaryExpression = newExpression
                    index += 4
                }
                "->" -> {
                    val newExpression = registry.registerInvocationExpression(ctx)
                    newExpression.argument.add(primaryExpression)
                    visitReferenceTyping(ctx.children[index + 1] as SysmlParserParser.ReferenceTypingContext)?.let {
                        ParseUtil.addRelationship(newExpression, it as Relationship)
                    }
                    when (val tree = ctx.children[index + 2]) {
                        is SysmlParserParser.BodyExpressionContext -> newExpression.argument.add(visitBodyExpression(tree) as Expression)
                        is SysmlParserParser.FunctionReferenceExpressionContext -> newExpression.argument.add(visitFunctionReferenceExpression(tree) as Expression)
                        is SysmlParserParser.ArgumentListContext -> visitArgumentList(tree, newExpression)
                    }
                    primaryExpression = newExpression
                    index += 3
                }
                ".?" -> {
                    val newExpression = registry.registerSelectExpression(ctx)
                    newExpression.argument.add(primaryExpression)
                    newExpression.argument.add(visitBodyExpression(ctx.children[index + 1] as SysmlParserParser.BodyExpressionContext) as Expression)
                    primaryExpression = newExpression
                    index += 2
                }
            }
        }

        return primaryExpression
    }

    protected fun visitFunctionReferenceExpression(ctx: SysmlParserParser.FunctionReferenceExpressionContext?): Element? {
        if (ctx == null) return null

        val featureReferenceExpression = registry.registerFeatureReferenceExpression(ctx)
        visitFunctionReferenceMember(ctx.functionReferenceMember())?.let {
            ParseUtil.addRelationship(featureReferenceExpression, it as Relationship)
        }

        return featureReferenceExpression
    }

    protected fun visitFunctionReferenceMember(ctx: SysmlParserParser.FunctionReferenceMemberContext?): Element? {
        if (ctx == null) return null

        val featureMembership = registry.registerFeatureMembership(ctx)
        visitFunctionReference(ctx.functionReference())?.let {
            ParseUtil.addRelatedElement(featureMembership, it)
        }

        return featureMembership
    }

    protected fun visitFunctionReference(ctx: SysmlParserParser.FunctionReferenceContext?): Element? {
        if (ctx == null) return null

        val expression = registry.registerExpression(ctx)
        visitReferenceTyping(ctx.referenceTyping())?.let {
            ParseUtil.addRelationship(expression, it as Relationship)
        }

        return expression
    }

    protected fun visitFeatureChainMember(ctx: SysmlParserParser.FeatureChainMemberContext?, targetCtx: ParserRuleContext? = null): Element? {
        if (ctx == null) return null

        val membership = registry.registerMembership(ctx)

        if (ctx.qualifiedName() != null) {
            registry.addReferenceAssignment(
                ReferenceAssignment(
                    registry.getDecl(membership)!!,
                    "memberElement",
                    ctx.qualifiedName().text,
                    Element::class,
                    targetCtx?.text?.removeSuffix(".")
                ), ctx
            )
        } else {
            return visitOwnedFeatureChainMember(ctx.ownedFeatureChainMember(), targetCtx)
        }

        return membership
    }

    protected fun visitOwnedFeatureChainMember(ctx: SysmlParserParser.OwnedFeatureChainMemberContext?, targetCtx: ParserRuleContext? = null): Element? {
        if (ctx == null) return null

        val owningMembership = registry.registerOwningMembership(ctx)

        visitOwnedFeatureChain(ctx.ownedFeatureChain(), targetCtx)?.let { ParseUtil.addRelatedElement(owningMembership, it) }

        return owningMembership
    }

    protected fun visitBaseExpression(ctx: SysmlParserParser.BaseExpressionContext?): Element? {
        if (ctx == null) return null
        return when {
            ctx.nullExpression() != null -> visitNullExpression(ctx.nullExpression())
            ctx.literalExpression() != null -> visitLiteralExpression(ctx.literalExpression())
            ctx.featureReferenceExpression() != null -> visitFeatureReferenceExpression(ctx.featureReferenceExpression())
            ctx.metadataAccessExpression() != null -> visitMetadataAccessExpression(ctx.metadataAccessExpression())
            ctx.invocationExpression() != null -> visitInvocationExpression(ctx.invocationExpression())
            ctx.bodyExpression() != null -> visitBodyExpression(ctx.bodyExpression())
            ctx.sequenceExpression() != null -> visitSequenceExpression(ctx.sequenceExpression())
            else -> throw ParsingException("visitBaseExpression", ctx, registry.file.name)
        }
    }

    protected fun visitBodyExpression(ctx: SysmlParserParser.BodyExpressionContext?): Element? {
        if (ctx == null) return null

        val featureReferenceExpression = registry.registerFeatureReferenceExpression(ctx)
        visitExpressionBodyMember(ctx.expressionBodyMember())?.let {
            ParseUtil.addRelationship(featureReferenceExpression, it as Relationship)
        }

        return featureReferenceExpression
    }

    protected fun visitExpressionBodyMember(ctx: SysmlParserParser.ExpressionBodyMemberContext?): Element? {
        if (ctx == null) return null

        val featureMembership = registry.registerFeatureMembership(ctx)
        visitExpressionBody(ctx.expressionBody())?.let {
            ParseUtil.addRelatedElement(featureMembership, it)
        }

        return featureMembership
    }

    protected abstract fun visitExpressionBody(ctx: ExpressionBodyContext?): Element?

    protected fun visitBodyParameterMember(ctx: SysmlParserParser.BodyParameterMemberContext?): Element? {
        TODO()
    }

    protected fun visitBodyParameter(ctx: SysmlParserParser.BodyParameterContext?): Element? {
        TODO()
    }

    protected fun visitSequenceExpression(ctx: SysmlParserParser.SequenceExpressionContext?): Element? {
        if (ctx == null) return null

        var sequenceExpression = visitOwnedExpression(ctx.ownedExpression())
        ctx.sequenceExpression?.let {
            val newExpression = registry.registerOperatorExpression(ctx)
            newExpression.argument.add(sequenceExpression as Expression)
            newExpression.operator = ","
            newExpression.argument.add(visitSequenceExpression(ctx.sequenceExpression) as Expression)
            sequenceExpression = newExpression
        }

        return sequenceExpression
    }

    protected fun visitFeatureReferenceExpression(ctx: SysmlParserParser.FeatureReferenceExpressionContext?): Element? {
        if (ctx == null) return null

        val featureReferenceExpression = registry.registerFeatureReferenceExpression(ctx)
        visitFeatureReferenceMember(ctx.featureReferenceMember())?.let {
            ParseUtil.addRelationship(featureReferenceExpression, it as Relationship)
        }

        return featureReferenceExpression
    }

    protected fun visitFeatureReferenceMember(ctx: SysmlParserParser.FeatureReferenceMemberContext?): Element? {
        if (ctx == null) return null

        val featureMembership = registry.registerFeatureMembership(ctx)
        registry.addReferenceAssignment(
            ReferenceAssignment(
                registry.getDecl(featureMembership)!!,
                "memberElement",
                ctx.qualifiedName().text,
                Feature::class
            ), ctx
        )

        return featureMembership
    }

    protected fun visitMetadataAccessExpression(ctx: SysmlParserParser.MetadataAccessExpressionContext?): Element? {
        if (ctx == null) return null

        val metadataAccessExpression = registry.registerMetadataAccessExpression(ctx)
        registry.addReferenceAssignment(
            ReferenceAssignment(
                registry.getDecl(metadataAccessExpression)!!,
                "referencedElement",
                ctx.qualifiedName().text,
                Element::class
            ), ctx
        )

        return metadataAccessExpression
    }

    protected fun visitInvocationExpression(ctx: SysmlParserParser.InvocationExpressionContext?): Element? {
        if (ctx == null) return null

        val invocationExpression = registry.registerInvocationExpression(ctx)
        visitOwnedFeatureTyping(ctx.ownedFeatureTyping)?.let {
            ParseUtil.addRelationship(invocationExpression, it as Relationship)
        }
        visitArgumentList(ctx.argumentList(), invocationExpression)

        return invocationExpression
    }

    protected fun visitOwnedFeatureTyping(ctx: SysmlParserParser.OwnedFeatureTypingContext?): Element? {
        if (ctx == null) return null

        val featureTyping = registry.registerFeatureTyping(ctx)

        if (ctx.qualifiedName() != null) {
            registry.addReferenceAssignment(
                FeatureTypingAssignment(
                    registry.getDecl(featureTyping)!!,
                    typeName = ctx.qualifiedName().text
                ), ctx
            )
        } else {
            ParseUtil.addRelatedElement(featureTyping, visitOwnedFeatureChain(ctx.ownedFeatureChain())!!)
        }

        return featureTyping
    }

    /**
     * @param needReference 处理带有featureChain的特化时会连带处理featureChain，不添加额外的ReferenceAssignment
     */
    protected fun visitOwnedFeatureChain(
        ctx: SysmlParserParser.OwnedFeatureChainContext?,
        targetCtx: ParserRuleContext? = null,
        needReference: Boolean = true
    ): Element? {
        if (ctx == null) return null
        val feature = registry.registerFeature(ctx)
        if (needReference) {
            registry.addReferenceAssignment(
                FeatureChainAssignment(
                    registry.getDecl(feature)!!,
                    targetCtx?.text?.removeSuffix(".")
                ), ctx
            )
        }
        visitFeatureChain(ctx.featureChain(), feature)
        return feature
    }

    protected fun visitFeatureChain(ctx: SysmlParserParser.FeatureChainContext?, feature: Feature) {
        ctx!!.ownedRelationship.forEach {
            ParseUtil.addRelationship(feature, visitOwnedFeatureChaining(it) as Relationship)
        }
    }

    protected fun visitOwnedFeatureChaining(ctx: SysmlParserParser.OwnedFeatureChainingContext?): Element? {
        if (ctx == null) return null
        val featureChaining = registry.registerFeatureChaining(ctx)
        featureChaining.chainingFeature.declaredName = ctx.qualifiedName().text
        return featureChaining
    }

    protected fun visitArgumentList(ctx: SysmlParserParser.ArgumentListContext?, expression: Expression) {
        if (ctx == null) return

        // TODO: Is it necessary to enter its namespace whenever encountering an LBRACE?
        registry.enterNamespace(expression)
        visitPositionalArgumentList(ctx.positionalArgumentList(), expression)
        visitNamedArgumentList(ctx.namedArgumentList(), expression)
        registry.exitNamespace(ctx)
    }

    protected fun visitPositionalArgumentList(ctx: SysmlParserParser.PositionalArgumentListContext?, expression: Expression) {
        if (ctx == null) return

        ctx.argumentMember().forEach { argumentMemberContext ->
            visitArgumentMember(argumentMemberContext)?.let {
                ParseUtil.addRelationship(expression, it as Relationship)
            }
        }
    }

    protected fun visitArgumentMember(ctx: SysmlParserParser.ArgumentMemberContext?): Element? {
        if (ctx == null) return null

        val parameterMembership = registry.registerParameterMembership(ctx)
        visitArgument(ctx.argument())?.let {
            ParseUtil.addRelatedElement(parameterMembership, it)
        }

        return parameterMembership
    }

    protected fun visitArgument(ctx: SysmlParserParser.ArgumentContext?): Element? {
        if (ctx == null) return null

        val feature = registry.registerFeature(ctx)
        visitArgumentValue(ctx.argumentValue())?.let {
            ParseUtil.addRelationship(feature, it as Relationship)
        }

        return feature
    }

    protected fun visitNamedArgumentList(ctx: SysmlParserParser.NamedArgumentListContext?, expression: Expression) {
        if (ctx == null) return

        ctx.namedArgumentMember().forEach { namedArgumentMemberContext ->
            visitNamedArgumentMember(namedArgumentMemberContext)?.let {
                ParseUtil.addRelationship(expression, it as Relationship)
            }
        }
    }

    protected fun visitNamedArgumentMember(ctx: SysmlParserParser.NamedArgumentMemberContext?): Element? {
        if (ctx == null) return null

        val parameterMembership = registry.registerParameterMembership(ctx)
        visitNamedArgument(ctx.namedArgument())?.let {
            ParseUtil.addRelatedElement(parameterMembership, it)
        }

        return parameterMembership
    }

    protected fun visitNamedArgument(ctx: SysmlParserParser.NamedArgumentContext?): Element? {
        if (ctx == null) return null

        val feature = registry.registerFeature(ctx)
        visitParameterRedefinition(ctx.parameterRedefinition())?.let {
            ParseUtil.addRelationship(feature, it as Relationship)
        }
        visitArgumentValue(ctx.argumentValue())?.let {
            ParseUtil.addRelationship(feature, it as Relationship)
        }

        return feature
    }

    protected fun visitParameterRedefinition(ctx: SysmlParserParser.ParameterRedefinitionContext?): Element? {
        if (ctx == null) return null

        val redefinition = registry.registerRedefinition(ctx)
        registry.addReferenceAssignment(
            RedefineAssignment(
                registry.getDecl(redefinition)!!,
                redefinedFeatureName = ctx.qualifiedName().text
            ), ctx
        )

        return redefinition
    }

    protected fun visitArgumentValue(ctx: SysmlParserParser.ArgumentValueContext?): Element? {
        if (ctx == null) return null

        val featureValue = registry.registerFeatureValue(ctx)
        visitOwnedExpression(ctx.ownedExpression())?.let {
            ParseUtil.addRelatedElement(featureValue, it)
        }

        return featureValue
    }

    protected fun visitNullExpression(ctx: SysmlParserParser.NullExpressionContext?): Element? {
        if (ctx == null) return null
        return registry.registerNullExpression(ctx)
    }

    protected fun visitLiteralExpression(ctx: SysmlParserParser.LiteralExpressionContext?): Element? {
        if (ctx == null) return null
        return when {
            ctx.literalBoolean() != null -> visitLiteralBoolean(ctx.literalBoolean())
            ctx.literalString() != null -> visitLiteralString(ctx.literalString())
            ctx.literalInteger() != null -> visitLiteralInteger(ctx.literalInteger())
            ctx.literalReal() != null -> visitLiteralReal(ctx.literalReal())
            ctx.literalInfinity() != null -> visitLiteralInfinity(ctx.literalInfinity())
            else -> throw ParsingException("visitLiteralExpression", ctx, registry.file.name)
        }
    }

    protected fun visitLiteralBoolean(ctx: SysmlParserParser.LiteralBooleanContext?): Element? {
        if (ctx == null) return null
        val literalBoolean = registry.registerLiteralBoolean(ctx)
        if (ctx.booleanValue().TRUE() != null)
            literalBoolean.value = true
        else
            literalBoolean.value = false
        return literalBoolean
    }

    protected fun visitLiteralString(ctx: SysmlParserParser.LiteralStringContext?): Element? {
        if (ctx == null) return null
        val literalString = registry.registerLiteralString(ctx)
        literalString.value = ctx.STRING_VALUE().text
        return literalString
    }

    protected fun visitLiteralInteger(ctx: SysmlParserParser.LiteralIntegerContext?): Element? {
        if (ctx == null) return null
        val literalInteger = registry.registerLiteralInteger(ctx)
        literalInteger.value = ctx.DECIMAL_VALUE().text.toInt()
        return literalInteger
    }

    protected fun visitLiteralReal(ctx: SysmlParserParser.LiteralRealContext?): Element? {
        if (ctx == null) return null
        val literalRational = registry.registerLiteralRational(ctx)
        literalRational.value = ctx.realValue().text.toDouble()
        return literalRational
    }

    protected fun visitLiteralInfinity(ctx: SysmlParserParser.LiteralInfinityContext?): Element? {
        if (ctx == null) return null
        val literalInfinity = registry.registerLiteralInfinity(ctx)
        return literalInfinity
    }
}