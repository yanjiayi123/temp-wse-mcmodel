package org.wse.modelcopilot.util.text2modelparser.text2mcmodel.kerml

import org.antlr.v4.runtime.tree.ParseTree
import org.wse.modelcopilot.text2modelparser.KerMLParserBaseVisitor
import org.wse.modelcopilot.text2modelparser.KerMLParserParser.*
import org.wse.modelcopilot.util.text2modelparser.base.ParseContext
import org.wse.modelcopilot.util.text2modelparser.mcmodel.*
import org.wse.modelcopilot.util.text2modelparser.text2ast.mcmodel.*

/// 对visit函数做一层封装，传入需要对其赋值的ast
open class KermlMCModelBaseBuilder : KerMLParserBaseVisitor<MCElement>() {
    // 可以使用双参数的入口
    fun visit(tree: ParseTree, element: MCElement? = null): MCElement {
        if (element == null) { // 没有传入element，直接使用原函数
            return super.visit(tree)
        }
        // 传入了element
        elementStack.addLast(element)
        try {
            return super.visit(tree) // antlr的单参visit分派
        } finally {
            elementStack.removeLast()
        }
    }

    private val elementStack = ArrayDeque<MCElement>()

    /// 实际的visitXXX函数中用来获取传入的ast
    protected fun currentElement(): MCElement? = elementStack.lastOrNull()

}

class KermlMCModelBuilder (
    private val parseContext : ParseContext
): KermlMCModelBaseBuilder() {
    override fun visitIdentification(ctx: IdentificationContext): MCElement {
        parseContext.logger.error("不应访问的规则", this::class)
        return super.visitIdentification(ctx)
    }

    override fun visitRelationshipBody(ctx: RelationshipBodyContext): MCElement {
        val relationship = currentElement() as MCRelationship
        ctx.relationshipOwnedElement().forEach {
            visit(it, relationship)
        }
        return relationship
    }

    override fun visitRelationshipOwnedElement(ctx: RelationshipOwnedElementContext): MCElement {
        val relationship = currentElement() as MCRelationship
        if (ctx.ownedRelatedElements() != null) {
            relationship.target = visit(ctx.ownedRelatedElements()) as MCElement
        } else {
            visit(ctx.ownedAnnotation(), relationship)
        }
        return relationship
    }

    override fun visitOwnedRelatedElements(ctx: OwnedRelatedElementsContext): MCElement {
        return visit(ctx.getChild(0))
    }

    /** Dependencies */
    override fun visitDependency(ctx: DependencyContext): MCElement {
        TODO()
    }

    /** Annotations */
    override fun visitAnnotation(ctx: AnnotationContext): MCElement {
        return MCAnnotation(
            parseContext = parseContext,
            cst = ctx,
            annotatedElement = MCReference(
                name = QualifiedName(ctx.qualifiedName().text),
                type = "Element",
                parseContext = parseContext,
                cst = ctx.qualifiedName()
            )
        )
    }

    override fun visitOwnedAnnotation(ctx: OwnedAnnotationContext): MCElement {
        val relationship = currentElement() as MCRelationship
        relationship.annotations.add(visit(ctx.annotatingElement) as MCAnnotatingElement)
        return relationship
    }

    override fun visitAnnotatingElement(ctx: AnnotatingElementContext): MCElement {
        return super.visitAnnotatingElement(ctx)
    }

    override fun visitComment(ctx: CommentContext): MCElement {
        val comment = MCAnnotatingElement(
            parseContext = parseContext,
            identification = ctx.identification()?.let { Identification(it) },
            cst = ctx,
            annotationType = AnnotatingElementType.COMMENT,
            body = ctx.body.text,
            locale = ctx.locale?.text
        )
        ctx.annotation().forEach {
            comment.annotations.add(visit(it) as MCAnnotation)
        }
        return comment
    }

    override fun visitDocumentation(ctx: DocumentationContext): MCElement {
        return MCAnnotatingElement(
            parseContext = parseContext,
            identification = ctx.identification()?.let { Identification(it) },
            cst = ctx,
            annotationType = AnnotatingElementType.DOCUMENTATION,
            body = ctx.body.text,
            locale = ctx.locale?.text
        )
    }

    override fun visitTextualRepresentation(ctx: TextualRepresentationContext): MCElement {
        return MCAnnotatingElement(
            parseContext = parseContext,
            identification = ctx.identification()?.let { Identification(it) },
            cst = ctx,
            annotationType = AnnotatingElementType.TEXTUAL_REPRESENTATION,
            body = ctx.body.text,
            language = ctx.language.text,
        )
    }

    /** Namespaces */
    override fun visitRootNamespace(ctx: RootNamespaceContext): MCElement {
        val rootNamespace = MCNamespace(
            parseContext = parseContext,
            cst = ctx,
            isRoot = true
        )
        ctx.namespaceBodyElement().forEach { visit(it, rootNamespace) }
        return rootNamespace
    }

    override fun visitNamespace(ctx: NamespaceContext): MCElement {
        val namespace = visit(ctx.namespaceDeclaration()) as MCNamespace
        ctx.prefixMetadataMember().forEach {
            TODO()
        }
        visit(ctx.namespaceBody(), namespace)

        parseContext.logger.info("namespace ${namespace.identification} created", this::class)

        return namespace
    }

    override fun visitNamespaceDeclaration(ctx: NamespaceDeclarationContext): MCElement {
        val namespace = MCNamespace(
            parseContext = parseContext,
            cst = ctx,
            identification = Identification(ctx.identification())
        )
        return namespace
    }

    override fun visitNamespaceBody(ctx: NamespaceBodyContext): MCElement {
        val namespace = currentElement() as MCNamespace
        ctx.namespaceBodyElement().forEach { visit(it, namespace) }
        return namespace
    }

    override fun visitNamespaceBodyElement(ctx: NamespaceBodyElementContext): MCElement {
        val namespace = currentElement() as MCNamespace
        ctx.children.forEach {
            namespace.addMembership(visit(it) as MCRelationship)
        }
        return namespace
    }

    override fun visitMemberPrefix(ctx: MemberPrefixContext): MCElement {
        val membership = currentElement() as MCRelationship
        KermlTypeUtil.assertType(membership, "Membership")
        membership.propertyList["visibility"] = ctx.visibilityIndicator()?.text ?: "public"
        return membership
    }

    override fun visitNamespaceMember(ctx: NamespaceMemberContext): MCElement {
        return visit(ctx.getChild(0))
    }

    override fun visitNonFeatureMember(ctx: NonFeatureMemberContext): MCElement {
        val owningMembership = MCRelationship(
            parseContext = parseContext,
            concreteElementName = "OwningMembership",
            cst = ctx
        )
        visit(ctx.memberPrefix(), owningMembership)
        owningMembership.target = visit(ctx.memberElement()) as MCElement
        return owningMembership
    }

    override fun visitNamespaceFeatureMember(ctx: NamespaceFeatureMemberContext): MCElement {
        val owningMembership = MCRelationship(
            parseContext = parseContext,
            concreteElementName = "OwningMembership",
            cst = ctx
        )
        visit(ctx.memberPrefix(), owningMembership)
        owningMembership.target = visit(ctx.featureElement()) as MCElement
        return owningMembership
    }

    override fun visitAliasMember(ctx: AliasMemberContext): MCElement {
        val alias = MCRelationship(
            parseContext = parseContext,
            concreteElementName = "Membership",
            cst = ctx
        )
        visit(ctx.memberPrefix(), alias)
        // 设置别名
        alias.propertyList["alias"] = Identification(ctx.memberName?.text, ctx.memberShortName?.text)
        alias.target = MCReference(
            name = QualifiedName(ctx.qualifiedName().text),
            type = "Element",
            parseContext = parseContext,
            cst = ctx
        )
        visit(ctx.relationshipBody(), alias)
        return alias
    }

    override fun visitQualifiedName(ctx: QualifiedNameContext): MCElement {
        parseContext.logger.error("不应访问的规则", this::class)
        return super.visitQualifiedName(ctx)
    }

    /** Imports */

}