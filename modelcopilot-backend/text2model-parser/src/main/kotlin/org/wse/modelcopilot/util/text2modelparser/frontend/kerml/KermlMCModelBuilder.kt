package org.wse.modelcopilot.util.text2modelparser.frontend.kerml

import org.antlr.v4.runtime.tree.ParseTree
import org.wse.modelcopilot.text2modelparser.KerMLParserBaseVisitor
import org.wse.modelcopilot.text2modelparser.KerMLParserParser.*
import org.wse.modelcopilot.util.text2modelparser.base.Identification
import org.wse.modelcopilot.util.text2modelparser.base.ParseContext
import org.wse.modelcopilot.util.text2modelparser.base.QualifiedName
import org.wse.modelcopilot.util.text2modelparser.mcmodel.*

// 对 visit 函数做一层封装：支持传入一个待填充的 MCElement，
// 让具体的 visitXXX 规则能够在统一的上下文对象上设置属性/目标，避免上下文丢失。
open class KermlMCModelBaseBuilder : KerMLParserBaseVisitor<MCElement>() {
    fun visit(tree: ParseTree, element: MCElement? = null): MCElement {
        if (element == null) {
            return super.visit(tree)
        }
        elementStack.addLast(element)
        try {
            return super.visit(tree)
        } finally {
            elementStack.removeLast()
        }
    }

    private val elementStack = ArrayDeque<MCElement>()

    protected fun currentElement(): MCElement? = elementStack.lastOrNull()

}

class KermlMCModelBuilder (
    private val parseContext : ParseContext
): KermlMCModelBaseBuilder() {
    override fun visitIdentification(ctx: IdentificationContext): MCElement {
        return MCElement(
            parseContext = parseContext,
            concreteElementName = "Identification",
            cst = ctx
        )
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
            namespace.addMembership(visit(it) as MCMembership)
        }
        return namespace
    }

    override fun visitMemberPrefix(ctx: MemberPrefixContext): MCElement {
        val membership = currentElement() as MCMembership
        membership.visibility = Visibility.fromString(ctx.visibilityIndicator()?.text)
        return membership
    }

    override fun visitNamespaceMember(ctx: NamespaceMemberContext): MCElement {
        return visit(ctx.getChild(0))
    }

    override fun visitNonFeatureMember(ctx: NonFeatureMemberContext): MCElement {
        val owningMembership = MCMembership(
            parseContext = parseContext,
            concreteElementName = "OwningMembership",
            cst = ctx
        )
        visit(ctx.memberPrefix(), owningMembership)
        owningMembership.target = visit(ctx.memberElement()) as MCElement
        return owningMembership
    }

    override fun visitNamespaceFeatureMember(ctx: NamespaceFeatureMemberContext): MCElement {
        val owningMembership = MCMembership(
            parseContext = parseContext,
            concreteElementName = "OwningMembership",
            cst = ctx
        )
        visit(ctx.memberPrefix(), owningMembership)
        owningMembership.target = visit(ctx.featureElement()) as MCElement
        return owningMembership
    }

    override fun visitAliasMember(ctx: AliasMemberContext): MCElement {
        val alias = MCMembership(
            parseContext = parseContext,
            cst = ctx
        )
        visit(ctx.memberPrefix(), alias)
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
        return MCElement(
            parseContext = parseContext,
            concreteElementName = "QualifiedName",
            cst = ctx
        )
    }

    
    override fun visitImportRule(ctx: ImportRuleContext): MCElement {
        // import 语句的顶层：创建一个 Import 类型的关系，并把前缀与目标解析到该关系上
        val membership = MCMembership(
            parseContext = parseContext,
            concreteElementName = "Import",
            cst = ctx
        )

        if (ctx.membershipImport() != null) {
            // 会员导入：importPrefix + importedMembership
            visit(ctx.membershipImport(), membership)
        } else {
            // 命名空间导入：importPrefix + (importedNamespace | filterPackage)
            visit(ctx.namespaceImport(), membership)
        }

        if (ctx.relationshipBody() != null) {
            // 处理尾随的关系体（如注释/文档等注解）
            visit(ctx.relationshipBody(), membership)
        }

        return membership
    }

    override fun visitImportPrefix(ctx: ImportPrefixContext): MCElement {
        // import 前缀：设置关系的可见性与是否 ALL
        val membership = currentElement() as MCMembership

        // 可见性
        membership.visibility = Visibility.fromString(ctx.visibilityIndicator().text)

        // ALL 标志
        membership.propertyList["isAll"] = ctx.ALL() != null

        return membership
    }

    /** membershipImport = importPrefix importedMembership */
    override fun visitMembershipImport(ctx: MembershipImportContext): MCElement {
        // 会员导入：先应用前缀，再把 importedMembership 解析出的引用对象赋给 target
        val membership = currentElement() as MCMembership

        // 应用前缀（visibility + ALL）
        visit(ctx.importPrefix(), membership)

        // importedMembership 返回 MCReference
        membership.target = visit(ctx.importedMembership()) as MCElement

        return membership
    }

    /** importedMembership: qualifiedName (::**)? */
    override fun visitImportedMembership(ctx: ImportedMembershipContext): MCElement {
        // importedMembership：qualifiedName (::**)?
        // 若存在 ::** 则为深度导入（DeepMembershipImport），否则为普通会员导入
        val qname = ctx.qualifiedName().text
        val hasDoubleStar = ctx.DOUBLE_STAR() != null

        val ref = MCReference(
            name = QualifiedName(qname),
            type = if (hasDoubleStar) "DeepMembershipImport" else "MembershipImport",
            parseContext = parseContext,
            cst = ctx
        )

        ref.propertyList["deep"] = hasDoubleStar

        return ref
    }

    /** namespaceImport = importPrefix (importedNamespace | filterPackage) */
    override fun visitNamespaceImport(ctx: NamespaceImportContext): MCElement {
        // namespaceImport：importPrefix + (importedNamespace | filterPackage)
        // 目标既可以是命名空间通配，也可以是带过滤表达式的导入包
        val membership = currentElement() as MCMembership

        visit(ctx.importPrefix(), membership)

        val child = if (ctx.importedNamespace() != null) {
            visit(ctx.importedNamespace())
        } else {
            visit(ctx.filterPackage())
        }

        membership.target = child as MCElement
        return membership
    }

    /** importedNamespace: qualifiedName::* (::**)? */
    override fun visitImportedNamespace(ctx: ImportedNamespaceContext): MCElement {
        // importedNamespace：qualifiedName::* (::**)?
        // 总是带通配符 *，可选额外 ::** 深度导入
        val base = ctx.qualifiedName().text
        val hasDeep = ctx.DOUBLE_COLON().size > 1 && ctx.DOUBLE_STAR() != null // e.g. A::B::*::**

        val ref = MCReference(
            name = QualifiedName(base),
            type = "NamespaceImport",
            parseContext = parseContext,
            cst = ctx
        )

        ref.propertyList["withWildcard"] = true // 命名空间通配导入
        ref.propertyList["deep"] = hasDeep

        return ref
    }

    /** filterPackage = filterPackageImport filterPackageMember+ */
    override fun visitFilterPackage(ctx: FilterPackageContext): MCElement {
        // filterPackage：由一个 import 源 + 多个 [ 表达式 ] 组成
        val pkg = MCElement(
            parseContext = parseContext,
            concreteElementName = "FilterPackage",
            cst = ctx
        )

        // import 源（可能是 importedMembership 或 importedNamespace）
        pkg.propertyList["importSource"] = visit(ctx.filterPackageImport())

        // 收集多个过滤表达式
        val filterList = mutableListOf<MCElement>()
        ctx.filterPackageMember().forEach {
            filterList.add(visit(it))
        }
        pkg.propertyList["filters"] = filterList

        return pkg
    }

    /** filterPackageMembershipImport = importedMembership */
    /** filterPackageNamespaceImport = importedNamespace */
    override fun visitFilterPackageImport(ctx: FilterPackageImportContext): MCElement {
        // 过滤包的 import 源：委托到具体的 importedMembership / importedNamespace
        return visit(ctx.getChild(0))
    }

    override fun visitFilterPackageMember(ctx: FilterPackageMemberContext): MCElement {
        // 单个过滤表达式：形如 [ TRUE ] / [ ownedExpression ]
        return MCElement(
            parseContext = parseContext,
            concreteElementName = "FilterExpression",
            cst = ctx
        ).apply {
            // 保存方括号内的 ownedExpression
            this.propertyList["expression"] = visit(ctx.ownedExpression())
        }
    }

}