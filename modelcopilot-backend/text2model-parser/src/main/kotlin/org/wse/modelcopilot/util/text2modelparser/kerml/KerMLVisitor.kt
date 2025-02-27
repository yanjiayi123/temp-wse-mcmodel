package org.wse.modelcopilot.util.text2modelparser.kerml

import org.antlr.v4.runtime.CharStreams
import org.antlr.v4.runtime.CommonTokenStream
import org.antlr.v4.runtime.DefaultErrorStrategy
import org.wse.modelcopilot.metamodel.generated.kerml.elements.Classifier
import org.wse.modelcopilot.metamodel.generated.kerml.elements.Element
import org.wse.modelcopilot.metamodel.generated.kerml.elements.Relationship
import org.wse.modelcopilot.metamodel.generated.kerml.elements.Type
import org.wse.modelcopilot.metamodel.generated.kerml.elements.*
import org.wse.modelcopilot.text2modelparser.KerMLParserLexer
import org.wse.modelcopilot.text2modelparser.KerMLParserParser
import org.wse.modelcopilot.text2modelparser.KerMLParserParser.*
import org.wse.modelcopilot.text2modelparser.SysmlParserParser
import org.wse.modelcopilot.util.text2modelparser.base.BaseVisitor
import org.wse.modelcopilot.util.text2modelparser.base.CodeFile
import org.wse.modelcopilot.util.text2modelparser.base.ErrorListener
import org.wse.modelcopilot.util.text2modelparser.base.ParseUtil
import org.wse.modelcopilot.util.text2modelparser.exceptions.ParsingException
import org.wse.modelcopilot.util.text2modelparser.base.*
import org.wse.modelcopilot.util.text2modelparser.sysmlv2.SysMLV2ParseUtil
import java.lang.reflect.Member

/**
 * 将SysMLV2代码文件解析为model instance
 */
class KerMLVisitor : BaseVisitor() {

    /**
     * 入口函数
     * @param file 要解析的文件
     * @param errorListener 解析的错误监听器，保存解析遇到的错误
     */
    override fun parse(file: CodeFile, errorListener: ErrorListener): Element? {
        val lexer = KerMLParserLexer(CharStreams.fromString(file.content))
        val tokens = CommonTokenStream(lexer)
        val parser = KerMLParserParser(tokens)

        // 错误监听
        parser.removeErrorListeners()
        parser.addErrorListener(errorListener)
        parser.errorHandler = DefaultErrorStrategy()

        val root = parser.root()
        if (errorListener.errors.isNotEmpty()) {
            throw Exception(errorListener.errors.joinToString("\n"))
        }

        registry.fileName = file.name
        val rootNamespace = visitRootNamespace(root.rootNamespace())
        file.isParsed = true
        registry.importList.forEach {
            file.importList.add(registry.getDecl(it)!!)
        }
        file.referenceList.addAll(registry.getReferenceAssignments())
        file.rootScope = registry.rootScope

        return rootNamespace
    }


    private fun visitRoot(ctx: RootContext?): Element {
        TODO()
    }

    private fun visitRootNamespace(ctx: RootNamespaceContext?): Element {
        val namespace = registry.curNamespace ?: registry.registerNamespace(ctx!!).also {
            registry.curNamespace = it
        }

        ctx!!.namespaceBodyElement()?.forEach { namespaceBodyElementContext ->
            visitNamespaceBodyElement(namespaceBodyElementContext, namespace)
        }

        registry.createMapForScope()
        return namespace
    }

    private fun visitIdentification(ctx: IdentificationContext?, element: Element) {
        if (ctx == null) return

        ctx.declaredShortName?.let { element.declaredShortName = ctx.declaredShortName.text }
        ctx.declaredName?.let { element.declaredName = ctx.declaredName.text }
    }

    private fun visitName(ctx: NameContext?): Element {
        TODO()
    }

    private fun visitQualifiedName(ctx: QualifiedNameContext?): Element {
        TODO()
    }

    private fun visitQualification(ctx: QualificationContext?): Element {
        TODO()
    }

    private fun visitRelationshipBody(ctx: RelationshipBodyContext?, relationship: Relationship) {
        if (ctx == null) return

        if (ctx.SEMI() != null) return
        else {
            val relationship = registry.registerRelationship(ctx)
            ctx.relationshipOwnedElement()?.forEach { relationshipOwnedElementContext ->
                visitRelationshipOwnedElement(relationshipOwnedElementContext, relationship)
            }
        }
    }

    private fun visitRelationshipOwnedElement(
        ctx: RelationshipOwnedElementContext?,
        relationship: Relationship
    ): Element {
        ctx!!.ownedRelatedElements?.let {
            visitOwnedRelatedElements(ctx.ownedRelatedElements)?.let { ParseUtil.addRelatedElement(relationship, it) }
        }
        ctx.ownedAnnotation?.let {
            visitOwnedAnnotation(ctx.ownedAnnotation)?.let {
                ParseUtil.addRelationship(
                    relationship,
                    it as Relationship
                )
            }
        }

        return relationship
    }

    private fun visitOwnedRelatedElements(ctx: OwnedRelatedElementsContext?): Element? {
        if (ctx == null) return null
        return when {
            ctx.nonFeatureElement() != null -> visitNonFeatureElement(ctx.nonFeatureElement())
            ctx.featureElement() != null -> visitFeatureElement(ctx.featureElement())
            else -> throw ParsingException("OwnedRelatedElements", ctx, registry.fileName)
        }
    }

    private fun visitDependency(ctx: DependencyContext?): Element {
        val dependency = registry.registerDependency(ctx!!)

        ctx.prefixMetadataAnnotation()?.forEach { prefixMetadataAnnotationContext ->
            visitPrefixMetadataAnnotation(prefixMetadataAnnotationContext)?.let {
                ParseUtil.addRelationship(dependency, it as Relationship)
            }
        }
        visitIdentification(ctx.identification(), dependency)
        ctx.client.forEach { qualifiedNameContext ->
            registry.addReferenceAssignment(
                ReferenceAssignment(
                    dependency,
                    "client",
                    qualifiedNameContext.text,
                    Element::class
                ), ctx
            )
        }
        ctx.supplier.forEach { qualifiedNameContext ->
            registry.addReferenceAssignment(
                ReferenceAssignment(
                    dependency,
                    "supplier",
                    qualifiedNameContext.text,
                    Element::class
                ), ctx
            )
        }
        visitRelationshipBody(ctx.relationshipBody(), dependency)

        return dependency
    }

    private fun visitAnnotation(ctx: AnnotationContext?): Element {
        val annotation = registry.registerAnnotation(ctx!!)

        ctx.qualifiedName()?.let {
            registry.addReferenceAssignment(
                ReferenceAssignment(
                    annotation,
                    "annotatedElement",
                    it.text,
                    Element::class
                ), ctx
            )
        }

        return annotation
    }

    private fun visitOwnedAnnotation(ctx: OwnedAnnotationContext?): Element {
        val annotation = registry.registerAnnotation(ctx!!)

        visitAnnotatingElement(ctx.annotatingElement)?.let {
            ParseUtil.addRelatedElement(annotation, it)
        }

        return annotation
    }

    private fun visitAnnotatingElement(ctx: AnnotatingElementContext?): Element? {
        if (ctx == null) return null

        return when {
            ctx.comment() != null -> visitComment(ctx.comment())
            ctx.documentation() != null -> visitDocumentation(ctx.documentation())
            ctx.textualRepresentation() != null -> visitTextualRepresentation(ctx.textualRepresentation())
            ctx.metadataFeature() != null -> visitMetadataFeature(ctx.metadataFeature())
            else -> throw ParsingException("AnnotatingElement", ctx, registry.fileName)
        }
    }

    private fun visitComment(ctx: CommentContext?): Element {
        val comment = registry.registerComment(ctx!!)

        ctx.identification()?.let { visitIdentification(it, comment) }
        ctx.ownedRelationship?.forEach {
            ParseUtil.addRelationship(comment, visitAnnotation(it) as Relationship)
        }
        ctx.locale?.let { comment.locale = it.text }
        comment.body = ctx.body.text

        return comment
    }

    private fun visitDocumentation(ctx: DocumentationContext?): Element {
        val documentation = registry.registerDocumentation(ctx!!)

        ctx.identification()?.let { visitIdentification(it, documentation) }
        ctx.locale?.let { documentation.locale = it.text }
        documentation.body = ctx.body.text

        return documentation
    }

    private fun visitTextualRepresentation(ctx: TextualRepresentationContext?): Element {
        val textualRepresentation = registry.registerTextualRepresentation(ctx!!)

        ctx.identification()?.let { visitIdentification(it, textualRepresentation) }
        textualRepresentation.language = ctx.language.text
        textualRepresentation.body = ctx.body.text

        return textualRepresentation
    }

    private fun visitNamespace(ctx: NamespaceContext?): Element {
        val namespace = registry.registerNamespace(ctx!!)

        ctx.prefixMetadataMember()?.forEach { prefixMetadataMemberContext ->
            visitPrefixMetadataMember(prefixMetadataMemberContext).let {
                ParseUtil.addRelationship(namespace, it as Relationship)
            }
        }
        visitNamespaceDeclaration(ctx.namespaceDeclaration(), namespace)
        visitNamespaceBody(ctx.namespaceBody(), namespace)

        return namespace
    }

    private fun visitNamespaceDeclaration(ctx: NamespaceDeclarationContext?, namespace: Namespace) {
        if (ctx == null) return

        visitIdentification(ctx.identification(), namespace)
    }

    private fun visitNamespaceBody(ctx: NamespaceBodyContext?, namespace: Namespace) {
        if (ctx == null) return

        if (ctx.SEMI() != null) return
        else {
            registry.enterNamespace(namespace)
            ctx.namespaceMember()?.forEach { namespaceMemberContext ->
                visitNamespaceMember(namespaceMemberContext).let {
                    ParseUtil.addRelationship(namespace, it as Relationship)
                }
            }
            ctx.aliasMember()?.forEach { aliasMemberContext ->
                visitAliasMember(aliasMemberContext).let {
                    ParseUtil.addRelationship(namespace, it as Relationship)
                }
            }
            ctx.importRule()?.forEach { importRuleContext ->
                visitImportRule(importRuleContext).let {
                    ParseUtil.addRelationship(namespace, it as Relationship)
                }
            }
            registry.exitNamespace(ctx)
        }
    }

    private fun visitNamespaceBodyElement(ctx: NamespaceBodyElementContext?, namespace: Namespace) {
        if (ctx == null) return

        when {
            ctx.namespaceMember() != null -> {
                visitNamespaceMember(ctx.namespaceMember()).let {
                    ParseUtil.addRelationship(namespace, it as Relationship)
                }
            }

            ctx.aliasMember() != null -> {
                visitAliasMember(ctx.aliasMember()).let {
                    ParseUtil.addRelationship(namespace, it as Relationship)
                }
            }

            ctx.importRule() != null -> {
                visitImportRule(ctx.importRule()).let {
                    ParseUtil.addRelationship(namespace, it as Relationship)
                }
            }

        }
    }

    private fun visitMemberPrefix(ctx: MemberPrefixContext?, membership: Membership) {
        if (ctx?.visibilityIndicator() != null) {
            membership.visibility = SysMLV2ParseUtil.visibilityFromStr(ctx.visibilityIndicator().text)
        } else {
            membership.visibility = VisibilityKind.PUBLIC
        }
    }

    private fun visitNamespaceMember(ctx: NamespaceMemberContext?): Element? {
        if (ctx == null) return null

        return when {
            ctx.nonFeatureMember() != null -> visitNonFeatureMember(ctx.nonFeatureMember())
            ctx.namespaceFeatureMember() != null -> visitNamespaceFeatureMember(ctx.namespaceFeatureMember())
            else -> throw ParsingException("NamespaceMember", ctx, registry.fileName)
        }
    }

    private fun visitNonFeatureMember(ctx: NonFeatureMemberContext?): Element? {
        if (ctx == null) return null

        val owningMembership = registry.registerOwningMembership(ctx)

        visitMemberPrefix(ctx.memberPrefix(), owningMembership)
        visitMemberElement(ctx.memberElement)?.let {
            ParseUtil.addRelatedElement(owningMembership, it)
        }

        return owningMembership
    }

    private fun visitNamespaceFeatureMember(ctx: NamespaceFeatureMemberContext?): Element? {
        if (ctx == null) return null

        val owningMembership = registry.registerOwningMembership(ctx)

        visitMemberPrefix(ctx.memberPrefix(), owningMembership)
        visitFeatureElement(ctx.featureElement)?.let {
            ParseUtil.addRelatedElement(owningMembership, it)
        }

        return owningMembership
    }

    private fun visitAliasMember(ctx: AliasMemberContext?): Element? {
        if (ctx == null) return null

        val membership = registry.registerMembership(ctx)

        visitMemberPrefix(ctx.memberPrefix(), membership)
        ctx.memberShortName?.let { membership.memberShortName = ctx.memberShortName.text }
        ctx.memberName?.let { membership.memberName = ctx.memberName.text }
        ctx.qualifiedName()?.let {
            registry.addReferenceAssignment(
                ReferenceAssignment(
                    membership,
                    "memberElement",
                    it.text,
                    Element::class
                ), ctx
            )
        }
        visitRelationshipBody(ctx.relationshipBody(), membership)

        return membership
    }

    private fun visitImportPrefix(ctx: ImportPrefixContext?, import: Import) {
        if (ctx == null) return

        import.visibility = SysMLV2ParseUtil.visibilityFromStr(ctx.visibilityIndicator().text)
        if (ctx.ALL() != null) {
            import.isImportAll = true
        } else {
            import.isImportAll = false
        }
    }

    private fun visitImportRule(ctx: ImportRuleContext?): Element? {
        if (ctx == null) return null

        val import = registry.registerImport(ctx)

        visitMembershipImport(ctx.membershipImport(), import)
        visitNamespaceImport(ctx.namespaceImport(), import)
        visitRelationshipBody(ctx.relationshipBody(), import)

        return import
    }

    private fun visitMembershipImport(ctx: MembershipImportContext?, import: Import) {
        if (ctx == null) return

        visitImportPrefix(ctx.importPrefix(), import)
        visitImportedMembership(ctx.importedMembership(), import)
    }

    private fun visitImportedMembership(ctx: ImportedMembershipContext?, import: Import) {
        if (ctx == null) return

        registry.addReferenceAssignment(
            ReferenceAssignment(
                import,
                "importedMembership",
                ctx.qualifiedName().text,
                Membership::class
            ), ctx
        )
        import.isRecursive = ctx.DOUBLE_STAR() != null
    }

    private fun visitNamespaceImport(ctx: NamespaceImportContext?, import: Import) {
        if (ctx == null) return

        visitImportPrefix(ctx.importPrefix(), import)
        visitImportedNamespace(ctx.importedNamespace(), import)
        visitFilterPackage(ctx.filterPackage)?.let {
            ParseUtil.addRelatedElement(import, it)
        }
    }

    private fun visitImportedNamespace(ctx: ImportedNamespaceContext?, import: Import) {
        if (ctx == null) return

        registry.addReferenceAssignment(
            ReferenceAssignment(
                import,
                "importedNamespace",
                ctx.qualifiedName().text,
                Namespace::class
            ), ctx
        )
        import.isRecursive = ctx.DOUBLE_STAR() != null
    }

    private fun visitFilterPackage(ctx: FilterPackageContext?): Element? {
        if (ctx == null) return null

        val package_ = registry.registerPackage(ctx)

        visitFilterPackageImport(ctx.filterPackageImport())?.let {
            ParseUtil.addRelationship(package_, it as Relationship)
        }
        ctx.filterPackageMember()?.forEach { filterPackageMemberContext ->
            visitFilterPackageMember(filterPackageMemberContext)?.let {
                ParseUtil.addRelationship(package_, it as Relationship)
            }
        }

        return package_
    }

    private fun visitFilterPackageImport(ctx: FilterPackageImportContext?): Element? {
        if (ctx == null) return null

        return when {
            ctx.filterPackageMembershipImport() != null -> visitFilterPackageMembershipImport(ctx.filterPackageMembershipImport())
            ctx.filterPackageNamespaceImport() != null -> visitFilterPackageNamespaceImport(ctx.filterPackageNamespaceImport())
            else -> throw ParsingException("FilterPackageImport", ctx, registry.fileName)
        }
    }

    private fun visitFilterPackageMembershipImport(ctx: FilterPackageMembershipImportContext?): Element? {
        if (ctx == null) return null

        val membershipImport = registry.registerMembershipImport(ctx)

        visitImportedMembership(ctx.importedMembership(), membershipImport)

        return membershipImport
    }

    private fun visitFilterPackageNamespaceImport(ctx: FilterPackageNamespaceImportContext?): Element? {
        if (ctx == null) return null

        val namespaceImport = registry.registerNamespaceImport(ctx)

        visitImportedNamespace(ctx.importedNamespace(), namespaceImport)

        return namespaceImport
    }

    private fun visitFilterPackageMember(ctx: FilterPackageMemberContext?): Element? {
        if (ctx == null) return null

        val elementFilterMembership = registry.registerElementFilterMembership(ctx)

        elementFilterMembership.visibility = SysMLV2ParseUtil.visibilityFromStr("private")
        visitOwnedExpression(ctx.ownedExpression)?.let {
            ParseUtil.addRelatedElement(elementFilterMembership, it)
        }

        return elementFilterMembership
    }

    private fun visitFilterPackageMemberVisibility(ctx: FilterPackageMemberVisibilityContext?): Element {
        TODO()
    }

    private fun visitVisibilityIndicator(ctx: VisibilityIndicatorContext?): Element {
        TODO()
    }

    private fun visitMemberElement(ctx: MemberElementContext?): Element {
        TODO()
    }

    private fun visitNonFeatureElement(ctx: NonFeatureElementContext?): Element {
        TODO()
    }

    private fun visitFeatureElement(ctx: FeatureElementContext?): Element {
        TODO()
    }

    private fun visitPackage(ctx: PackageContext?): Element {
        TODO()
    }

    private fun visitLibraryPackage(ctx: LibraryPackageContext?): Element {
        TODO()
    }

    private fun visitPackageDeclaration(ctx: PackageDeclarationContext?): Element {
        TODO()
    }

    private fun visitPackageBody(ctx: PackageBodyContext?): Element {
        TODO()
    }

    private fun visitElementFilterMember(ctx: ElementFilterMemberContext?): Element {
        TODO()
    }

    private fun visitTypePrefix(ctx: TypePrefixContext?, type: Type) {
        if (ctx == null) return
        if (ctx.isAbstract != null) type.isAbstract = true
        ctx.prefixMetadataMember().forEach { prefixMetadataMemberContext ->
            ParseUtil.addRelationship(type, visitPrefixMetadataMember(prefixMetadataMemberContext) as Relationship)
        }
    }

    private fun visitType(ctx: TypeContext?): Element {
        TODO()
    }

    private fun visitTypeDeclaration(ctx: TypeDeclarationContext?): Element {
        TODO()
    }

    private fun visitSpecializationPart(ctx: SpecializationPartContext?): Element {
        TODO()
    }

    private fun visitConjugationPart(ctx: ConjugationPartContext?): Element {
        TODO()
    }

    private fun visitTypeRelationshipPart(ctx: TypeRelationshipPartContext?, type: Type) {

        TODO()
    }

    private fun visitDisjoiningPart(ctx: DisjoiningPartContext?): Element {
        TODO()
    }

    private fun visitUnioningPart(ctx: UnioningPartContext?): Element {
        TODO()
    }

    private fun visitIntersectingPart(ctx: IntersectingPartContext?): Element {
        TODO()
    }

    private fun visitDifferencingPart(ctx: DifferencingPartContext?): Element {
        TODO()
    }

    private fun visitTypeBody(ctx: TypeBodyContext?, type: Type) {
        if (ctx != null && ctx.children.size > 0) {
            //todo :registry.enterNamespace(usage)
            ctx.children.forEach {
                ParseUtil.addRelationship(
                    type, when (it) {
                        is NonFeatureMemberContext -> visitNonFeatureMember(it)
                        is FeatureMemberContext -> visitFeatureMember(it)
                        is AliasMemberContext -> visitAliasMember(it)
                        is ImportRuleContext -> visitImportRule(it)
                        else -> throw ParsingException("TypeBody", ctx, registry.fileName)
                    } as Relationship
                )
            }
        }
    }

    private fun visitFeatureMember(ctx: FeatureMemberContext?): Element {
        return if (ctx!!.typeFeatureMember() != null) {
            visitTypeFeatureMember(ctx.typeFeatureMember())
        } else {
            visitOwnedFeatureMember(ctx.ownedFeatureMember())
        }
    }

    private fun visitTypeFeatureMember(ctx: TypeFeatureMemberContext?): Element {
        val typeFeatureMember = registry.registerOwningMembership(ctx!!)
        visitMemberPrefix(ctx.memberPrefix(), typeFeatureMember)
        ParseUtil.addRelatedElement(typeFeatureMember, visitFeatureElement(ctx.featureElement))
        return typeFeatureMember
    }

    private fun visitOwnedFeatureMember(ctx: OwnedFeatureMemberContext?): Element {
        val ownedFeatureMember = registry.registerFeatureMembership(ctx!!)
        visitMemberPrefix(ctx.memberPrefix(), ownedFeatureMember)
        ParseUtil.addRelatedElement(ownedFeatureMember, visitFeatureElement(ctx.featureElement))
        return ownedFeatureMember
    }

    private fun visitSpecialization(ctx: SpecializationContext?): Element {
        val specialization = registry.registerSpecialization(ctx!!)
        ctx.identification()?.let { visitIdentification(it, specialization) }

        val chidren = ctx.children
        var specIndex = 0
        while (":>" != chidren[specIndex].text && "specializes" != chidren[specIndex].text) {
            ++specIndex
        }
        if (chidren[specIndex - 1] is OwnedFeatureChainContext) {
            ParseUtil.addRelatedElement(
                specialization,
                visitOwnedFeatureChain(chidren[specIndex - 1] as OwnedFeatureChainContext)
            )
        } else {
            registry.addReferenceAssignment(
                ReferenceAssignment(
                    specialization,
                    "specific",
                    chidren[specIndex - 1].text,
                    Type::class
                ), ctx
            )
        }
        if (chidren[specIndex + 1] is OwnedFeatureChainContext) {
            ParseUtil.addRelatedElement(
                specialization,
                visitOwnedFeatureChain(chidren[specIndex + 1] as OwnedFeatureChainContext)
            )
        } else {
            registry.addReferenceAssignment(
                ReferenceAssignment(
                    specialization,
                    "general",
                    chidren[specIndex + 1].text,
                    Type::class
                ), ctx
            )
        }

        visitRelationshipBody(ctx.relationshipBody(), specialization)
        return specialization
    }

    private fun visitOwnedSpecialization(ctx: OwnedSpecializationContext?): Element {
        val ownedSpecialization = registry.registerSpecialization(ctx!!)
        if (ctx.ownedFeatureChain != null) {
            ParseUtil.addRelatedElement(ownedSpecialization, visitOwnedFeatureChain(ctx.ownedFeatureChain))
        } else {
            registry.addReferenceAssignment(
                ReferenceAssignment(
                    ownedSpecialization,
                    "general",
                    ctx.qualifiedName().text,
                    Type::class
                ), ctx
            )
        }
        return ownedSpecialization
    }

    private fun visitConjugation(ctx: ConjugationContext?): Element {
        val conjugation = registry.registerConjugation(ctx!!)
        ctx.identification()?.let { visitIdentification(it, conjugation) }

        val chidren = ctx.children
        var specIndex = 0
        while ("~" != chidren[specIndex].text && "conjugates" != chidren[specIndex].text) {
            ++specIndex
        }
        if (chidren[specIndex - 1] is OwnedFeatureChainContext) {
            ParseUtil.addRelatedElement(
                conjugation,
                visitOwnedFeatureChain(chidren[specIndex - 1] as OwnedFeatureChainContext)
            )
        } else {
            registry.addReferenceAssignment(
                ReferenceAssignment(
                    conjugation,
                    "conjugatedType",
                    chidren[specIndex - 1].text,
                    Type::class
                ), ctx
            )
        }
        if (chidren[specIndex + 1] is OwnedFeatureChainContext) {
            ParseUtil.addRelatedElement(
                conjugation,
                visitOwnedFeatureChain(chidren[specIndex + 1] as OwnedFeatureChainContext)
            )
        } else {
            registry.addReferenceAssignment(
                ReferenceAssignment(
                    conjugation,
                    "originalType",
                    chidren[specIndex + 1].text,
                    Type::class
                ), ctx
            )
        }

        visitRelationshipBody(ctx.relationshipBody(), conjugation)
        return conjugation
    }

    private fun visitOwnedConjugation(ctx: OwnedConjugationContext?): Element {
        val ownedConjugation = registry.registerConjugation(ctx!!)
        if (ctx.ownedFeatureChain != null) {
            ParseUtil.addRelatedElement(ownedConjugation, visitOwnedFeatureChain(ctx.ownedFeatureChain))
        } else {
            registry.addReferenceAssignment(
                ReferenceAssignment(
                    ownedConjugation,
                    "originalType",
                    ctx.qualifiedName().text,
                    Type::class
                ), ctx
            )
        }
        return ownedConjugation
    }

    private fun visitDisjoining(ctx: DisjoiningContext?): Element {
        val disjoining = registry.registerDisjoining(ctx!!)
        ctx.identification()?.let { visitIdentification(it, disjoining) }

        val chidren = ctx.children
        var specIndex = 0
        while ("from" != chidren[specIndex].text) {
            ++specIndex
        }
        if (chidren[specIndex - 1] is OwnedFeatureChainContext) {
            ParseUtil.addRelatedElement(
                disjoining,
                visitOwnedFeatureChain(chidren[specIndex - 1] as OwnedFeatureChainContext)
            )
        } else {
            registry.addReferenceAssignment(
                ReferenceAssignment(
                    disjoining,
                    "typeDisjoined",
                    chidren[specIndex - 1].text,
                    Type::class
                ), ctx
            )
        }
        if (chidren[specIndex + 1] is OwnedFeatureChainContext) {
            ParseUtil.addRelatedElement(
                disjoining,
                visitOwnedFeatureChain(chidren[specIndex + 1] as OwnedFeatureChainContext)
            )
        } else {
            registry.addReferenceAssignment(
                ReferenceAssignment(
                    disjoining,
                    "disjoiningType",
                    chidren[specIndex + 1].text,
                    Type::class
                ), ctx
            )
        }

        visitRelationshipBody(ctx.relationshipBody(), disjoining)
        return disjoining
    }

    private fun visitOwnedDisjoining(ctx: OwnedDisjoiningContext?): Element {
        val ownedDisjoining = registry.registerDisjoining(ctx!!)
        if (ctx.ownedFeatureChain != null) {
            ParseUtil.addRelatedElement(ownedDisjoining, visitOwnedFeatureChain(ctx.ownedFeatureChain))
        } else {
            registry.addReferenceAssignment(
                ReferenceAssignment(
                    ownedDisjoining,
                    "disjoiningType",
                    ctx.qualifiedName().text,
                    Type::class
                ), ctx
            )
        }
        return ownedDisjoining
    }

    private fun visitUnioning(ctx: UnioningContext?): Element {
        val unioning = registry.registerUnioning(ctx!!)
        if (ctx.ownedFeatureChain != null) {
            ParseUtil.addRelatedElement(unioning, visitOwnedFeatureChain(ctx.ownedFeatureChain))
        } else {
            registry.addReferenceAssignment(
                ReferenceAssignment(
                    unioning,
                    "unioningType",
                    ctx.qualifiedName().text,
                    Type::class
                ), ctx
            )
        }
        return unioning
    }

    private fun visitIntersecting(ctx: IntersectingContext?): Element {
        val intersecting = registry.registerIntersecting(ctx!!)
        if (ctx.ownedFeatureChain != null) {
            ParseUtil.addRelatedElement(intersecting, visitOwnedFeatureChain(ctx.ownedFeatureChain))
        } else {
            registry.addReferenceAssignment(
                ReferenceAssignment(
                    intersecting,
                    "intersectingType",
                    ctx.qualifiedName().text,
                    Type::class
                ), ctx
            )
        }
        return intersecting
    }

    private fun visitDifferencing(ctx: DifferencingContext?): Element {
        val differencing = registry.registerDifferencing(ctx!!)
        if (ctx.ownedFeatureChain != null) {
            ParseUtil.addRelatedElement(differencing, visitOwnedFeatureChain(ctx.ownedFeatureChain))
        } else {
            registry.addReferenceAssignment(
                ReferenceAssignment(
                    differencing,
                    "differencingType",
                    ctx.qualifiedName().text,
                    Type::class
                ), ctx
            )
        }
        return differencing
    }

    private fun visitClassifier(ctx: ClassifierContext?): Element {
        val classifier = registry.registerClassifier(ctx!!)
        visitTypePrefix(ctx.typePrefix(), classifier)
        visitClassifierDeclaration(ctx.classifierDeclaration(), classifier)
        visitTypeBody(ctx.typeBody(), classifier)
        return classifier
    }

    private fun visitClassifierDeclaration(ctx: ClassifierDeclarationContext?, classifier: Classifier) {
        if (ctx == null) return
        if (ctx.isSufficient != null) classifier.isSufficient = true
        if (ctx.identification() != null) visitIdentification(ctx.identification(), classifier)
        if (ctx.ownedMultiplicity() != null) ParseUtil.addRelationship(
            classifier,
            visitOwnedMultiplicity(ctx.ownedMultiplicity()) as Relationship
        )
        if (ctx.superclassingPart() != null) {
            visitSuperclassingPart(ctx.superclassingPart(), classifier)
        } else if (ctx.classifierConjugationPart() != null) {
            visitClassifierConjugationPart(ctx.classifierConjugationPart(), classifier)
        }
        ctx.typeRelationshipPart().forEach {
            visitTypeRelationshipPart(it, classifier)
        }
    }

    private fun visitSuperclassingPart(ctx: SuperclassingPartContext?, classifier: Classifier) {
        if (ctx == null) return
        ctx.ownedsubclassification().forEach {
            ParseUtil.addRelationship(classifier, visitOwnedsubclassification(it) as Relationship)
        }
    }

    private fun visitClassifierConjugationPart(ctx: ClassifierConjugationPartContext?, classifier: Classifier) {
        if (ctx == null) return
        ParseUtil.addRelationship(classifier, visitClassifierConjugation(ctx.classifierConjugation()) as Relationship)
    }

    private fun visitSubclassification(ctx: SubclassificationContext?): Element {
        val subclassification = registry.registerSubclassification(ctx!!)
        ctx.identification()?.let { visitIdentification(it, subclassification) }
        registry.addReferenceAssignment(
            ReferenceAssignment(
                subclassification,
                "subclassifier",
                ctx.qualifiedName()[0].text,
                Classifier::class
            ), ctx
        )
        registry.addReferenceAssignment(
            ReferenceAssignment(
                subclassification,
                "superclassifier",
                ctx.qualifiedName()[1].text,
                Classifier::class
            ), ctx
        )
        visitRelationshipBody(ctx.relationshipBody(), subclassification)
        return subclassification
    }

    private fun visitOwnedsubclassification(ctx: OwnedsubclassificationContext?): Element {
        val ownedSubclassification = registry.registerSubclassification(ctx!!)
        registry.addReferenceAssignment(
            ReferenceAssignment(
                ownedSubclassification,
                "superclassifier",
                ctx.qualifiedName().text,
                Classifier::class
            ), ctx
        )
        return ownedSubclassification
    }

    private fun visitClassifierConjugation(ctx: ClassifierConjugationContext?): Element {
        val classifierConjugation = registry.registerConjugation(ctx!!)
        registry.addReferenceAssignment(
            ReferenceAssignment(
                classifierConjugation,
                "originalType",
                ctx.qualifiedName().text,
                Classifier::class
            ), ctx
        )
        return classifierConjugation
    }

    private fun visitFeatureDirection(ctx: FeatureDirectionContext?): FeatureDirectionKind {
        return when {
            ctx!!.IN() != null -> FeatureDirectionKind.IN
            ctx.OUT() != null -> FeatureDirectionKind.OUT
            ctx.INOUT() != null -> FeatureDirectionKind.INOUT
            else -> {
                throw ParsingException("featureDirection", ctx, registry.fileName)
            }
        }
    }

    private fun visitFeaturePrefix(ctx: FeaturePrefixContext?, feature: Feature) {
        ctx!!.featureDirection()?.let { feature.direction = visitFeatureDirection(it) }
        feature.isAbstract = ctx.ABSTRACT() != null
        feature.isComposite = ctx.COMPOSITE() != null
        feature.isPortion = ctx.PORTION() != null
        feature.isReadOnly = ctx.READONLY() != null
        feature.isDerived = ctx.DERIVED() != null
        feature.isEnd = ctx.END() != null
        ctx.prefixMetadataMember()
            .forEach { ParseUtil.addRelationship(feature, visitPrefixMetadataMember(it) as Relationship) }
    }

    private fun visitFeature(ctx: FeatureContext?): Element {
        val feature = registry.registerFeature(ctx!!)
        visitFeaturePrefix(ctx.featurePrefix(), feature)
        ctx.featureDeclaration()?.let { visitFeatureDeclaration(it, feature) }
        ctx.prefixMetadataMember()?.let {
            ParseUtil.addRelationship(feature, visitPrefixMetadataMember(it) as Relationship)
        }
        ctx.valuePart()?.let { visitValuePart(it, feature) }
        visitTypeBody(ctx.typeBody(), feature)
        return feature
    }

    private fun visitFeatureDeclaration(ctx: FeatureDeclarationContext?, feature: Feature) {
        feature.isSufficient = ctx!!.ALL() != null
        ctx.identification()?.let { visitIdentification(it, feature) }
        ctx.featureSpecializationPart()?.let { visitFeatureSpecializationPart(it, feature) }
        ctx.featureConjugationPart()?.let { visitFeatureConjugationPart(it, feature) }
        ctx.featureRelationshipPart().forEach { visitFeatureRelationshipPart(it, feature) }
    }

    private fun visitFeatureRelationshipPart(ctx: FeatureRelationshipPartContext?, feature: Feature) {
        ctx!!.typeRelationshipPart()?.let { visitTypeRelationshipPart(it, feature) }
        ctx.chainingPart()?.let { visitChainingPart(it, feature) }
        ctx.invertingPart()?.let { visitInvertingPart(it, feature) }
        ctx.typeFeaturingPart()?.let { visitTypeFeaturingPart(it, feature) }
    }

    private fun visitChainingPart(ctx: ChainingPartContext?, feature: Feature) {
        if (ctx!!.featureChain() != null) {
//            visitFeatureChain(ctx.featureChain(), feature) todo featureChain
        } else {
            ParseUtil.addRelationship(feature, visitOwnedFeatureChaining(ctx.ownedFeatureChaining()) as Relationship)
        }
    }

    private fun visitInvertingPart(ctx: InvertingPartContext?, feature: Feature) {
        ParseUtil.addRelationship(feature, visitOwnedFeatureInverting(ctx!!.ownedFeatureInverting()) as Relationship)
    }

    private fun visitTypeFeaturingPart(ctx: TypeFeaturingPartContext?, feature: Feature) {
        ctx!!.ownedTypeFeaturing().forEach {
            ParseUtil.addRelationship(feature, visitOwnedTypeFeaturing(it) as Relationship)
        }
    }

    private fun visitFeatureSpecializationPart(ctx: FeatureSpecializationPartContext?, feature: Feature) {
        ctx!!.featureSpecialization().forEach { visitFeatureSpecialization(it, feature) }
        ctx.multiplicityPart()?.let { visitMultiplicityPart(it, feature) }
        ctx.featureSpecialization().forEach { visitFeatureSpecialization(it, feature) }
    }

    private fun visitMultiplicityPart(ctx: MultiplicityPartContext?, feature: Feature) {
        ctx!!.ownedMultiplicity()?.let {
            ParseUtil.addRelationship(feature, visitOwnedMultiplicity(it) as Relationship)
        }
        feature.isOrdered = ctx.ORDERED() != null
//        feature.isNonunique = ctx.NONUNIQUE() != null todo feature.isNonunique
    }

    private fun visitFeatureSpecialization(ctx: FeatureSpecializationContext?, feature: Feature) {
        ctx!!.typings()?.let { visitTypings(it, feature) }
        ctx.subsettings()?.let { visitSubsettings(it, feature) }
        ctx.references()?.let { visitReferences(it, feature) }
        ctx.redefinitions()?.let { visitRedefinitions(it, feature) }
    }

    private fun visitTypings(ctx: TypingsContext?, feature: Feature) {
        visitTypedBy(ctx!!.typedBy(), feature)
        ctx.ownedFeatureTyping().forEach {
            ParseUtil.addRelationship(feature, visitOwnedFeatureTyping(it) as Relationship)
        }
    }

    private fun visitTypedBy(ctx: TypedByContext?, feature: Feature) {
        ParseUtil.addRelationship(feature, visitOwnedFeatureTyping(ctx!!.ownedFeatureTyping()) as Relationship)
    }

    private fun visitSubsettings(ctx: SubsettingsContext?, feature: Feature) {
        visitSubsets(ctx!!.subsets(), feature)
        ctx.ownedSubsetting().forEach {
            ParseUtil.addRelationship(feature, visitOwnedSubsetting(it) as Relationship)
        }
    }

    private fun visitSubsets(ctx: SubsetsContext?, feature: Feature) {
        ParseUtil.addRelationship(feature, visitOwnedSubsetting(ctx!!.ownedSubsetting()) as Relationship)
    }

    private fun visitReferences(ctx: ReferencesContext?, feature: Feature) {
        ParseUtil.addRelationship(
            feature,
            visitOwnedReferenceSubsetting(ctx!!.ownedReferenceSubsetting()) as Relationship
        )
    }

    private fun visitReferencesKeyword(ctx: ReferencesKeywordContext?) {
    }

    private fun visitRedefinitions(ctx: RedefinitionsContext?, feature: Feature) {
        visitRedefines(ctx!!.redefines(), feature)
        ctx.ownedRedefinition().forEach {
            ParseUtil.addRelationship(feature, visitOwnedRedefinition(it) as Relationship)
        }
    }

    private fun visitRedefines(ctx: RedefinesContext?, feature: Feature) {
        ParseUtil.addRelationship(feature, visitOwnedRedefinition(ctx!!.ownedRedefinition()) as Relationship)
    }

    private fun visitFeatureInverting(ctx: FeatureInvertingContext?): Element {
        val featureInverting = registry.registerFeatureInverting(ctx!!)
        ctx.identification()?.let { visitIdentification(it, featureInverting) }

        val chidren = ctx.children
        var specIndex = 0
        while ("of" != chidren[specIndex].text) {
            ++specIndex
        }
        if (chidren[specIndex - 1] is OwnedFeatureChainContext) {
            ParseUtil.addRelatedElement(
                featureInverting,
                visitOwnedFeatureChain(chidren[specIndex - 1] as OwnedFeatureChainContext)
            )
        } else {
            registry.addReferenceAssignment(
                ReferenceAssignment(
                    featureInverting,
                    "featureInverted",
                    chidren[specIndex - 1].text,
                    Feature::class
                ), ctx
            )
        }
        if (chidren[specIndex + 1] is OwnedFeatureChainContext) {
            ParseUtil.addRelatedElement(
                featureInverting,
                visitOwnedFeatureChain(chidren[specIndex + 1] as OwnedFeatureChainContext)
            )
        } else {
            registry.addReferenceAssignment(
                ReferenceAssignment(
                    featureInverting,
                    "invertingFeature",
                    chidren[specIndex + 1].text,
                    Feature::class
                ), ctx
            )
        }

        visitRelationshipBody(ctx.relationshipBody(), featureInverting)
        return featureInverting
    }

    private fun visitOwnedFeatureInverting(ctx: OwnedFeatureInvertingContext?): Element {
        val ownedFeatureInverting = registry.registerFeatureInverting(ctx!!)
        if (ctx.ownedFeatureChain() != null) {
            ParseUtil.addRelatedElement(ownedFeatureInverting, visitOwnedFeatureChain(ctx.ownedFeatureChain))
        } else {
            registry.addReferenceAssignment(
                ReferenceAssignment(
                    ownedFeatureInverting,
                    "invertingFeature",
                    ctx.qualifiedName().text,
                    Feature::class
                ), ctx
            )
        }
        return ownedFeatureInverting
    }

    private fun visitTypeFeaturing(ctx: TypeFeaturingContext?): Element {
        val typeFeaturing = registry.registerTypeFeaturing(ctx!!)
        ctx.identification()?.let { visitIdentification(it, typeFeaturing) }

        registry.addReferenceAssignment(
            ReferenceAssignment(
                typeFeaturing,
                "featureOfType",
                ctx.qualifiedName()[0].text,
                Feature::class
            ), ctx
        )
        registry.addReferenceAssignment(
            ReferenceAssignment(
                typeFeaturing,
                "featuringType",
                ctx.qualifiedName()[1].text,
                Feature::class
            ), ctx
        )
        visitRelationshipBody(ctx.relationshipBody(), typeFeaturing)

        return typeFeaturing
    }

    private fun visitOwnedTypeFeaturing(ctx: OwnedTypeFeaturingContext?): Element {
        val ownedTypeFeaturing = registry.registerTypeFeaturing(ctx!!)
        registry.addReferenceAssignment(
            ReferenceAssignment(
                ownedTypeFeaturing,
                "featuringType",
                ctx.qualifiedName().text,
                Type::class
            ), ctx
        )
        return ownedTypeFeaturing
    }

    private fun visitFeatureTyping(ctx: FeatureTypingContext?): Element {
        val featureTyping = registry.registerFeatureTyping(ctx!!)
        ctx.identification()?.let { visitIdentification(it, featureTyping) }

        registry.addReferenceAssignment(
            ReferenceAssignment(
                featureTyping,
                "typedFeature",
                ctx.qualifiedName().text,
                Feature::class
            ), ctx
        )

        visitFeatureType(ctx.featureType(), featureTyping)
        visitRelationshipBody(ctx.relationshipBody(), featureTyping)
        return featureTyping
    }

    private fun visitOwnedFeatureTyping(ctx: OwnedFeatureTypingContext?): Element {
        val ownedFeatureTyping = registry.registerFeatureTyping(ctx!!)
        visitFeatureType(ctx.featureType(), ownedFeatureTyping)
        return ownedFeatureTyping
    }

    private fun visitFeatureType(ctx: FeatureTypeContext?, featureTyping: FeatureTyping) {
        if (ctx!!.ownedFeatureChain() != null) {
            ParseUtil.addRelatedElement(featureTyping, visitOwnedFeatureChain(ctx.ownedFeatureChain()) as Relationship)
        } else {
            registry.addReferenceAssignment(
                ReferenceAssignment(
                    featureTyping,
                    "type",
                    ctx.qualifiedName().text,
                    Type::class
                ), ctx
            )
        }
    }

    private fun visitSubsetting(ctx: SubsettingContext?): Element {
        val subsetting = registry.registerSubsetting(ctx!!)
        ctx.identification()?.let { visitIdentification(it, subsetting) }

        val chidren = ctx.children
        var specIndex = 0
        while (":>" != chidren[specIndex].text && "subsets" != chidren[specIndex].text) {
            ++specIndex
        }
        if (chidren[specIndex - 1] is OwnedFeatureChainContext) {
            ParseUtil.addRelatedElement(
                subsetting,
                visitOwnedFeatureChain(chidren[specIndex - 1] as OwnedFeatureChainContext)
            )
        } else {
            registry.addReferenceAssignment(
                ReferenceAssignment(
                    subsetting,
                    "subsettingFeature",
                    chidren[specIndex - 1].text,
                    Feature::class
                ), ctx
            )
        }
        if (chidren[specIndex + 1] is OwnedFeatureChainContext) {
            ParseUtil.addRelatedElement(
                subsetting,
                visitOwnedFeatureChain(chidren[specIndex + 1] as OwnedFeatureChainContext)
            )
        } else {
            registry.addReferenceAssignment(
                ReferenceAssignment(
                    subsetting,
                    "subsettedFeature",
                    chidren[specIndex + 1].text,
                    Feature::class
                ), ctx
            )
        }

        visitRelationshipBody(ctx.relationshipBody(), subsetting)
        return subsetting
    }

    private fun visitOwnedSubsetting(ctx: OwnedSubsettingContext?): Element {
        val ownedSubsetting = registry.registerSubsetting(ctx!!)
        if (ctx.ownedFeatureChain() != null) {
            ParseUtil.addRelatedElement(ownedSubsetting, visitOwnedFeatureChain(ctx.ownedFeatureChain()))
        } else {
            registry.addReferenceAssignment(
                ReferenceAssignment(
                    ownedSubsetting,
                    "subsettedFeature",
                    ctx.qualifiedName().text,
                    Feature::class
                ), ctx
            )
        }
        return ownedSubsetting
    }

    private fun visitOwnedReferenceSubsetting(ctx: OwnedReferenceSubsettingContext?): Element {
        val ownedReferenceSubsetting = registry.registerSubsetting(ctx!!)
        if (ctx.ownedFeatureChain() != null) {
            ParseUtil.addRelatedElement(ownedReferenceSubsetting, visitOwnedFeatureChain(ctx.ownedFeatureChain()))
        } else {
            registry.addReferenceAssignment(
                ReferenceAssignment(
                    ownedReferenceSubsetting,
                    "referencedFeature",
                    ctx.qualifiedName().text,
                    Feature::class
                ), ctx
            )
        }
        return ownedReferenceSubsetting
    }

    private fun visitRedefinition(ctx: RedefinitionContext?): Element {
        val redefinition = registry.registerRedefinition(ctx!!)
        ctx.identification()?.let { visitIdentification(it, redefinition) }

        val chidren = ctx.children
        var specIndex = 0
        while ("::>" != chidren[specIndex].text && "redefines" != chidren[specIndex].text) {
            ++specIndex
        }
        if (chidren[specIndex - 1] is OwnedFeatureChainContext) {
            ParseUtil.addRelatedElement(
                redefinition,
                visitOwnedFeatureChain(chidren[specIndex - 1] as OwnedFeatureChainContext)
            )
        } else {
            registry.addReferenceAssignment(
                ReferenceAssignment(
                    redefinition,
                    "redefiningFeature",
                    chidren[specIndex - 1].text,
                    Feature::class
                ), ctx
            )
        }
        if (chidren[specIndex + 1] is OwnedFeatureChainContext) {
            ParseUtil.addRelatedElement(
                redefinition,
                visitOwnedFeatureChain(chidren[specIndex + 1] as OwnedFeatureChainContext)
            )
        } else {
            registry.addReferenceAssignment(
                ReferenceAssignment(
                    redefinition,
                    "redefinedFeature",
                    chidren[specIndex + 1].text,
                    Feature::class
                ), ctx
            )
        }

        visitRelationshipBody(ctx.relationshipBody(), redefinition)
        return redefinition
    }

    private fun visitOwnedRedefinition(ctx: OwnedRedefinitionContext?): Element {
        val ownedRedefinition = registry.registerRedefinition(ctx!!)
        if (ctx.ownedFeatureChain() != null) {
            ParseUtil.addRelatedElement(ownedRedefinition, visitOwnedFeatureChain(ctx.ownedFeatureChain()))
        } else {
            registry.addReferenceAssignment(
                ReferenceAssignment(
                    ownedRedefinition,
                    "redefinedFeature",
                    ctx.qualifiedName().text,
                    Feature::class
                ), ctx
            )
        }
        return ownedRedefinition
    }

    private fun visitFeatureConjugationPart(ctx: FeatureConjugationPartContext?, feature: Feature) {
        ParseUtil.addRelationship(feature, visitFeatureConjugation(ctx!!.featureConjugation()) as Relationship)
    }

    private fun visitFeatureConjugation(ctx: FeatureConjugationContext?): Element {
        val featureConjugation = registry.registerConjugation(ctx!!)
        registry.addReferenceAssignment(
            ReferenceAssignment(
                featureConjugation,
                "originalType",
                ctx.qualifiedName().text,
                Feature::class
            ), ctx
        )
        return featureConjugation
    }

    private fun visitValuePart(ctx: ValuePartContext?, feature: Feature) {
        ParseUtil.addRelationship(feature, visitFeatureValue(ctx!!.featureValue()) as Relationship)
    }

    private fun visitFeatureValue(ctx: FeatureValueContext?): Element {
        val featureValue = registry.registerFeatureValue(ctx!!)
        featureValue.isInitial = ctx.DEFINE() != null
        featureValue.isDefault = ctx.DEFAULT() != null
        ParseUtil.addRelatedElement(featureValue, visitOwnedExpression(ctx.ownedExpression()))
        return featureValue
    }

    private fun visitMultiplicity(ctx: MultiplicityContext?): Element {
        val multiplicity = registry.registerMultiplicity(ctx!!)
        if (ctx.multiplicitySubset() != null) visitMultiplicitySubset(ctx.multiplicitySubset(), multiplicity)
        if (ctx.multiplicityRange() != null) visitMultiplicityRange(ctx.multiplicityRange(), multiplicity)
        return multiplicity
    }

    private fun visitMultiplicitySubset(ctx: MultiplicitySubsetContext?, multiplicity: Multiplicity) {
        ctx!!.identification()?.let { visitIdentification(it, multiplicity) }
        visitSubsets(ctx.subsets(), multiplicity)
        visitTypeBody(ctx.typeBody(), multiplicity)
    }

    private fun visitMultiplicityRange(ctx: MultiplicityRangeContext?, multiplicity: Multiplicity) {
        ctx!!.identification()?.let { visitIdentification(it, multiplicity) }
       //todo visitMultiplicityBounds(ctx.multiplicityBounds(), multiplicity)
        visitTypeBody(ctx.typeBody(), multiplicity)
    }

    private fun visitOwnedMultiplicity(ctx: OwnedMultiplicityContext?): Element {
        val owningMembership = registry.registerOwningMembership(ctx!!)
        ParseUtil.addRelatedElement(
            owningMembership, visitOwnedMultiplicityRange(ctx.ownedMultiplicityRange())
        )
        return owningMembership
    }

    private fun visitOwnedMultiplicityRange(ctx: OwnedMultiplicityRangeContext?): Element {
        val multiplicityRange = registry.registerMultiplicityRange(ctx!!)
        visitMultiplicityBounds(ctx.multiplicityBounds(),multiplicityRange)
        return multiplicityRange
    }

    private fun visitMultiplicityBounds(ctx: MultiplicityBoundsContext?,multiplicityRange: MultiplicityRange) {
        // TODO: Allow general expressions for bounds. (Causes LL parsing issues.)
        ctx?.multiplicityExpressionMember()?.forEach { multiplicityExpressionMemberContext ->
            ParseUtil.addRelationship(multiplicityRange,visitMultiplicityExpressionMember(multiplicityExpressionMemberContext) as Relationship)
        }
    }

    private fun visitMultiplicityExpressionMember(ctx: MultiplicityExpressionMemberContext?): Element {
        val owningMembership = registry.registerOwningMembership(ctx!!)
        if(ctx.literalExpression()!=null) ParseUtil.addRelatedElement(owningMembership,visitLiteralExpression(ctx.literalExpression()))
        if(ctx.featureReferenceExpression()!=null) ParseUtil.addRelatedElement(owningMembership,visitFeatureReferenceExpression(ctx.featureReferenceExpression()))
        return owningMembership
    }

    private fun visitDataType(ctx: DataTypeContext?): Element {
        val dataType = registry.registerDataType(ctx!!)
        visitTypePrefix(ctx.typePrefix(),dataType)
        visitClassifierDeclaration(ctx.classifierDeclaration(),dataType)
        visitTypeBody(ctx.typeBody(),dataType)
        return dataType
    }

    private fun visitClass(ctx: ClassContext?): Element? {
        if (ctx == null) return null
        val classType = registry.registerClass(ctx)
        visitTypePrefix(ctx.typePrefix(), classType)
        visitClassifierDeclaration(ctx.classifierDeclaration(), classType)
        visitTypeBody(ctx.typeBody(), classType)
        return classType
    }

    private fun visitStructure(ctx: StructureContext?): Element? {
        if (ctx == null) return null
        val structure = registry.registerStructure(ctx)
        visitTypePrefix(ctx.typePrefix(), structure)
        visitClassifierDeclaration(ctx.classifierDeclaration(), structure)
        visitTypeBody(ctx.typeBody(), structure)
        return structure
    }

    private fun visitAssociation(ctx: AssociationContext?): Element? {
        if (ctx == null) return null
        val association = registry.registerAssociation(ctx)
        visitTypePrefix(ctx.typePrefix(), association)
        visitClassifierDeclaration(ctx.classifierDeclaration(), association)
        visitTypeBody(ctx.typeBody(), association)
        return association
    }

    private fun visitAssociationStructure(ctx: AssociationStructureContext?): Element? {
        if (ctx == null) return null
        val associationStructure = registry.registerAssociationStructure(ctx)
        visitTypePrefix(ctx.typePrefix(), associationStructure)
        visitClassifierDeclaration(ctx.classifierDeclaration(), associationStructure)
        visitTypeBody(ctx.typeBody(), associationStructure)
        return associationStructure
    }

    private fun visitConnector(ctx: ConnectorContext?): Element {
        val connector = registry.registerConnector(ctx!!)
        visitFeaturePrefix(ctx.featurePrefix(),connector)
        if(ctx.connectorDeclaration()!=null){
            visitConnectorDeclaration(ctx.connectorDeclaration(),connector)
        } else{
            ctx.featureDeclaration()?.let { visitFeatureDeclaration(it,connector) }
            ctx.valuePart()?.let { visitValuePart(it,connector) }
        }
        return connector
    }

    private fun visitConnectorDeclaration(ctx: ConnectorDeclarationContext?,connector:Connector) {
        ctx?.binaryConnectorDeclaration()?.let { visitBinaryConnectorDeclaration(it,connector) }
        ctx?.naryConnectorDeclaration()?.let { visitNaryConnectorDeclaration(it,connector) }
    }

    private fun visitBinaryConnectorDeclaration(ctx: BinaryConnectorDeclarationContext?,connector:Connector) {
        if(ctx?.featureDeclaration()!=null) visitFeatureDeclaration(ctx.featureDeclaration(),connector)
        if(ctx?.isSufficient!=null) connector.isSufficient = true
        ctx?.connectorEndMember()?.forEach { connectorEndMemberContext ->
            ParseUtil.addRelationship(connector,visitConnectorEndMember(connectorEndMemberContext) as Relationship)
        }
    }

    private fun visitNaryConnectorDeclaration(ctx: NaryConnectorDeclarationContext?,connector:Connector) {
        ctx!!.featureDeclaration()?.let { visitFeatureDeclaration(it,connector) }
        ctx.connectorEndMember().forEach {
            ParseUtil.addRelationship(connector,visitConnectorEndMember(it) as Relationship)
        }
    }

    private fun visitConnectorEndMember(ctx: ConnectorEndMemberContext?): Element {
        val endFeatureMembership = registry.registerEndFeatureMembership(ctx!!)
        ParseUtil.addRelatedElement(endFeatureMembership,visitConnectorEnd(ctx.connectorEnd()))
        return endFeatureMembership
    }

    private fun visitConnectorEnd(ctx: ConnectorEndContext?): Element {
        val feature = registry.registerFeature(ctx!!)
        ctx.declaredName?.let { feature.declaredName=it.text }
        ParseUtil.addRelationship(feature,visitOwnedReferenceSubsetting(ctx.ownedReferenceSubsetting()) as Relationship)
        ctx.ownedMultiplicity()?.let { ParseUtil.addRelationship(feature,visitOwnedMultiplicity(it) as Relationship)  }
        return feature
    }

    private fun visitBindingConnector(ctx: BindingConnectorContext?): Element {
        TODO()
    }

    private fun visitBindingConnectorDeclaration(ctx: BindingConnectorDeclarationContext?): Element {
        TODO()
    }

    private fun visitSuccession(ctx: SuccessionContext?): Element {
        TODO()
    }

    private fun visitSuccessionDeclaration(ctx: SuccessionDeclarationContext?): Element {
        TODO()
    }

    private fun visitBehavior(ctx: BehaviorContext?): Element {
        TODO()
    }

    private fun visitStep(ctx: StepContext?): Element {
        TODO()
    }

    private fun visitStepDeclaration(ctx: StepDeclarationContext?): Element {
        TODO()
    }

    private fun visitFunction(ctx: FunctionContext?): Element {
        TODO()
    }

    private fun visitFunctionBody(ctx: FunctionBodyContext?): Element {
        TODO()
    }

    private fun visitFunctionBodyPart(ctx: FunctionBodyPartContext?): Element {
        TODO()
    }

    private fun visitReturnFeatureMember(ctx: ReturnFeatureMemberContext?): Element {
        TODO()
    }

    private fun visitResultExpressionMember(ctx: ResultExpressionMemberContext?): Element {
        TODO()
    }

    private fun visitExpression(ctx: ExpressionContext?): Element {
        TODO()
    }

    private fun visitExpressionDeclaration(ctx: ExpressionDeclarationContext?): Element {
        TODO()
    }

    private fun visitPredicate(ctx: PredicateContext?): Element {
        TODO()
    }

    private fun visitBooleanExpression(ctx: BooleanExpressionContext?): Element {
        TODO()
    }

    private fun visitInvariant(ctx: InvariantContext?): Element {
        TODO()
    }

    private fun visitInteraction(ctx: InteractionContext?): Element {
        TODO()
    }

    private fun visitItemFlow(ctx: ItemFlowContext?): Element {
        TODO()
    }

    private fun visitSuccessionItemFlow(ctx: SuccessionItemFlowContext?): Element {
        TODO()
    }

    private fun visitItemFlowDeclaration(ctx: ItemFlowDeclarationContext?): Element {
        TODO()
    }

    private fun visitItemFeatureMember(ctx: ItemFeatureMemberContext?): Element {
        TODO()
    }

    private fun visitItemFeature(ctx: ItemFeatureContext?): Element {
        TODO()
    }

    private fun visitItemFeatureSpecializationPart(ctx: ItemFeatureSpecializationPartContext?): Element {
        TODO()
    }

    private fun visitItemFlowEndMember(ctx: ItemFlowEndMemberContext?): Element {
        TODO()
    }

    private fun visitItemFlowEnd(ctx: ItemFlowEndContext?): Element {
        TODO()
    }

    private fun visitItemFlowEndSubsetting(ctx: ItemFlowEndSubsettingContext?): Element {
        TODO()
    }

    private fun visitFeatureChainPrefix(ctx: FeatureChainPrefixContext?): Element {
        TODO()
    }

    private fun visitItemFlowFeatureMember(ctx: ItemFlowFeatureMemberContext?): Element {
        TODO()
    }

    private fun visitItemFlowFeature(ctx: ItemFlowFeatureContext?): Element {
        TODO()
    }

    private fun visitItemFlowRedefinition(ctx: ItemFlowRedefinitionContext?): Element {
        TODO()
    }

    private fun visitMetaclass(ctx: MetaclassContext?): Element {
        val metaclass = registry.registerMetaclass(ctx!!)
        visitTypePrefix(ctx.typePrefix(),metaclass)
        visitClassifierDeclaration(ctx.classifierDeclaration(),metaclass)
        visitTypeBody(ctx.typeBody(),metaclass)
        return metaclass
    }

    private fun visitPrefixMetadataAnnotation(ctx: PrefixMetadataAnnotationContext?): Element {
        val annotation = registry.registerAnnotation(ctx!!)
        ParseUtil.addRelatedElement(annotation,visitPrefixMetadataFeature(ctx.prefixMetadataFeature()))
        return annotation
    }

    private fun visitPrefixMetadataMember(ctx: PrefixMetadataMemberContext?): Element {
        val owningMembership = registry.registerOwningMembership(ctx!!)
        ParseUtil.addRelatedElement(owningMembership,visitPrefixMetadataFeature(ctx.prefixMetadataFeature()))
        return owningMembership
    }

    private fun visitPrefixMetadataFeature(ctx: PrefixMetadataFeatureContext?): Element {
        val metadataFeature = registry.registerMetadataFeature(ctx!!)
        ParseUtil.addRelationship(metadataFeature,visitMetadataTyping(ctx.metadataTyping()) as Relationship)
        return metadataFeature
    }

    private fun visitMetadataFeature(ctx: MetadataFeatureContext?): Element {
        val metadataFeature = registry.registerMetadataFeature(ctx!!)
        ctx.prefixMetadataMember().forEach {
            ParseUtil.addRelationship(metadataFeature,visitPrefixMetadataMember(it) as Relationship)
        }
        visitMetadataFeatureDeclaration(ctx.metadataFeatureDeclaration(),metadataFeature)
        ctx.annotation().forEach {
            ParseUtil.addRelationship(metadataFeature,visitAnnotation(it) as Relationship)
        }
        visitMetadataBody(ctx.metadataBody(),metadataFeature)
        return metadataFeature
    }

    private fun visitMetadataFeatureDeclaration(ctx: MetadataFeatureDeclarationContext?,metadataFeature: MetadataFeature) {
        ctx!!.identification()?.let { visitIdentification(it,metadataFeature) }
        ParseUtil.addRelationship(metadataFeature,visitMetadataTyping(ctx.metadataTyping()) as Relationship)
    }

    private fun visitMetadataTyping(ctx: MetadataTypingContext?): Element {
        val featureTyping = registry.registerFeatureTyping(ctx!!)
        registry.addReferenceAssignment(
            ReferenceAssignment(
              featureTyping,
                "type",
                ctx.qualifiedName().text,
                Metadata::class
            ),ctx
        )
        return featureTyping
    }

    private fun visitMetadataBody(ctx: MetadataBodyContext?,feature: Feature) {
        ctx?.children?.forEach {
            ParseUtil.addRelationship(feature,when(it){
                is NonFeatureMemberContext -> visitNonFeatureMember(it)
                is MetadataBodyFeatureMemberContext -> visitMetadataBodyFeatureMember(it)
                is AliasMemberContext -> visitAliasMember(it)
                is ImportRuleContext -> visitImportRule(it)
                else -> {
                    throw ParsingException("metadataBody", ctx, registry.fileName)
                }
            } as Relationship)
        }
    }

    private fun visitMetadataBodyFeatureMember(ctx: MetadataBodyFeatureMemberContext?): Element {
        val featureMembership = registry.registerFeatureMembership(ctx!!)
        ParseUtil.addRelatedElement(featureMembership,visitMetadataBodyFeature(ctx.metadataBodyFeature()))
        return featureMembership
    }

    private fun visitMetadataBodyFeature(ctx: MetadataBodyFeatureContext?): Element {
        val feature = registry.registerFeature(ctx!!)
        ParseUtil.addRelationship(feature,visitOwnedRedefinition(ctx.ownedRedefinition()) as Relationship)
        ctx.featureSpecializationPart()?.let { visitFeatureSpecializationPart(it,feature) }
        ctx.valuePart()?.let { visitValuePart(it,feature) }
        visitMetadataBody(ctx.metadataBody(),feature)
        return feature
    }

    private fun visitExpressionBody(ctx: ExpressionBodyContext?): Element {
        val expression = registry.registerExpression(ctx!!)
        visitFunctionBodyPart(ctx.functionBodyPart()) //todo
        return expression
    }

    private fun visitOwnedExpressionMember(ctx: OwnedExpressionMemberContext?): Element {
        TODO()
    }

    private fun visitOwnedExpression(ctx: OwnedExpressionContext?): Element {
        TODO()
    }

    private fun visitOwnedExpressionReference(ctx: OwnedExpressionReferenceContext?): Element {
        TODO()
    }

    private fun visitConditionalExpression(ctx: ConditionalExpressionContext?): Element {
        TODO()
    }

    private fun visitConditionalOperator(ctx: ConditionalOperatorContext?): Element {
        TODO()
    }

    private fun visitNullCoalescingExpression(ctx: NullCoalescingExpressionContext?): Element {
        TODO()
    }

    private fun visitNullCoalescingOperator(ctx: NullCoalescingOperatorContext?): Element {
        TODO()
    }

    private fun visitImpliesExpressionReference(ctx: ImpliesExpressionReferenceContext?): Element {
        TODO()
    }

    private fun visitImpliesExpressionMember(ctx: ImpliesExpressionMemberContext?): Element {
        TODO()
    }

    private fun visitImpliesExpression(ctx: ImpliesExpressionContext?): Element {
        TODO()
    }

    private fun visitImpliesOperator(ctx: ImpliesOperatorContext?): Element {
        TODO()
    }

    private fun visitOrExpressionReference(ctx: OrExpressionReferenceContext?): Element {
        TODO()
    }

    private fun visitOrExpressionMember(ctx: OrExpressionMemberContext?): Element {
        TODO()
    }

    private fun visitOrExpression(ctx: OrExpressionContext?): Element {
        TODO()
    }

    private fun visitOrOperator(ctx: OrOperatorContext?): Element {
        TODO()
    }

    private fun visitConditionalOrOperator(ctx: ConditionalOrOperatorContext?): Element {
        TODO()
    }

    private fun visitXorExpressionReference(ctx: XorExpressionReferenceContext?): Element {
        TODO()
    }

    private fun visitXorExpressionMember(ctx: XorExpressionMemberContext?): Element {
        TODO()
    }

    private fun visitXorExpression(ctx: XorExpressionContext?): Element {
        TODO()
    }

    private fun visitXorOperator(ctx: XorOperatorContext?): Element {
        TODO()
    }

    private fun visitAndExpression(ctx: AndExpressionContext?): Element {
        TODO()
    }

    private fun visitAndOperator(ctx: AndOperatorContext?): Element {
        TODO()
    }

    private fun visitConditionalAndOperator(ctx: ConditionalAndOperatorContext?): Element {
        TODO()
    }

    private fun visitEqualityExpressionReference(ctx: EqualityExpressionReferenceContext?): Element {
        TODO()
    }

    private fun visitEqualityExpressionMember(ctx: EqualityExpressionMemberContext?): Element {
        TODO()
    }

    private fun visitEqualityExpression(ctx: EqualityExpressionContext?): Element {
        TODO()
    }

    private fun visitEqualityOperator(ctx: EqualityOperatorContext?): Element {
        TODO()
    }

    private fun visitClassificationExpression(ctx: ClassificationExpressionContext?): Element {
        TODO()
    }

    private fun visitClassificationTestOperator(ctx: ClassificationTestOperatorContext?): Element {
        TODO()
    }

    private fun visitMetaClassificationTestOperator(ctx: MetaClassificationTestOperatorContext?): Element {
        TODO()
    }

    private fun visitCastOperator(ctx: CastOperatorContext?): Element {
        TODO()
    }

    private fun visitMetaCastOperator(ctx: MetaCastOperatorContext?): Element {
        TODO()
    }

    private fun visitMetadataReference(ctx: MetadataReferenceContext?): Element {
        TODO()
    }

    private fun visitTypeReferenceMember(ctx: TypeReferenceMemberContext?): Element {
        TODO()
    }

    private fun visitTypeResultMember(ctx: TypeResultMemberContext?): Element {
        TODO()
    }

    private fun visitTypeReference(ctx: TypeReferenceContext?): Element {
        TODO()
    }

    private fun visitReferenceTyping(ctx: ReferenceTypingContext?): Element {
        TODO()
    }

    private fun visitSelfReferenceExpression(ctx: SelfReferenceExpressionContext?): Element {
        TODO()
    }

    private fun visitSelfReferenceMember(ctx: SelfReferenceMemberContext?): Element {
        TODO()
    }

    private fun visitEmptyFeature(ctx: EmptyFeatureContext?): Element {
        TODO()
    }

    private fun visitRelationalExpression(ctx: RelationalExpressionContext?): Element {
        TODO()
    }

    private fun visitRelationalOperator(ctx: RelationalOperatorContext?): Element {
        TODO()
    }

    private fun visitRangeExpression(ctx: RangeExpressionContext?): Element {
        TODO()
    }

    private fun visitAdditiveExpression(ctx: AdditiveExpressionContext?): Element {
        TODO()
    }

    private fun visitAdditiveOperator(ctx: AdditiveOperatorContext?): Element {
        TODO()
    }

    private fun visitMultiplicativeExpression(ctx: MultiplicativeExpressionContext?): Element {
        TODO()
    }

    private fun visitMultiplicativeOperator(ctx: MultiplicativeOperatorContext?): Element {
        TODO()
    }

    private fun visitExponentiationExpression(ctx: ExponentiationExpressionContext?): Element {
        TODO()
    }

    private fun visitExponentiationOperator(ctx: ExponentiationOperatorContext?): Element {
        TODO()
    }

    private fun visitUnaryExpression(ctx: UnaryExpressionContext?): Element {
        TODO()
    }

    private fun visitUnaryOperator(ctx: UnaryOperatorContext?): Element {
        TODO()
    }

    private fun visitExtentExpression(ctx: ExtentExpressionContext?): Element {
        TODO()
    }

    private fun visitPrimaryExpression(ctx: PrimaryExpressionContext?): Element {
        TODO()
    }

    private fun visitFunctionReferenceExpression(ctx: FunctionReferenceExpressionContext?): Element {
        TODO()
    }

    private fun visitFunctionReferenceMember(ctx: FunctionReferenceMemberContext?): Element {
        TODO()
    }

    private fun visitFunctionReference(ctx: FunctionReferenceContext?): Element {
        TODO()
    }

    private fun visitFeatureChainMember(ctx: FeatureChainMemberContext?): Element {
        TODO()
    }

    private fun visitBaseExpression(ctx: BaseExpressionContext?): Element {
        TODO()
    }

    private fun visitBodyExpression(ctx: BodyExpressionContext?): Element {
        TODO()
    }

    private fun visitExpressionBodyMember(ctx: ExpressionBodyMemberContext?): Element {
        TODO()
    }

    private fun visitBodyParameterMember(ctx: BodyParameterMemberContext?): Element {
        TODO()
    }

    private fun visitBodyParameter(ctx: BodyParameterContext?): Element {
        TODO()
    }

    private fun visitSequenceExpression(ctx: SequenceExpressionContext?): Element {
        TODO()
    }

    private fun visitFeatureReferenceExpression(ctx: FeatureReferenceExpressionContext?): Element {
        TODO()
    }

    private fun visitFeatureReferenceMember(ctx: FeatureReferenceMemberContext?): Element {
        TODO()
    }

    private fun visitMetadataAccessExpression(ctx: MetadataAccessExpressionContext?): Element {
        TODO()
    }

    private fun visitInvocationExpression(ctx: InvocationExpressionContext?): Element {
        TODO()
    }

    private fun visitOwnedFeatureChain(ctx: OwnedFeatureChainContext?): Element {
        TODO()
    }

    private fun visitFeatureChain(ctx: FeatureChainContext?): Element {
        TODO()
    }

    private fun visitOwnedFeatureChaining(ctx: OwnedFeatureChainingContext?): Element {
        TODO()
    }

    private fun visitArgumentList(ctx: ArgumentListContext?): Element {
        TODO()
    }

    private fun visitPositionalArgumentList(ctx: PositionalArgumentListContext?): Element {
        TODO()
    }

    private fun visitArgumentMember(ctx: ArgumentMemberContext?): Element {
        TODO()
    }

    private fun visitArgument(ctx: ArgumentContext?): Element {
        TODO()
    }

    private fun visitNamedArgumentList(ctx: NamedArgumentListContext?): Element {
        TODO()
    }

    private fun visitNamedArgumentMember(ctx: NamedArgumentMemberContext?): Element {
        TODO()
    }

    private fun visitNamedArgument(ctx: NamedArgumentContext?): Element {
        TODO()
    }

    private fun visitParameterRedefinition(ctx: ParameterRedefinitionContext?): Element {
        TODO()
    }

    private fun visitArgumentValue(ctx: ArgumentValueContext?): Element {
        TODO()
    }

    private fun visitNullExpression(ctx: NullExpressionContext?): Element {
        TODO()
    }

    private fun visitLiteralExpression(ctx: LiteralExpressionContext?): Element {
        TODO()
    }

    private fun visitLiteralBoolean(ctx: LiteralBooleanContext?): Element {
        TODO()
    }

    private fun visitBooleanValue(ctx: BooleanValueContext?): Element {
        TODO()
    }

    private fun visitLiteralString(ctx: LiteralStringContext?): Element {
        TODO()
    }

    private fun visitLiteralInteger(ctx: LiteralIntegerContext?): Element {
        TODO()
    }

    private fun visitLiteralReal(ctx: LiteralRealContext?): Element {
        TODO()
    }

    private fun visitRealValue(ctx: RealValueContext?): Element {
        TODO()
    }

    private fun visitLiteralInfinity(ctx: LiteralInfinityContext?): Element {

        TODO()
    }

    //todo: ctx: SysmlParserParser.ExpressionBodyContext?
    override fun visitExpressionBody(ctx: SysmlParserParser.ExpressionBodyContext?): Element? {
        val expression = registry.registerExpression(ctx!!)
        TODO()
    }
}