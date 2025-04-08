package org.wse.modelcopilot.util.text2modelparser.sysmlv2

import org.antlr.v4.runtime.ParserRuleContext
import org.wse.modelcopilot.metamodel.generated.kerml.elements.Element
import org.wse.modelcopilot.metamodel.generated.kerml.elements.Expression
import org.wse.modelcopilot.metamodel.generated.kerml.elements.Feature
import org.wse.modelcopilot.metamodel.generated.kerml.elements.Relationship
import org.wse.modelcopilot.text2modelparser.SysmlParserParser
import org.wse.modelcopilot.util.text2modelparser.base.ParseUtil
import org.wse.modelcopilot.util.text2modelparser.base.finder.RedefineAssignment
import org.wse.modelcopilot.util.text2modelparser.base.finder.ReferenceAssignment
import org.wse.modelcopilot.util.text2modelparser.exceptions.ParsingException

/**
 * Expression相关文法的visitor
 */

internal fun SysMLV2Visitor.Companion.visitOwnedExpressionMember(ctx: SysmlParserParser.OwnedExpressionMemberContext?): Element? {
    if (ctx == null) return null

    val featureMembership = registry.registerFeatureMembership(ctx)
    visitOwnedExpression(ctx.ownedExpression())?.let {
        ParseUtil.addRelatedElement(featureMembership, it)
    }

    return featureMembership
}

internal fun SysMLV2Visitor.Companion.visitOwnedExpression(ctx: SysmlParserParser.OwnedExpressionContext?): Element? {
    if (ctx == null) return null

    return visitConditionalExpression(ctx.conditionalExpression())
}

internal fun SysMLV2Visitor.Companion.visitOwnedExpressionReference(ctx: SysmlParserParser.OwnedExpressionReferenceContext?): Element? {
    if (ctx == null) return null

    val featureReferenceExpression = registry.registerFeatureReferenceExpression(ctx)
    visitOwnedExpressionMember(ctx.ownedExpressionMember())?.let {
        ParseUtil.addRelationship(featureReferenceExpression, it as Relationship)
    }

    return featureReferenceExpression
}

internal fun SysMLV2Visitor.Companion.visitConditionalExpression(ctx: SysmlParserParser.ConditionalExpressionContext?): Element? {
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

internal fun SysMLV2Visitor.Companion.visitConditionalOperator(ctx: SysmlParserParser.ConditionalOperatorContext?): Element? {
    TODO()
}

//TODO 函数中的参数ctx是为了添加行号信息添加的 可能需要修改
internal fun SysMLV2Visitor.Companion.addBinaryExpression(
    ctx: ParserRuleContext,
    baseExpression: Expression,
    operator: String,
    operands: MutableList<Expression>
): Expression {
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

internal fun SysMLV2Visitor.Companion.visitNullCoalescingExpression(ctx: SysmlParserParser.NullCoalescingExpressionContext?): Element? {
    if (ctx == null) return null

    var nullCoalescingExpression = visitImpliesExpression(ctx.impliesExpression())
    val operands: MutableList<Expression> = mutableListOf()
    for (reference in ctx.impliesExpressionReference()) {
        operands.add(visitImpliesExpressionReference(reference) as Expression)
    }

    nullCoalescingExpression = addBinaryExpression(ctx, nullCoalescingExpression as Expression, "??", operands)

    return nullCoalescingExpression
}

internal fun SysMLV2Visitor.Companion.visitNullCoalescingOperator(ctx: SysmlParserParser.NullCoalescingOperatorContext?): Element? {
    TODO()
}

internal fun SysMLV2Visitor.Companion.visitImpliesExpressionReference(ctx: SysmlParserParser.ImpliesExpressionReferenceContext?): Element? {
    if (ctx == null) return null

    val featureReferenceExpression = registry.registerFeatureReferenceExpression(ctx)
    visitImpliesExpressionMember(ctx.impliesExpressionMember())?.let {
        ParseUtil.addRelationship(featureReferenceExpression, it as Relationship)
    }

    return featureReferenceExpression
}

internal fun SysMLV2Visitor.Companion.visitImpliesExpressionMember(ctx: SysmlParserParser.ImpliesExpressionMemberContext?): Element? {
    if (ctx == null) return null

    val featureMembership = registry.registerFeatureMembership(ctx)
    visitImpliesExpression(ctx.impliesExpression())?.let {
        ParseUtil.addRelatedElement(featureMembership, it)
    }

    return featureMembership
}

internal fun SysMLV2Visitor.Companion.visitImpliesExpression(ctx: SysmlParserParser.ImpliesExpressionContext?): Element? {
    if (ctx == null) return null

    var impliesExpression = visitOrExpression(ctx.orExpression())
    val operands: MutableList<Expression> = mutableListOf()
    for (reference in ctx.orExpressionReference()) {
        operands.add(visitOrExpressionReference(reference) as Expression)
    }

    impliesExpression = addBinaryExpression(ctx, impliesExpression as Expression, "implies", operands)

    return impliesExpression
}

internal fun SysMLV2Visitor.Companion.visitImpliesOperator(ctx: SysmlParserParser.ImpliesOperatorContext?): Element? {
    TODO()
}

internal fun SysMLV2Visitor.Companion.visitOrExpressionReference(ctx: SysmlParserParser.OrExpressionReferenceContext?): Element? {
    if (ctx == null) return null

    val featureReferenceExpression = registry.registerFeatureReferenceExpression(ctx)
    visitOrExpressionMember(ctx.orExpressionMember())?.let {
        ParseUtil.addRelationship(featureReferenceExpression, it as Relationship)
    }

    return featureReferenceExpression
}

internal fun SysMLV2Visitor.Companion.visitOrExpressionMember(ctx: SysmlParserParser.OrExpressionMemberContext?): Element? {
    if (ctx == null) return null

    val featureMembership = registry.registerFeatureMembership(ctx)
    visitOrExpression(ctx.orExpression())?.let {
        ParseUtil.addRelatedElement(featureMembership, it)
    }

    return featureMembership
}

internal fun SysMLV2Visitor.Companion.visitOrExpression(ctx: SysmlParserParser.OrExpressionContext?): Element? {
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

internal fun SysMLV2Visitor.Companion.visitOrOperator(ctx: SysmlParserParser.OrOperatorContext?): Element? {
    TODO()
}

internal fun SysMLV2Visitor.Companion.visitConditionalOrOperator(ctx: SysmlParserParser.ConditionalOrOperatorContext?): Element? {
    TODO()
}

internal fun SysMLV2Visitor.Companion.visitXorExpressionReference(ctx: SysmlParserParser.XorExpressionReferenceContext?): Element? {
    if (ctx == null) return null

    val featureReferenceExpression = registry.registerFeatureReferenceExpression(ctx)
    visitXorExpressionMember(ctx.xorExpressionMember())?.let {
        ParseUtil.addRelationship(featureReferenceExpression, it as Relationship)
    }

    return featureReferenceExpression
}

internal fun SysMLV2Visitor.Companion.visitXorExpressionMember(ctx: SysmlParserParser.XorExpressionMemberContext?): Element? {
    if (ctx == null) return null

    val featureMembership = registry.registerFeatureMembership(ctx)
    visitXorExpression(ctx.xorExpression())?.let {
        ParseUtil.addRelatedElement(featureMembership, it)
    }

    return featureMembership
}

internal fun SysMLV2Visitor.Companion.visitXorExpression(ctx: SysmlParserParser.XorExpressionContext?): Element? {
    if (ctx == null) return null

    var xorExpression = visitAndExpression(ctx.andExpression()[0])
    val operands: MutableList<Expression> = mutableListOf()
    for (i in 0 until ctx.xorOperator().size) {
        operands.add(visitAndExpression(ctx.andExpression()[i + 1]) as Expression)
    }
    xorExpression = addBinaryExpression(ctx, xorExpression as Expression, "xor", operands)

    return xorExpression
}

internal fun SysMLV2Visitor.Companion.visitXorOperator(ctx: SysmlParserParser.XorOperatorContext?): Element? {
    TODO()
}

internal fun SysMLV2Visitor.Companion.visitAndExpression(ctx: SysmlParserParser.AndExpressionContext?): Element? {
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

internal fun SysMLV2Visitor.Companion.visitAndOperator(ctx: SysmlParserParser.AndOperatorContext?): Element? {
    TODO()
}

internal fun SysMLV2Visitor.Companion.visitConditionalAndOperator(ctx: SysmlParserParser.ConditionalAndOperatorContext?): Element? {
    TODO()
}

internal fun SysMLV2Visitor.Companion.visitEqualityExpressionReference(ctx: SysmlParserParser.EqualityExpressionReferenceContext?): Element? {
    if (ctx == null) return null

    val featureReferenceExpression = registry.registerFeatureReferenceExpression(ctx)
    ParseUtil.addRelationship(
        featureReferenceExpression,
        visitEqualityExpressionMember(ctx.equalityExpressionMember()) as Relationship
    )

    return featureReferenceExpression
}

internal fun SysMLV2Visitor.Companion.visitEqualityExpressionMember(ctx: SysmlParserParser.EqualityExpressionMemberContext?): Element? {
    if (ctx == null) return null

    val featureMembership = registry.registerFeatureMembership(ctx)
    visitEqualityExpression(ctx.equalityExpression())?.let { ParseUtil.addRelatedElement(featureMembership, it) }

    return featureMembership
}

internal fun SysMLV2Visitor.Companion.visitEqualityExpression(ctx: SysmlParserParser.EqualityExpressionContext?): Element? {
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

internal fun SysMLV2Visitor.Companion.visitEqualityOperator(ctx: SysmlParserParser.EqualityOperatorContext?): Element? {
    TODO()
}

internal fun SysMLV2Visitor.Companion.visitClassificationExpression(ctx: SysmlParserParser.ClassificationExpressionContext?): Element? {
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

internal fun SysMLV2Visitor.Companion.visitClassificationTestOperator(ctx: SysmlParserParser.ClassificationTestOperatorContext?): Element? {
    TODO()
}

internal fun SysMLV2Visitor.Companion.visitMetaClassificationTestOperator(ctx: SysmlParserParser.MetaClassificationTestOperatorContext?): Element? {
    TODO()
}

internal fun SysMLV2Visitor.Companion.visitCastOperator(ctx: SysmlParserParser.CastOperatorContext?): Element? {
    TODO()
}

internal fun SysMLV2Visitor.Companion.visitMetaCastOperator(ctx: SysmlParserParser.MetaCastOperatorContext?): Element? {
    TODO()
}

internal fun SysMLV2Visitor.Companion.visitMetadataReference(ctx: SysmlParserParser.MetadataReferenceContext?): Element? {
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

internal fun SysMLV2Visitor.Companion.visitTypeReferenceMember(ctx: SysmlParserParser.TypeReferenceMemberContext?): Element? {
    if (ctx == null) return null

    val featureMembership = registry.registerFeatureMembership(ctx)
    visitTypeReference(ctx.typeReference())?.let {
        ParseUtil.addRelatedElement(featureMembership, it)
    }

    return featureMembership
}

internal fun SysMLV2Visitor.Companion.visitTypeResultMember(ctx: SysmlParserParser.TypeResultMemberContext?): Element? {
    if (ctx == null) return null

    val returnParameterMemberShip = registry.registerReturnParameterMembership(ctx)
    visitTypeReference(ctx.typeReference())?.let {
        ParseUtil.addRelatedElement(returnParameterMemberShip, it)
    }

    return returnParameterMemberShip
}

internal fun SysMLV2Visitor.Companion.visitTypeReference(ctx: SysmlParserParser.TypeReferenceContext?): Element? {
    if (ctx == null) return null

    val feature = registry.registerFeature(ctx)
    visitReferenceTyping(ctx.referenceTyping())?.let {
        ParseUtil.addRelationship(feature, it as Relationship)
    }

    return feature
}

internal fun SysMLV2Visitor.Companion.visitReferenceTyping(ctx: SysmlParserParser.ReferenceTypingContext?): Element? {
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

internal fun SysMLV2Visitor.Companion.visitSelfReferenceExpression(ctx: SysmlParserParser.SelfReferenceExpressionContext?): Element? {
    if (ctx == null) return null

    val featureReferenceExpression = registry.registerFeatureReferenceExpression(ctx)
    visitSelfReferenceMember(ctx.selfReferenceMember())?.let {
        ParseUtil.addRelationship(featureReferenceExpression, it as Relationship)
    }

    return featureReferenceExpression
}

internal fun SysMLV2Visitor.Companion.visitSelfReferenceMember(ctx: SysmlParserParser.SelfReferenceMemberContext?): Element? {
    if (ctx == null) return null

    val returnParameterMembership = registry.registerReturnParameterMembership(ctx)
    visitEmptyFeature(ctx.emptyFeature())?.let {
        ParseUtil.addRelatedElement(returnParameterMembership, it)
    }

    return returnParameterMembership
}

internal fun SysMLV2Visitor.Companion.visitEmptyFeature(ctx: SysmlParserParser.EmptyFeatureContext?): Element? {
    if (ctx == null) return null
    return registry.registerFeature(ctx)
}

internal fun SysMLV2Visitor.Companion.visitRelationalExpression(ctx: SysmlParserParser.RelationalExpressionContext?): Element? {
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

internal fun SysMLV2Visitor.Companion.visitRelationalOperator(ctx: SysmlParserParser.RelationalOperatorContext?): Element? {
    TODO()
}

internal fun SysMLV2Visitor.Companion.visitRangeExpression(ctx: SysmlParserParser.RangeExpressionContext?): Element? {
    if (ctx == null) return null

    var rangeExpression = visitAdditiveExpression(ctx.additiveExpression()[0])
    val operands: MutableList<Expression> = mutableListOf()
    for (i in 1 until ctx.additiveExpression().size) {
        operands.add(visitAdditiveExpression(ctx.additiveExpression()[i]) as Expression)
    }
    rangeExpression = addBinaryExpression(ctx, rangeExpression as Expression, "..", operands)

    return rangeExpression
}

internal fun SysMLV2Visitor.Companion.visitAdditiveExpression(ctx: SysmlParserParser.AdditiveExpressionContext?): Element? {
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

internal fun SysMLV2Visitor.Companion.visitAdditiveOperator(ctx: SysmlParserParser.AdditiveOperatorContext?): Element? {
    TODO()
}

internal fun SysMLV2Visitor.Companion.visitMultiplicativeExpression(ctx: SysmlParserParser.MultiplicativeExpressionContext?): Element? {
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

internal fun SysMLV2Visitor.Companion.visitMultiplicativeOperator(ctx: SysmlParserParser.MultiplicativeOperatorContext?): Element? {
    TODO()
}

internal fun SysMLV2Visitor.Companion.visitExponentiationExpression(ctx: SysmlParserParser.ExponentiationExpressionContext?): Element? {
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

internal fun SysMLV2Visitor.Companion.visitExponentiationOperator(ctx: SysmlParserParser.ExponentiationOperatorContext?): Element? {
    TODO()
}

internal fun SysMLV2Visitor.Companion.visitUnaryExpression(ctx: SysmlParserParser.UnaryExpressionContext?): Element? {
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

internal fun SysMLV2Visitor.Companion.visitUnaryOperator(ctx: SysmlParserParser.UnaryOperatorContext?): Element? {
    TODO()
}

internal fun SysMLV2Visitor.Companion.visitExtentExpression(ctx: SysmlParserParser.ExtentExpressionContext?): Element? {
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

internal fun SysMLV2Visitor.Companion.visitPrimaryExpression(ctx: SysmlParserParser.PrimaryExpressionContext?): Element? {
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
                    is SysmlParserParser.FunctionReferenceExpressionContext -> newExpression.argument.add(
                        visitFunctionReferenceExpression(tree) as Expression
                    )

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

internal fun SysMLV2Visitor.Companion.visitFunctionReferenceExpression(ctx: SysmlParserParser.FunctionReferenceExpressionContext?): Element? {
    if (ctx == null) return null

    val featureReferenceExpression = registry.registerFeatureReferenceExpression(ctx)
    visitFunctionReferenceMember(ctx.functionReferenceMember())?.let {
        ParseUtil.addRelationship(featureReferenceExpression, it as Relationship)
    }

    return featureReferenceExpression
}

internal fun SysMLV2Visitor.Companion.visitFunctionReferenceMember(ctx: SysmlParserParser.FunctionReferenceMemberContext?): Element? {
    if (ctx == null) return null

    val featureMembership = registry.registerFeatureMembership(ctx)
    visitFunctionReference(ctx.functionReference())?.let {
        ParseUtil.addRelatedElement(featureMembership, it)
    }

    return featureMembership
}

internal fun SysMLV2Visitor.Companion.visitFunctionReference(ctx: SysmlParserParser.FunctionReferenceContext?): Element? {
    if (ctx == null) return null

    val expression = registry.registerExpression(ctx)
    visitReferenceTyping(ctx.referenceTyping())?.let {
        ParseUtil.addRelationship(expression, it as Relationship)
    }

    return expression
}

internal fun SysMLV2Visitor.Companion.visitBaseExpression(ctx: SysmlParserParser.BaseExpressionContext?): Element? {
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

internal fun SysMLV2Visitor.Companion.visitBodyExpression(ctx: SysmlParserParser.BodyExpressionContext?): Element? {
    if (ctx == null) return null

    val featureReferenceExpression = registry.registerFeatureReferenceExpression(ctx)
    visitExpressionBodyMember(ctx.expressionBodyMember())?.let {
        ParseUtil.addRelationship(featureReferenceExpression, it as Relationship)
    }

    return featureReferenceExpression
}

internal fun SysMLV2Visitor.Companion.visitExpressionBodyMember(ctx: SysmlParserParser.ExpressionBodyMemberContext?): Element? {
    if (ctx == null) return null

    val featureMembership = registry.registerFeatureMembership(ctx)
    visitExpressionBody(ctx.expressionBody())?.let {
        ParseUtil.addRelatedElement(featureMembership, it)
    }

    return featureMembership
}

internal fun SysMLV2Visitor.Companion.visitBodyParameterMember(ctx: SysmlParserParser.BodyParameterMemberContext?): Element? {
    TODO()
}

internal fun SysMLV2Visitor.Companion.visitBodyParameter(ctx: SysmlParserParser.BodyParameterContext?): Element? {
    TODO()
}

internal fun SysMLV2Visitor.Companion.visitSequenceExpression(ctx: SysmlParserParser.SequenceExpressionContext?): Element? {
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

internal fun SysMLV2Visitor.Companion.visitFeatureReferenceExpression(ctx: SysmlParserParser.FeatureReferenceExpressionContext?): Element? {
    if (ctx == null) return null

    val featureReferenceExpression = registry.registerFeatureReferenceExpression(ctx)
    visitFeatureReferenceMember(ctx.featureReferenceMember())?.let {
        ParseUtil.addRelationship(featureReferenceExpression, it as Relationship)
    }

    return featureReferenceExpression
}

internal fun SysMLV2Visitor.Companion.visitFeatureReferenceMember(ctx: SysmlParserParser.FeatureReferenceMemberContext?): Element? {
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

internal fun SysMLV2Visitor.Companion.visitMetadataAccessExpression(ctx: SysmlParserParser.MetadataAccessExpressionContext?): Element? {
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

internal fun SysMLV2Visitor.Companion.visitInvocationExpression(ctx: SysmlParserParser.InvocationExpressionContext?): Element? {
    if (ctx == null) return null

    val invocationExpression = registry.registerInvocationExpression(ctx)
    visitOwnedFeatureTyping(ctx.ownedFeatureTyping)?.let {
        ParseUtil.addRelationship(invocationExpression, it as Relationship)
    }
    visitArgumentList(ctx.argumentList(), invocationExpression)

    return invocationExpression
}

internal fun SysMLV2Visitor.Companion.visitFeatureChain(ctx: SysmlParserParser.FeatureChainContext?, feature: Feature) {
    ctx!!.ownedRelationship.forEach {
        ParseUtil.addRelationship(feature, visitOwnedFeatureChaining(it) as Relationship)
    }
}

internal fun SysMLV2Visitor.Companion.visitArgumentList(
    ctx: SysmlParserParser.ArgumentListContext?,
    expression: Expression
) {
    if (ctx == null) return

    // TODO: Is it necessary to enter its namespace whenever encountering an LBRACE?
    registry.enterNamespace(expression)
    visitPositionalArgumentList(ctx.positionalArgumentList(), expression)
    visitNamedArgumentList(ctx.namedArgumentList(), expression)
    registry.exitNamespace(ctx)
}

internal fun SysMLV2Visitor.Companion.visitPositionalArgumentList(
    ctx: SysmlParserParser.PositionalArgumentListContext?,
    expression: Expression
) {
    if (ctx == null) return

    ctx.argumentMember().forEach { argumentMemberContext ->
        visitArgumentMember(argumentMemberContext)?.let {
            ParseUtil.addRelationship(expression, it as Relationship)
        }
    }
}

internal fun SysMLV2Visitor.Companion.visitNamedArgumentList(
    ctx: SysmlParserParser.NamedArgumentListContext?,
    expression: Expression
) {
    if (ctx == null) return

    ctx.namedArgumentMember().forEach { namedArgumentMemberContext ->
        visitNamedArgumentMember(namedArgumentMemberContext)?.let {
            ParseUtil.addRelationship(expression, it as Relationship)
        }
    }
}

internal fun SysMLV2Visitor.Companion.visitNamedArgumentMember(ctx: SysmlParserParser.NamedArgumentMemberContext?): Element? {
    if (ctx == null) return null

    val parameterMembership = registry.registerParameterMembership(ctx)
    visitNamedArgument(ctx.namedArgument())?.let {
        ParseUtil.addRelatedElement(parameterMembership, it)
    }

    return parameterMembership
}

internal fun SysMLV2Visitor.Companion.visitNamedArgument(ctx: SysmlParserParser.NamedArgumentContext?): Element? {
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

internal fun SysMLV2Visitor.Companion.visitParameterRedefinition(ctx: SysmlParserParser.ParameterRedefinitionContext?): Element? {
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

internal fun SysMLV2Visitor.Companion.visitNullExpression(ctx: SysmlParserParser.NullExpressionContext?): Element? {
    if (ctx == null) return null
    return registry.registerNullExpression(ctx)
}

internal fun SysMLV2Visitor.Companion.visitLiteralExpression(ctx: SysmlParserParser.LiteralExpressionContext?): Element? {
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

internal fun SysMLV2Visitor.Companion.visitLiteralBoolean(ctx: SysmlParserParser.LiteralBooleanContext?): Element? {
    if (ctx == null) return null
    val literalBoolean = registry.registerLiteralBoolean(ctx)
    literalBoolean.value = ctx.booleanValue().TRUE() != null
    return literalBoolean
}

internal fun SysMLV2Visitor.Companion.visitLiteralString(ctx: SysmlParserParser.LiteralStringContext?): Element? {
    if (ctx == null) return null
    val literalString = registry.registerLiteralString(ctx)
    literalString.value = ctx.STRING_VALUE().text
    return literalString
}

internal fun SysMLV2Visitor.Companion.visitLiteralInteger(ctx: SysmlParserParser.LiteralIntegerContext?): Element? {
    if (ctx == null) return null
    val literalInteger = registry.registerLiteralInteger(ctx)
    literalInteger.value = ctx.DECIMAL_VALUE().text.toInt()
    return literalInteger
}

internal fun SysMLV2Visitor.Companion.visitLiteralReal(ctx: SysmlParserParser.LiteralRealContext?): Element? {
    if (ctx == null) return null
    val literalRational = registry.registerLiteralRational(ctx)
    literalRational.value = ctx.realValue().text.toDouble()
    return literalRational
}

internal fun SysMLV2Visitor.Companion.visitLiteralInfinity(ctx: SysmlParserParser.LiteralInfinityContext?): Element? {
    if (ctx == null) return null
    val literalInfinity = registry.registerLiteralInfinity(ctx)
    return literalInfinity
}

