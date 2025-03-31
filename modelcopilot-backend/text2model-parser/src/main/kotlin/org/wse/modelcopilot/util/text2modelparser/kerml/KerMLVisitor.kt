package org.wse.modelcopilot.util.text2modelparser.kerml

import org.antlr.v4.runtime.CharStreams
import org.antlr.v4.runtime.CommonTokenStream
import org.antlr.v4.runtime.DefaultErrorStrategy
import org.antlr.v4.runtime.ParserRuleContext
import org.wse.modelcopilot.metamodel.generated.kerml.elements.*
import org.wse.modelcopilot.text2modelparser.KerMLParserLexer
import org.wse.modelcopilot.text2modelparser.KerMLParserParser
import org.wse.modelcopilot.text2modelparser.KerMLParserParser.*
import org.wse.modelcopilot.text2modelparser.SysmlParserParser
import org.wse.modelcopilot.util.text2modelparser.base.*
import org.wse.modelcopilot.util.text2modelparser.base.finder.*
import org.wse.modelcopilot.util.text2modelparser.exceptions.ParsingException

/**
 * 将KerML代码文件解析为model instance
 */
class KerMLVisitor : BaseVisitor() {

    val registry = ElementRegistry()
    /**
     * 入口函数
     * @param file 要解析的文件
     * @param errorListener 解析的错误监听器，保存解析遇到的错误
     * @param globalScope 顶层作用域
     */
    override fun parse(file: ModelCodeFile, errorListener: ErrorListener, globalScope: Scope): Element? {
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

        registry.init(globalScope, file)
        val rootNamespace = visitRootNamespace(root.rootNamespace())
        file.isParsed = true
        registry.importList.forEach {
            file.importList.add(registry.getDecl(it)!!)
        }
        file.referenceList.addAll(registry.getReferenceAssignments())
        file.rootDecl = rootNamespace.let { registry.getDecl(it) }
        file.rootDecl?.owningScope = globalScope
        file.rootDecl?.let { globalScope.merge(it.ownedScope) } // 将该文件下的内容加入全局作用域
        file.globalSymbolTable.putAll(registry.globalSymbolTable)

        return rootNamespace
    }


    private fun visitRoot(ctx: RootContext?): Element {
        TODO()
    }

    private fun visitRootNamespace(ctx: RootNamespaceContext?): Element {
        val namespace = registry.curNamespace ?: registry.registerNamespace(ctx!!).also {
            registry.curNamespace = it
        }

        registry.enterNamespace(namespace)
        ctx!!.namespaceBodyElement()?.forEach { namespaceBodyElementContext ->
            visitNamespaceBodyElement(namespaceBodyElementContext, namespace)
        }
        registry.exitNamespace(ctx)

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
            else -> throw ParsingException("OwnedRelatedElements", ctx, registry.file.name)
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
        visitRelationshipBody(ctx.relationshipBody(), dependency)

        return dependency
    }

    private fun visitAnnotation(ctx: AnnotationContext?): Element {
        val annotation = registry.registerAnnotation(ctx!!)

        ctx.qualifiedName()?.let {
            registry.addReferenceAssignment(
                ReferenceAssignment(
                    registry.getDecl(annotation)!!,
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
            else -> throw ParsingException("AnnotatingElement", ctx, registry.file.name)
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
            membership.visibility = KerMLParseUtil.visibilityFromStr(ctx.visibilityIndicator().text)
        } else {
            membership.visibility = VisibilityKind.PUBLIC
        }
    }

    private fun visitNamespaceMember(ctx: NamespaceMemberContext?): Element? {
        if (ctx == null) return null

        return when {
            ctx.nonFeatureMember() != null -> visitNonFeatureMember(ctx.nonFeatureMember())
            ctx.namespaceFeatureMember() != null -> visitNamespaceFeatureMember(ctx.namespaceFeatureMember())
            else -> throw ParsingException("NamespaceMember", ctx, registry.file.name)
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
                    registry.getDecl(membership)!!,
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

        import.visibility = KerMLParseUtil.visibilityFromStr(ctx.visibilityIndicator().text)
        if (ctx.ALL() != null) {
            import.isImportAll = true
        } else {
            import.isImportAll = false
        }
    }

    private fun visitImportRule(ctx: ImportRuleContext?): Element? {
        if (ctx == null) return null

        val importElement = if (ctx.membershipImport() != null) {
            visitMembershipImport(ctx.membershipImport())
        } else {
            visitNamespaceImport(ctx.namespaceImport())
        }
        visitRelationshipBody(ctx.relationshipBody(), importElement as Import)

        return importElement
    }

    private fun visitMembershipImport(ctx: MembershipImportContext?): Element? {
        if (ctx == null) return null

        val membershipImport = registry.registerMembershipImport(ctx)
        visitImportPrefix(ctx.importPrefix(), membershipImport)
        visitImportedMembership(ctx.importedMembership(), membershipImport)

        return membershipImport
    }

    private fun visitImportedMembership(ctx: ImportedMembershipContext?, membershipImport: MembershipImport) {
        if (ctx == null) return

        membershipImport.isRecursive = ctx.DOUBLE_STAR() != null
        registry.addReferenceAssignment(
            ImportAssignment(
                registry.getDecl(membershipImport)!!,
                importedName = ctx.qualifiedName().text
            ), ctx
        )
    }

    private fun visitNamespaceImport(ctx: NamespaceImportContext?): Element? {
        if (ctx == null) return null

        val namespaceImport = registry.registerNamespaceImport(ctx)
        visitImportPrefix(ctx.importPrefix(), namespaceImport)
        if (ctx.importedNamespace() != null) {
            visitImportedNamespace(ctx.importedNamespace(), namespaceImport)
        } else {
            ParseUtil.addRelatedElement(namespaceImport, visitFilterPackage(ctx.filterPackage())!!)
        }

        return namespaceImport
    }

    private fun visitImportedNamespace(ctx: ImportedNamespaceContext?, namespaceImport: NamespaceImport) {
        if (ctx == null) return

        namespaceImport.isRecursive = ctx.DOUBLE_STAR() != null
        registry.addReferenceAssignment(
            ImportAssignment(
                registry.getDecl(namespaceImport)!!,
                importedName = ctx.qualifiedName().text
            ), ctx
        )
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
            else -> throw ParsingException("FilterPackageImport", ctx, registry.file.name)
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

        elementFilterMembership.visibility = KerMLParseUtil.visibilityFromStr("private")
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

    private fun visitMemberElement(ctx: MemberElementContext?): Element? {
        if (ctx == null) return null

        return when {
            ctx.annotatingElement() != null -> visitAnnotatingElement(ctx.annotatingElement())
            ctx.nonFeatureElement() != null -> visitNonFeatureElement(ctx.nonFeatureElement())
            else -> throw ParsingException("MemberElement", ctx, registry.file.name)
        }
    }

    private fun visitNonFeatureElement(ctx: NonFeatureElementContext?): Element? {
        if (ctx == null) return null

        return when {
            ctx.dependency() != null -> visitDependency(ctx.dependency())
            ctx.namespace() != null -> visitNamespace(ctx.namespace())
            ctx.package_() != null -> visitPackage(ctx.package_())
            ctx.libraryPackage() != null -> visitLibraryPackage(ctx.libraryPackage())
            ctx.multiplicity() != null -> visitMultiplicity(ctx.multiplicity())
            ctx.type() != null -> visitType(ctx.type())
            ctx.classifier() != null -> visitClassifier(ctx.classifier())
            ctx.class_() != null -> visitClass(ctx.class_())
            ctx.structure() != null -> visitStructure(ctx.structure())
            ctx.metaclass() != null -> visitMetaclass(ctx.metaclass())
            ctx.dataType() != null -> visitDataType(ctx.dataType())
            ctx.association() != null -> visitAssociation(ctx.association())
            ctx.associationStructure() != null -> visitAssociationStructure(ctx.associationStructure())
            ctx.interaction() != null -> visitInteraction(ctx.interaction())
            ctx.behavior() != null -> visitBehavior(ctx.behavior())
            ctx.function() != null -> visitFunction(ctx.function())
            ctx.predicate() != null -> visitPredicate(ctx.predicate())
            ctx.specialization() != null -> visitSpecialization(ctx.specialization())
            ctx.conjugation() != null -> visitConjugation(ctx.conjugation())
            ctx.featureTyping() != null -> visitFeatureTyping(ctx.featureTyping())
            ctx.subclassification() != null -> visitSubclassification(ctx.subclassification())
            ctx.disjoining() != null -> visitDisjoining(ctx.disjoining())
            ctx.featureInverting() != null -> visitFeatureInverting(ctx.featureInverting())
            ctx.subsetting() != null -> visitSubsetting(ctx.subsetting())
            ctx.redefinition() != null -> visitRedefinition(ctx.redefinition())
            ctx.typeFeaturing() != null -> visitTypeFeaturing(ctx.typeFeaturing())
            else -> throw ParsingException("NonFeatureElement", ctx, registry.file.name)
        }
    }

    private fun visitFeatureElement(ctx: FeatureElementContext?): Element? {
        if (ctx == null) return null

        return when {
            ctx.feature() != null -> visitFeature(ctx.feature())
            ctx.step() != null -> visitStep(ctx.step())
            ctx.expression() != null -> visitExpression(ctx.expression())
            ctx.booleanExpression() != null -> visitBooleanExpression(ctx.booleanExpression())
            ctx.invariant() != null -> visitInvariant(ctx.invariant())
            ctx.connector() != null -> visitConnector(ctx.connector())
            ctx.bindingConnector() != null -> visitBindingConnector(ctx.bindingConnector())
            ctx.succession() != null -> visitSuccession(ctx.succession())
            ctx.itemFlow() != null -> visitItemFlow(ctx.itemFlow())
            ctx.successionItemFlow() != null -> visitSuccessionItemFlow(ctx.successionItemFlow())
            else -> throw ParsingException("FeatureElement", ctx, registry.file.name)
        }
    }

    private fun visitPackage(ctx: PackageContext?): Element? {
        if (ctx == null) return null

        val package_ = registry.registerPackage(ctx)

        ctx.prefixMetadataMember()?.forEach { prefixMetadataMemberContext ->
            visitPrefixMetadataMember(prefixMetadataMemberContext)?.let {
                ParseUtil.addRelationship(package_, it as Relationship)
            }
        }
        visitPackageDeclaration(ctx.packageDeclaration(), package_)
        visitPackageBody(ctx.packageBody(), package_)

        return package_
    }

    private fun visitLibraryPackage(ctx: LibraryPackageContext?): Element? {
        if (ctx == null) return null

        val libraryPackage = registry.registerLibraryPackage(ctx)

        libraryPackage.isStandard = ctx.STANDARD() != null
        ctx.prefixMetadataMember()?.forEach { prefixMetadataMemberContext ->
            visitPrefixMetadataMember(prefixMetadataMemberContext)?.let {
                ParseUtil.addRelationship(libraryPackage, it as Relationship)
            }
        }
        visitPackageDeclaration(ctx.packageDeclaration(), libraryPackage)
        visitPackageBody(ctx.packageBody(), libraryPackage)

        return libraryPackage
    }

    private fun visitPackageDeclaration(ctx: PackageDeclarationContext?, package_: Package) {
        if (ctx == null) return

        visitIdentification(ctx.identification(), package_)
    }

    private fun visitPackageBody(ctx: PackageBodyContext?, namespace: Namespace) {
        if (ctx == null) return

        if (ctx.SEMI() != null) return
        else {
            registry.enterNamespace(namespace)
            ctx.namespaceMember()?.forEach { namespaceMemberContext ->
                visitNamespaceMember(namespaceMemberContext).let {
                    ParseUtil.addRelationship(namespace, it as Relationship)
                }
            }
            ctx.elementFilterMember()?.forEach { elementFilterMemberContext ->
                visitElementFilterMember(elementFilterMemberContext).let {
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

    private fun visitElementFilterMember(ctx: ElementFilterMemberContext?): Element {
        val elementFilterMembership = registry.registerElementFilterMembership(ctx!!)

        visitMemberPrefix(ctx.memberPrefix(), elementFilterMembership)
        visitOwnedExpression(ctx.ownedExpression)?.let {
            ParseUtil.addRelatedElement(elementFilterMembership, it)
        }

        return elementFilterMembership
    }

    private fun visitTypePrefix(ctx: TypePrefixContext?, type: Type) {
        if (ctx == null) return

        type.isAbstract = ctx.isAbstract != null
        ctx.prefixMetadataMember().forEach { prefixMetadataMemberContext ->
            ParseUtil.addRelationship(type, visitPrefixMetadataMember(prefixMetadataMemberContext) as Relationship)
        }
    }

    private fun visitType(ctx: TypeContext?): Element {
        val type = registry.registerType(ctx!!)

        visitTypePrefix(ctx.typePrefix(), type)
        visitTypeDeclaration(ctx.typeDeclaration(), type)
        visitTypeBody(ctx.typeBody(), type)

        return type
    }

    private fun visitTypeDeclaration(ctx: TypeDeclarationContext?, type: Type) {
        if (ctx == null) return

        type.isSufficient = ctx.isSufficient != null
        visitIdentification(ctx.identification(), type)
        visitOwnedMultiplicity(ctx.ownedMultiplicity)?.let {
            ParseUtil.addRelationship(type, it as Relationship)
        }
        visitSpecializationPart(ctx.specializationPart(), type)
        visitConjugationPart(ctx.conjugationPart(), type)
        ctx.typeRelationshipPart()?.forEach { typeRelationshipPartContext ->
            visitTypeRelationshipPart(typeRelationshipPartContext, type)
        }
    }

    private fun visitSpecializationPart(ctx: SpecializationPartContext?, type: Type) {
        if (ctx == null) return

        ctx.ownedSpecialization()?.forEach { ownedSpecializationContext ->
            visitOwnedSpecialization(ownedSpecializationContext)?.let {
                ParseUtil.addRelationship(type, it as Relationship)
            }
        }
    }

    private fun visitConjugationPart(ctx: ConjugationPartContext?, type: Type) {
        if (ctx == null) return

        visitOwnedConjugation(ctx.ownedConjugation)?.let {
            ParseUtil.addRelationship(type, it as Relationship)
        }
    }

    private fun visitTypeRelationshipPart(ctx: TypeRelationshipPartContext?, type: Type) {
        if (ctx == null) return

        when {
            ctx.disjoiningPart() != null -> visitDisjoiningPart(ctx.disjoiningPart(), type)
            ctx.unioningPart() != null -> visitUnioningPart(ctx.unioningPart(), type)
            ctx.intersectingPart() != null -> visitIntersectingPart(ctx.intersectingPart(), type)
            ctx.differencingPart() != null -> visitDifferencingPart(ctx.differencingPart(), type)
        }
    }

    private fun visitDisjoiningPart(ctx: DisjoiningPartContext?, type: Type) {
        if (ctx == null) return

        ctx.ownedDisjoining()?.forEach { ownedDisjoiningContext ->
            visitOwnedDisjoining(ownedDisjoiningContext)?.let {
                ParseUtil.addRelationship(type, it as Relationship)
            }
        }
    }

    private fun visitUnioningPart(ctx: UnioningPartContext?, type: Type) {
        if (ctx == null) return

        ctx.unioning()?.forEach { unioningContext ->
            visitUnioning(unioningContext)?.let {
                ParseUtil.addRelationship(type, it as Relationship)
            }
        }
    }

    private fun visitIntersectingPart(ctx: IntersectingPartContext?, type: Type) {
        if (ctx == null) return

        ctx.intersecting()?.forEach { intersectingContext ->
            visitIntersecting(intersectingContext)?.let {
                ParseUtil.addRelationship(type, it as Relationship)
            }
        }
    }

    private fun visitDifferencingPart(ctx: DifferencingPartContext?, type: Type) {
        if (ctx == null) return

        ctx.differencing()?.forEach { differencingContext ->
            visitDifferencing(differencingContext)?.let {
                ParseUtil.addRelationship(type, it as Relationship)
            }
        }
    }

    private fun visitTypeBody(ctx: TypeBodyContext?, type: Type) {
        if (ctx == null) return

        if (ctx.SEMI() != null) return
        else {
            registry.enterNamespace(type)
            ctx.nonFeatureMember()?.forEach { nonFeatureMemberContext ->
                visitNonFeatureMember(nonFeatureMemberContext).let {
                    ParseUtil.addRelationship(type, it as Relationship)
                }
            }
            ctx.featureMember()?.forEach { featureMemberContext ->
                visitFeatureMember(featureMemberContext).let {
                    ParseUtil.addRelationship(type, it as Relationship)
                }
            }
            ctx.aliasMember()?.forEach { aliasMemberContext ->
                visitAliasMember(aliasMemberContext).let {
                    ParseUtil.addRelationship(type, it as Relationship)
                }
            }
            ctx.importRule()?.forEach { importRuleContext ->
                visitImportRule(importRuleContext).let {
                    ParseUtil.addRelationship(type, it as Relationship)
                }
            }
            registry.exitNamespace(ctx)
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
        visitFeatureElement(ctx.featureElement)?.let { ParseUtil.addRelatedElement(typeFeatureMember, it) }
        return typeFeatureMember
    }

    private fun visitOwnedFeatureMember(ctx: OwnedFeatureMemberContext?): Element {
        val ownedFeatureMember = registry.registerFeatureMembership(ctx!!)
        visitMemberPrefix(ctx.memberPrefix(), ownedFeatureMember)
        visitFeatureElement(ctx.featureElement())?.let { ParseUtil.addRelatedElement(ownedFeatureMember, it) }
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
            visitOwnedFeatureChain(chidren[specIndex - 1] as OwnedFeatureChainContext)?.let {
                ParseUtil.addRelatedElement(
                    specialization,
                    it
                )
            }
        } else {
            registry.addReferenceAssignment(
                ReferenceAssignment(
                    registry.getDecl(specialization)!!,
                    "specific",
                    chidren[specIndex - 1].text,
                    Type::class
                ), ctx
            )
        }
        if (chidren[specIndex + 1] is OwnedFeatureChainContext) {
            visitOwnedFeatureChain(chidren[specIndex + 1] as OwnedFeatureChainContext)?.let {
                ParseUtil.addRelatedElement(
                    specialization,
                    it
                )
            }
        } else {
            registry.addReferenceAssignment(
                ReferenceAssignment(
                    registry.getDecl(specialization)!!,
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
            visitOwnedFeatureChain(ctx.ownedFeatureChain)?.let { ParseUtil.addRelatedElement(ownedSpecialization, it) }
        } else {
            registry.addReferenceAssignment(
                ReferenceAssignment(
                    registry.getDecl(ownedSpecialization)!!,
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
            visitOwnedFeatureChain(chidren[specIndex - 1] as OwnedFeatureChainContext)?.let {
                ParseUtil.addRelatedElement(
                    conjugation,
                    it
                )
            }
        } else {
            registry.addReferenceAssignment(
                ReferenceAssignment(
                    registry.getDecl(conjugation)!!,
                    "conjugatedType",
                    chidren[specIndex - 1].text,
                    Type::class
                ), ctx
            )
        }
        if (chidren[specIndex + 1] is OwnedFeatureChainContext) {
            visitOwnedFeatureChain(chidren[specIndex + 1] as OwnedFeatureChainContext)?.let {
                ParseUtil.addRelatedElement(
                    conjugation,
                    it
                )
            }
        } else {
            registry.addReferenceAssignment(
                ReferenceAssignment(
                    registry.getDecl(conjugation)!!,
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
            visitOwnedFeatureChain(ctx.ownedFeatureChain)?.let { ParseUtil.addRelatedElement(ownedConjugation, it) }
        } else {
            registry.addReferenceAssignment(
                ReferenceAssignment(
                    registry.getDecl(ownedConjugation)!!,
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
            visitOwnedFeatureChain(chidren[specIndex - 1] as OwnedFeatureChainContext)?.let {
                ParseUtil.addRelatedElement(
                    disjoining,
                    it
                )
            }
        } else {
            registry.addReferenceAssignment(
                ReferenceAssignment(
                    registry.getDecl(disjoining)!!,
                    "typeDisjoined",
                    chidren[specIndex - 1].text,
                    Type::class
                ), ctx
            )
        }
        if (chidren[specIndex + 1] is OwnedFeatureChainContext) {
            visitOwnedFeatureChain(chidren[specIndex + 1] as OwnedFeatureChainContext)?.let {
                ParseUtil.addRelatedElement(
                    disjoining,
                    it
                )
            }
        } else {
            registry.addReferenceAssignment(
                ReferenceAssignment(
                    registry.getDecl(disjoining)!!,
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
            visitOwnedFeatureChain(ctx.ownedFeatureChain)?.let { ParseUtil.addRelatedElement(ownedDisjoining, it) }
        } else {
            registry.addReferenceAssignment(
                ReferenceAssignment(
                    registry.getDecl(ownedDisjoining)!!,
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
            visitOwnedFeatureChain(ctx.ownedFeatureChain)?.let { ParseUtil.addRelatedElement(unioning, it) }
        } else {
            registry.addReferenceAssignment(
                ReferenceAssignment(
                    registry.getDecl(unioning)!!,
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
            visitOwnedFeatureChain(ctx.ownedFeatureChain)?.let { ParseUtil.addRelatedElement(intersecting, it) }
        } else {
            registry.addReferenceAssignment(
                ReferenceAssignment(
                    registry.getDecl(intersecting)!!,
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
            visitOwnedFeatureChain(ctx.ownedFeatureChain)?.let { ParseUtil.addRelatedElement(differencing, it) }
        } else {
            registry.addReferenceAssignment(
                ReferenceAssignment(
                    registry.getDecl(differencing)!!,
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
            SubclassificationAssignment(
                registry.getDecl(subclassification)!!,
                subclassifierName = ctx.qualifiedName()[0].text,
                superclassifierName = ctx.qualifiedName()[1].text
            ), ctx
        )
        visitRelationshipBody(ctx.relationshipBody(), subclassification)
        return subclassification
    }

    private fun visitOwnedsubclassification(ctx: OwnedsubclassificationContext?): Element {
        val ownedSubclassification = registry.registerSubclassification(ctx!!)
        registry.addReferenceAssignment(
            SubclassificationAssignment(
                registry.getDecl(ownedSubclassification)!!,
                superclassifierName = ctx.qualifiedName().text
            ), ctx
        )
        return ownedSubclassification
    }

    private fun visitClassifierConjugation(ctx: ClassifierConjugationContext?): Element {
        val classifierConjugation = registry.registerConjugation(ctx!!)
        registry.addReferenceAssignment(
            ReferenceAssignment(
                registry.getDecl(classifierConjugation)!!,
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
                throw ParsingException("featureDirection", ctx, registry.file.name)
            }
        }
    }

    private fun visitBasicFeaturePrefix(ctx: BasicFeaturePrefixContext?, feature: Feature) {
        ctx!!.featureDirection()?.let { feature.direction = visitFeatureDirection(it) }
        feature.isAbstract = ctx.ABSTRACT() != null
        feature.isComposite = ctx.COMPOSITE() != null
        feature.isPortion = ctx.PORTION() != null
        feature.isReadOnly = ctx.READONLY() != null
        feature.isDerived = ctx.DERIVED() != null
    }

    private fun visitFeaturePrefix(ctx: FeaturePrefixContext?, feature: Feature) {
        if (ctx == null) return

        feature.isEnd = ctx.END() != null
        visitOwnedCrossingFeatureMember(ctx.ownedCrossingFeatureMember)?.let {
            ParseUtil.addRelationship(feature, it as Relationship)
        }
        ctx.basicFeaturePrefix()?.let { visitBasicFeaturePrefix(ctx.basicFeaturePrefix(), feature) }
        ctx.prefixMetadataMember()
            .forEach { ParseUtil.addRelationship(feature, visitPrefixMetadataMember(it) as Relationship) }
    }

    private fun visitOwnedCrossingFeatureMember(ctx: OwnedCrossingFeatureMemberContext?): Element? {
        if (ctx == null) return null

        val owningMembership = registry.registerOwningMembership(ctx)
        visitOwnedCrossingFeature(ctx.ownedCrossingFeature)?.let {
            ParseUtil.addRelatedElement(owningMembership, it)
        }

        return owningMembership
    }

    private fun visitOwnedCrossingFeature(ctx: OwnedCrossingFeatureContext?): Element? {
        if (ctx == null) return null

        val feature = registry.registerFeature(ctx)
        visitBasicFeaturePrefix(ctx.basicFeaturePrefix(), feature)
        visitFeatureDeclaration(ctx.featureDeclaration(), feature)

        return feature
    }

    private fun visitFeature(ctx: FeatureContext?): Element {
        val feature = registry.registerFeature(ctx!!)

        ctx.featurePrefix()?.let { visitFeaturePrefix(it, feature) }
        ctx.prefixMetadataMember()?.let {
            ParseUtil.addRelationship(feature, visitPrefixMetadataMember(it) as Relationship)
        }
        ctx.featureDeclaration()?.let { visitFeatureDeclaration(it, feature) }
        feature.isEnd = ctx.END() != null
        ctx.basicFeaturePrefix()?.let { visitBasicFeaturePrefix(it, feature) }
        ctx.valuePart()?.let { visitValuePart(it, feature) }
        visitTypeBody(ctx.typeBody(), feature)

        return feature
    }

    private fun visitFeatureDeclaration(ctx: FeatureDeclarationContext?, feature: Feature) {
        feature.isSufficient = ctx!!.ALL() != null
        ctx.identification()?.let { visitIdentification(it, feature) }
        ctx.featureSpecializationPart()?.let { visitFeatureSpecializationPart(it, feature) }
        ctx.featureConjugationPart()?.let { visitFeatureConjugationPart(it, feature) }
        ctx.featureRelationshipPart()?.forEach { visitFeatureRelationshipPart(it, feature) }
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
        ctx!!.featureSpecialization()?.forEach { visitFeatureSpecialization(it, feature) }
        ctx.multiplicityPart()?.let { visitMultiplicityPart(it, feature) }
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
        ctx.crossings()?.let { visitCrossings(it, feature) }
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

    private fun visitCrossings(ctx: CrossingsContext?, feature: Feature) {
        ParseUtil.addRelationship(feature, visitOwnedCrossSubsetting(ctx!!.ownedCrossSubsetting()) as Relationship)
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
            visitOwnedFeatureChain(chidren[specIndex - 1] as OwnedFeatureChainContext)?.let {
                ParseUtil.addRelatedElement(
                    featureInverting,
                    it
                )
            }
        } else {
            registry.addReferenceAssignment(
                ReferenceAssignment(
                    registry.getDecl(featureInverting)!!,
                    "featureInverted",
                    chidren[specIndex - 1].text,
                    Feature::class
                ), ctx
            )
        }
        if (chidren[specIndex + 1] is OwnedFeatureChainContext) {
            visitOwnedFeatureChain(chidren[specIndex + 1] as OwnedFeatureChainContext)?.let {
                ParseUtil.addRelatedElement(
                    featureInverting,
                    it
                )
            }
        } else {
            registry.addReferenceAssignment(
                ReferenceAssignment(
                    registry.getDecl(featureInverting)!!,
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
            visitOwnedFeatureChain(ctx.ownedFeatureChain)?.let {
                ParseUtil.addRelatedElement(
                    ownedFeatureInverting,
                    it
                )
            }
        } else {
            registry.addReferenceAssignment(
                ReferenceAssignment(
                    registry.getDecl(ownedFeatureInverting)!!,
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
                registry.getDecl(typeFeaturing)!!,
                "featureOfType",
                ctx.qualifiedName()[0].text,
                Feature::class
            ), ctx
        )
        registry.addReferenceAssignment(
            ReferenceAssignment(
                registry.getDecl(typeFeaturing)!!,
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
                registry.getDecl(ownedTypeFeaturing)!!,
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
            FeatureTypingAssignment(
                registry.getDecl(featureTyping)!!,
                typedFeatureName = ctx.qualifiedName().text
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
            ParseUtil.addRelatedElement(featureTyping, visitOwnedFeatureChain(ctx.ownedFeatureChain()) as Element)
        } else {
            registry.addReferenceAssignment(
                FeatureTypingAssignment(
                    registry.getDecl(featureTyping)!!,
                    typeName = ctx.qualifiedName().text
                ), ctx
            )
        }
    }

    private fun visitSubsetting(ctx: SubsettingContext?): Element {
        val subsetting = registry.registerSubsetting(ctx!!)
        ctx.identification()?.let { visitIdentification(it, subsetting) }

        registry.addReferenceAssignment(
            SubsettingAssignment(
                registry.getDecl(subsetting)!!,
                subsettedFeatureName = ctx.subsettedFeature?.text,
                subsettingFeatureName = ctx.subsettingFeature?.text
            ), ctx
        )
        ctx.ownedRelatedElement.forEach { ownedFeatureChainCtx ->
            visitOwnedFeatureChain(ownedFeatureChainCtx, needReference = false)?.let { ParseUtil.addRelatedElement(subsetting, it) }
        }

        visitRelationshipBody(ctx.relationshipBody(), subsetting)
        return subsetting
    }

    private fun visitOwnedSubsetting(ctx: OwnedSubsettingContext?): Element {
        val ownedSubsetting = registry.registerSubsetting(ctx!!)

        registry.addReferenceAssignment(
            SubsettingAssignment(
                registry.getDecl(ownedSubsetting)!!,
                subsettedFeatureName = ctx.qualifiedName()?.text
            ), ctx
        )
        if (ctx.ownedFeatureChain() != null) {
            visitOwnedFeatureChain(ctx.ownedFeatureChain(), needReference = false)?.let {
                ParseUtil.addRelatedElement(
                    ownedSubsetting,
                    it
                )
            }
        }

        return ownedSubsetting
    }

    private fun visitOwnedReferenceSubsetting(ctx: OwnedReferenceSubsettingContext?): Element {
        val ownedReferenceSubsetting = registry.registerReferenceSubsetting(ctx!!)

        registry.addReferenceAssignment(
            ReferenceSubsettingAssignment(
                registry.getDecl(ownedReferenceSubsetting)!!,
                referencedFeatureName = ctx.qualifiedName()?.text
            ), ctx
        )

        if (ctx.ownedFeatureChain() != null) {
            visitOwnedFeatureChain(ctx.ownedFeatureChain(), needReference = false)?.let {
                ParseUtil.addRelatedElement(
                    ownedReferenceSubsetting,
                    it
                )
            }
        }
        return ownedReferenceSubsetting
    }

    private fun visitOwnedCrossSubsetting(ctx: OwnedCrossSubsettingContext?): Element? {
        if (ctx == null) return null

        val crossSubsetting = registry.registerCrossSubsetting(ctx)
        registry.addReferenceAssignment(
            CrossSubsettingAssignment(
                registry.getDecl(crossSubsetting)!!,
                crossedFeatureName = ctx.qualifiedName()?.text
            ), ctx
        )
        if (ctx.ownedFeatureChain() != null) {
            visitOwnedFeatureChain(ctx.ownedFeatureChain(), needReference = false)?.let {
                ParseUtil.addRelatedElement(
                    crossSubsetting,
                    it
                )
            }
        }

        return crossSubsetting
    }

    private fun visitRedefinition(ctx: RedefinitionContext?): Element {
        val redefinition = registry.registerRedefinition(ctx!!)
        ctx.identification()?.let { visitIdentification(it, redefinition) }

        registry.addReferenceAssignment(
            RedefineAssignment(
                registry.getDecl(redefinition)!!,
                redefinedFeatureName = ctx.redefinedFeature?.text,
                redefiningFeatureName = ctx.redefiningFeature?.text
            ), ctx
        )
        ctx.ownedRelatedElement.forEach { ownedFeatureChainCtx ->
            visitOwnedFeatureChain(ownedFeatureChainCtx, needReference = false)?.let {
                ParseUtil.addRelatedElement(
                    redefinition,
                    it
                )
            }
        }

        visitRelationshipBody(ctx.relationshipBody(), redefinition)
        return redefinition
    }

    private fun visitOwnedRedefinition(ctx: OwnedRedefinitionContext?): Element {
        val ownedRedefinition = registry.registerRedefinition(ctx!!)

        registry.addReferenceAssignment(
            RedefineAssignment(
                registry.getDecl(ownedRedefinition)!!,
                redefinedFeatureName = ctx.qualifiedName()?.text
            ), ctx
        )
        if (ctx.ownedFeatureChain() != null) {
            visitOwnedFeatureChain(ctx.ownedFeatureChain(), needReference = false)?.let {
                ParseUtil.addRelatedElement(
                    ownedRedefinition,
                    it
                )
            }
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
                registry.getDecl(featureConjugation)!!,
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
        visitOwnedExpression(ctx.ownedExpression())?.let { ParseUtil.addRelatedElement(featureValue, it) }
        return featureValue
    }

    private fun visitMultiplicity(ctx: MultiplicityContext?): Element {
        return when{
            ctx!!.multiplicitySubset()!=null ->visitMultiplicitySubset(ctx.multiplicitySubset())
            ctx.multiplicityRange()!=null->visitMultiplicityRange(ctx.multiplicityRange())
            else -> {
                throw ParsingException("Multiplicity",ctx,registry.file.name)
            }
        }
    }

    private fun visitMultiplicitySubset(ctx: MultiplicitySubsetContext?):Element {
        val multiplicity = registry.registerMultiplicity(ctx!!)
        ctx.identification()?.let { visitIdentification(it, multiplicity) }
        visitSubsets(ctx.subsets(), multiplicity)
        visitTypeBody(ctx.typeBody(), multiplicity)
        return multiplicity
    }

    private fun visitMultiplicityRange(ctx: MultiplicityRangeContext?) :Element {
        val multiplicityRange = registry.registerMultiplicityRange(ctx!!)
        ctx.identification()?.let { visitIdentification(it, multiplicityRange) }
        visitMultiplicityBounds(ctx.multiplicityBounds(), multiplicityRange)
        visitTypeBody(ctx.typeBody(), multiplicityRange)
        return multiplicityRange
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
        visitMultiplicityBounds(ctx.multiplicityBounds(), multiplicityRange)
        return multiplicityRange
    }

    private fun visitMultiplicityBounds(ctx: MultiplicityBoundsContext?, multiplicityRange: MultiplicityRange) {
        // TODO: Allow general expressions for bounds. (Causes LL parsing issues.)
        ctx?.multiplicityExpressionMember()?.forEach { multiplicityExpressionMemberContext ->
            ParseUtil.addRelationship(
                multiplicityRange,
                visitMultiplicityExpressionMember(multiplicityExpressionMemberContext) as Relationship
            )
        }
    }

    private fun visitMultiplicityExpressionMember(ctx: MultiplicityExpressionMemberContext?): Element {
        val owningMembership = registry.registerOwningMembership(ctx!!)
        if (ctx.literalExpression() != null) visitLiteralExpression(ctx.literalExpression())?.let {
            ParseUtil.addRelatedElement(
                owningMembership,
                it
            )
        }
        if (ctx.featureReferenceExpression() != null) visitFeatureReferenceExpression(ctx.featureReferenceExpression())?.let {
            ParseUtil.addRelatedElement(
                owningMembership,
                it
            )
        }
        return owningMembership
    }

    private fun visitDataType(ctx: DataTypeContext?): Element {
        val dataType = registry.registerDataType(ctx!!)
        visitTypePrefix(ctx.typePrefix(), dataType)
        visitClassifierDeclaration(ctx.classifierDeclaration(), dataType)
        visitTypeBody(ctx.typeBody(), dataType)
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
        visitFeaturePrefix(ctx.featurePrefix(), connector)
        if (ctx.connectorDeclaration() != null) {
            visitConnectorDeclaration(ctx.connectorDeclaration(), connector)
        } else {
            ctx.featureDeclaration()?.let { visitFeatureDeclaration(it, connector) }
            ctx.valuePart()?.let { visitValuePart(it, connector) }
        }
        return connector
    }

    private fun visitConnectorDeclaration(ctx: ConnectorDeclarationContext?, connector: Connector) {
        ctx?.binaryConnectorDeclaration()?.let { visitBinaryConnectorDeclaration(it, connector) }
        ctx?.naryConnectorDeclaration()?.let { visitNaryConnectorDeclaration(it, connector) }
    }

    private fun visitBinaryConnectorDeclaration(ctx: BinaryConnectorDeclarationContext?, connector: Connector) {
        if (ctx?.featureDeclaration() != null) visitFeatureDeclaration(ctx.featureDeclaration(), connector)
        if (ctx?.isSufficient != null) connector.isSufficient = true
        ctx?.connectorEndMember()?.forEach { connectorEndMemberContext ->
            ParseUtil.addRelationship(connector, visitConnectorEndMember(connectorEndMemberContext) as Relationship)
        }
    }

    private fun visitNaryConnectorDeclaration(ctx: NaryConnectorDeclarationContext?, connector: Connector) {
        ctx!!.featureDeclaration()?.let { visitFeatureDeclaration(it, connector) }
        ctx.connectorEndMember().forEach {
            ParseUtil.addRelationship(connector, visitConnectorEndMember(it) as Relationship)
        }
    }

    private fun visitConnectorEndMember(ctx: ConnectorEndMemberContext?): Element {
        val endFeatureMembership = registry.registerEndFeatureMembership(ctx!!)
        ParseUtil.addRelatedElement(endFeatureMembership, visitConnectorEnd(ctx.connectorEnd()))
        return endFeatureMembership
    }

    private fun visitConnectorEnd(ctx: ConnectorEndContext?): Element {
        val feature = registry.registerFeature(ctx!!)
        visitOwnedCrossingMultiplicityMember(ctx.ownedCrossingMultiplicityMember())?.let {
            ParseUtil.addRelationship(feature, it as Relationship)
        }
        ctx.declaredName?.let { feature.declaredName = it.text }
        ParseUtil.addRelationship(
            feature,
            visitOwnedReferenceSubsetting(ctx.ownedReferenceSubsetting()) as Relationship
        )
        return feature
    }

    private fun visitOwnedCrossingMultiplicityMember(ctx: OwnedCrossingMultiplicityMemberContext?): Element? {
        if (ctx == null) return null

        val owningMembership = registry.registerOwningMembership(ctx)

        visitOwnedCrossingMultiplicity(ctx.ownedCrossingMultiplicity)?.let {
            ParseUtil.addRelatedElement(owningMembership, it)
        }

        return owningMembership
    }

    private fun visitOwnedCrossingMultiplicity(ctx: OwnedCrossingMultiplicityContext?): Element? {
        if (ctx == null) return null

        val feature = registry.registerFeature(ctx)

        visitOwnedMultiplicity(ctx.ownedMultiplicity()).let {
            ParseUtil.addRelationship(feature, it as Relationship)
        }

        return feature

    }

    private fun visitBindingConnector(ctx: BindingConnectorContext?): Element? {
        if (ctx == null) return null
        val bindingConnector = registry.registerBindingConnector(ctx)
        visitFeaturePrefix(ctx.featurePrefix(), bindingConnector)
        visitBindingConnectorDeclaration(ctx.bindingConnectorDeclaration(), bindingConnector)
        visitTypeBody(ctx.typeBody(), bindingConnector)
        return bindingConnector
    }

    private fun visitBindingConnectorDeclaration(
        ctx: BindingConnectorDeclarationContext?,
        bindingConnector: BindingConnector
    ) {
        if (ctx == null) return
        ctx.featureDeclaration()?.let { visitFeatureDeclaration(it, bindingConnector) }
        bindingConnector.isSufficient = ctx.isSufficient != null
        ctx.connectorEndMember().forEach {
            ParseUtil.addRelationship(bindingConnector, visitConnectorEndMember(it) as Relationship)
        }
    }

    private fun visitSuccession(ctx: SuccessionContext?): Element {
        val succession = registry.registerSuccession(ctx!!)
        visitFeaturePrefix(ctx.featurePrefix(), succession)
        visitSuccessionDeclaration(ctx.successionDeclaration(), succession)
        visitTypeBody(ctx.typeBody(), succession)
        return succession
    }

    private fun visitSuccessionDeclaration(ctx: SuccessionDeclarationContext?, succession: Succession) {
        if (ctx == null) return
        ctx.featureDeclaration()?.let { visitFeatureDeclaration(it, succession) }
        succession.isSufficient = ctx.isSufficient != null
        ctx.connectorEndMember().forEach {
            ParseUtil.addRelationship(succession, visitConnectorEndMember(it) as Relationship)
        }
    }

    private fun visitBehavior(ctx: BehaviorContext?): Element {
        val behavior = registry.registerBehavior(ctx!!)
        visitTypePrefix(ctx.typePrefix(), behavior)
        visitClassifierDeclaration(ctx.classifierDeclaration(), behavior)
        visitTypeBody(ctx.typeBody(), behavior)
        return behavior
    }

    private fun visitStep(ctx: StepContext?): Element {
        val step = registry.registerStep(ctx!!)
        visitFeaturePrefix(ctx.featurePrefix(), step)
        visitStepDeclaration(ctx.stepDeclaration(), step)
        visitTypeBody(ctx.typeBody(), step)
        return step
    }

    private fun visitStepDeclaration(ctx: StepDeclarationContext?, step: Step) {
        ctx!!.featureDeclaration()?.let { visitFeatureDeclaration(it, step) }
        ctx.valuePart()?.let { visitValuePart(it, step) }
    }

    private fun visitFunction(ctx: FunctionContext?): Element {
        val function = registry.registerFunction(ctx!!)
        visitTypePrefix(ctx.typePrefix(), function)
        visitClassifierDeclaration(ctx.classifierDeclaration(), function)
        visitFunctionBody(ctx.functionBody(), function)
        return function
    }

    private fun visitFunctionBody(ctx: FunctionBodyContext?, type: Type) {
        if (ctx!!.SEMI() != null) return

        registry.enterNamespace(type)
        visitFunctionBodyPart(ctx.functionBodyPart(), type)
        registry.exitNamespace(ctx)
    }

    private fun visitFunctionBodyPart(ctx: FunctionBodyPartContext?, type: Type) {
        if (ctx == null) return

        ctx.nonFeatureMember()?.forEach { nonFeatureMemberContext ->
            visitNonFeatureMember(nonFeatureMemberContext).let {
                ParseUtil.addRelationship(type, it as Relationship)
            }
        }
        ctx.featureMember()?.forEach { featureMemberContext ->
            visitFeatureMember(featureMemberContext).let {
                ParseUtil.addRelationship(type, it as Relationship)
            }
        }
        ctx.aliasMember()?.forEach { aliasMemberContext ->
            visitAliasMember(aliasMemberContext).let {
                ParseUtil.addRelationship(type, it as Relationship)
            }
        }
        ctx.importRule()?.forEach { importRuleContext ->
            visitImportRule(importRuleContext).let {
                ParseUtil.addRelationship(type, it as Relationship)
            }
        }
        ctx.returnFeatureMember()?.forEach { returnFeatureMemberContext ->
            visitReturnFeatureMember(returnFeatureMemberContext).let {
                ParseUtil.addRelationship(type, it as Relationship)
            }
        }
        ctx.resultExpressionMember()
            ?.let { ParseUtil.addRelationship(type, visitResultExpressionMember(it) as Relationship) }
    }

    private fun visitReturnFeatureMember(ctx: ReturnFeatureMemberContext?): Element {
        val returnParameterMembership = registry.registerReturnParameterMembership(ctx!!)
        visitMemberPrefix(ctx.memberPrefix(), returnParameterMembership)
        visitFeatureElement(ctx.featureElement())?.let { ParseUtil.addRelatedElement(returnParameterMembership, it) }
        return returnParameterMembership
    }

    private fun visitResultExpressionMember(ctx: ResultExpressionMemberContext?): Element {
        val resultExpressionMembership = registry.registerResultExpressionMembership(ctx!!)
        visitMemberPrefix(ctx.memberPrefix(), resultExpressionMembership)
        visitOwnedExpression(ctx.ownedExpression())?.let { ParseUtil.addRelatedElement(resultExpressionMembership, it) }
        return resultExpressionMembership
    }


    private fun visitExpression(ctx: ExpressionContext?): Element {
        val expression = registry.registerExpression(ctx!!)
        visitFeaturePrefix(ctx.featurePrefix(), expression)
        visitExpressionDeclaration(ctx.expressionDeclaration(), expression)
        visitFunctionBody(ctx.functionBody(), expression)
        return expression
    }

    private fun visitExpressionDeclaration(ctx: ExpressionDeclarationContext?, expression: Expression) {
        ctx!!.featureDeclaration()?.let { visitFeatureDeclaration(it, expression) }
        ctx.valuePart()?.let { visitValuePart(it, expression) }
    }

    private fun visitPredicate(ctx: PredicateContext?): Element {
        val predicate = registry.registerPredicate(ctx!!)
        visitTypePrefix(ctx.typePrefix(), predicate)
        visitClassifierDeclaration(ctx.classifierDeclaration(), predicate)
        visitFunctionBody(ctx.functionBody(), predicate)
        return predicate
    }

    private fun visitBooleanExpression(ctx: BooleanExpressionContext?): Element {
        val booleanExpression = registry.registerBooleanExpression(ctx!!)
        visitFeaturePrefix(ctx.featurePrefix(), booleanExpression)
        visitExpressionDeclaration(ctx.expressionDeclaration(), booleanExpression)
        visitFunctionBody(ctx.functionBody(), booleanExpression)
        return booleanExpression
    }

    private fun visitInvariant(ctx: InvariantContext?): Element {
        val invariant = registry.registerInvariant(ctx!!)
        visitFeaturePrefix(ctx.featurePrefix(), invariant)
        invariant.isNegated = ctx.isNagated != null
        visitExpressionDeclaration(ctx.expressionDeclaration(), invariant)
        visitFunctionBody(ctx.functionBody(), invariant)
        return invariant
    }

    private fun visitInteraction(ctx: InteractionContext?): Element {
        val interaction = registry.registerInteraction(ctx!!)
        visitTypePrefix(ctx.typePrefix(), interaction)
        visitClassifierDeclaration(ctx.classifierDeclaration(), interaction)
        visitTypeBody(ctx.typeBody(), interaction)
        return interaction
    }

    private fun visitItemFlow(ctx: ItemFlowContext?): Element {
        val itemFlow = registry.registerItemFlow(ctx!!)
        visitFeaturePrefix(ctx.featurePrefix(), itemFlow)
        visitItemFlowDeclaration(ctx.itemFlowDeclaration(), itemFlow)
        visitTypeBody(ctx.typeBody(), itemFlow)
        return itemFlow
    }

    private fun visitSuccessionItemFlow(ctx: SuccessionItemFlowContext?): Element {
        val successionItemFlow = registry.registerSuccessionItemFlow(ctx!!)
        visitFeaturePrefix(ctx.featurePrefix(), successionItemFlow)
        visitItemFlowDeclaration(ctx.itemFlowDeclaration(), successionItemFlow)
        visitTypeBody(ctx.typeBody(), successionItemFlow)
        return successionItemFlow
    }

    private fun visitItemFlowDeclaration(ctx: ItemFlowDeclarationContext?, itemFlow: ItemFlow) {
        ctx!!.featureDeclaration()?.let { visitFeatureDeclaration(ctx.featureDeclaration(), itemFlow) }
        ctx.valuePart()?.let { visitValuePart(ctx.valuePart(), itemFlow) }
        if (ctx.ALL() != null) {
            ParseUtil.addRelationship(itemFlow, visitItemFlowEndMember(ctx.itemFlowEndMember(0)) as Relationship)
            ParseUtil.addRelationship(itemFlow, visitItemFlowEndMember(ctx.itemFlowEndMember(1)) as Relationship)
        } else {
            ctx.itemFeatureMember()?.let { ParseUtil.addRelationship(itemFlow,visitItemFeatureMember(it) as Relationship) }
            ctx.itemFlowEndMember(0)?.let { ParseUtil.addRelationship(itemFlow,visitItemFlowEndMember(it) as Relationship) }
            ctx.itemFlowEndMember(1)?.let { ParseUtil.addRelationship(itemFlow,visitItemFlowEndMember(it) as Relationship) }
        }
    }

    private fun visitItemFeatureMember(ctx: ItemFeatureMemberContext?): Element {
        val featureMembership = registry.registerFeatureMembership(ctx!!)
        ParseUtil.addRelatedElement(featureMembership,visitItemFeature(ctx.itemFeature()))
        return featureMembership
    }

    private fun visitItemFeature(ctx: ItemFeatureContext?): Element {
        val itemFeature = registry.registerItemFeature(ctx!!)
        ctx.identification()?.let { visitIdentification(it,itemFeature) }
        ctx.itemFeatureSpecializationPart()?.let { visitItemFeatureSpecializationPart(it,itemFeature) }
        ctx.valuePart()?.let { visitValuePart(it,itemFeature) }
        ctx.ownedFeatureTyping()?.let { ParseUtil.addRelationship(itemFeature,visitOwnedFeatureTyping(it) as Relationship) }
        ctx.ownedMultiplicity()?.let { ParseUtil.addRelationship(itemFeature,visitOwnedMultiplicity(it) as Relationship) }
        return itemFeature
    }

    private fun visitItemFeatureSpecializationPart(ctx: ItemFeatureSpecializationPartContext?,feature: Feature) {
        ctx!!.featureSpecialization().forEach {
            visitFeatureSpecialization(it,feature)
        }
        ctx.multiplicityPart()?.let { visitMultiplicityPart(it,feature) }
        ctx.featureSpecialization().forEach {
            visitFeatureSpecialization(it,feature)
        }
    }

    private fun visitItemFlowEndMember(ctx: ItemFlowEndMemberContext?): Element {
        val endFeatureMembership = registry.registerEndFeatureMembership(ctx!!)
        ParseUtil.addRelatedElement(endFeatureMembership,visitItemFlowEnd(ctx.itemFlowEnd()))
        return endFeatureMembership
    }

    private fun visitItemFlowEnd(ctx: ItemFlowEndContext?): Element {
        val itemFlowEnd = registry.registerItemFlow(ctx!!)
        ParseUtil.addRelationship(itemFlowEnd,visitItemFlowEndSubsetting(ctx.itemFlowEndSubsetting()) as Relationship)
        ParseUtil.addRelationship(itemFlowEnd,visitItemFlowFeatureMember(ctx.itemFlowFeatureMember()) as Relationship)
        return itemFlowEnd
    }

    private fun visitItemFlowEndSubsetting(ctx: ItemFlowEndSubsettingContext?): Element {
        val referenceSubsetting = registry.registerReferenceSubsetting(ctx!!)
        if (ctx.featureChainPrefix() != null) {
            ParseUtil.addRelatedElement(referenceSubsetting, visitFeatureChainPrefix(ctx.featureChainPrefix()))
        } else {
            registry.addReferenceAssignment(
                ReferenceSubsettingAssignment(
                    registry.getDecl(referenceSubsetting)!!,
                    referencedFeatureName = ctx.qualifiedName().text
                ), ctx
            )
        }
        return referenceSubsetting
    }

    private fun visitFeatureChainPrefix(ctx: FeatureChainPrefixContext?): Element {
        val feature = registry.registerFeature(ctx!!)
        ctx.ownedFeatureChaining().forEach {
            ParseUtil.addRelationship(feature,visitOwnedFeatureChaining(it) as Relationship)
        }
        return feature
    }

    private fun visitItemFlowFeatureMember(ctx: ItemFlowFeatureMemberContext?): Element {
        val featureMembership = registry.registerFeatureMembership(ctx!!)
        ParseUtil.addRelatedElement(featureMembership,visitItemFlowFeature(ctx.itemFlowFeature()) as Relationship)
        return featureMembership
    }

    private fun visitItemFlowFeature(ctx: ItemFlowFeatureContext?): Element {
        val feature =registry.registerFeature(ctx!!)
        ParseUtil.addRelationship(feature,visitItemFlowRedefinition(ctx.itemFlowRedefinition()) as Relationship)
        return feature
    }

    private fun visitItemFlowRedefinition(ctx: ItemFlowRedefinitionContext?): Element {
        val redefinition = registry.registerRedefinition(ctx!!)
        registry.addReferenceAssignment(
            RedefineAssignment(
                registry.getDecl(redefinition)!!,
                redefinedFeatureName = ctx.qualifiedName().text
            ),ctx
        )
        return  redefinition
    }

    private fun visitMetaclass(ctx: MetaclassContext?): Element {
        val metaclass = registry.registerMetaclass(ctx!!)
        visitTypePrefix(ctx.typePrefix(), metaclass)
        visitClassifierDeclaration(ctx.classifierDeclaration(), metaclass)
        visitTypeBody(ctx.typeBody(), metaclass)
        return metaclass
    }

    private fun visitPrefixMetadataAnnotation(ctx: PrefixMetadataAnnotationContext?): Element {
        val annotation = registry.registerAnnotation(ctx!!)
        ParseUtil.addRelatedElement(annotation, visitPrefixMetadataFeature(ctx.prefixMetadataFeature()))
        return annotation
    }

    private fun visitPrefixMetadataMember(ctx: PrefixMetadataMemberContext?): Element {
        val owningMembership = registry.registerOwningMembership(ctx!!)
        ParseUtil.addRelatedElement(owningMembership, visitPrefixMetadataFeature(ctx.prefixMetadataFeature()))
        return owningMembership
    }

    private fun visitPrefixMetadataFeature(ctx: PrefixMetadataFeatureContext?): Element {
        val metadataFeature = registry.registerMetadataFeature(ctx!!)
        ParseUtil.addRelationship(metadataFeature, visitMetadataTyping(ctx.metadataTyping()) as Relationship)
        return metadataFeature
    }

    private fun visitMetadataFeature(ctx: MetadataFeatureContext?): Element {
        val metadataFeature = registry.registerMetadataFeature(ctx!!)
        ctx.prefixMetadataMember().forEach {
            ParseUtil.addRelationship(metadataFeature, visitPrefixMetadataMember(it) as Relationship)
        }
        visitMetadataFeatureDeclaration(ctx.metadataFeatureDeclaration(), metadataFeature)
        ctx.annotation().forEach {
            ParseUtil.addRelationship(metadataFeature, visitAnnotation(it) as Relationship)
        }
        visitMetadataBody(ctx.metadataBody(), metadataFeature)
        return metadataFeature
    }

    private fun visitMetadataFeatureDeclaration(
        ctx: MetadataFeatureDeclarationContext?,
        metadataFeature: MetadataFeature
    ) {
        ctx!!.identification()?.let { visitIdentification(it, metadataFeature) }
        ParseUtil.addRelationship(metadataFeature, visitMetadataTyping(ctx.metadataTyping()) as Relationship)
    }

    private fun visitMetadataTyping(ctx: MetadataTypingContext?): Element {
        val featureTyping = registry.registerFeatureTyping(ctx!!)
        registry.addReferenceAssignment(
            FeatureTypingAssignment(
                registry.getDecl(featureTyping)!!,
                typeName = ctx.qualifiedName().text
            ), ctx
        )
        return featureTyping
    }

    private fun visitMetadataBody(ctx: MetadataBodyContext?, feature: Feature) {
        if (ctx == null) return

        registry.enterNamespace(feature)

        ctx.nonFeatureMember()?.forEach { nonFeatureMemberContext ->
            visitNonFeatureMember(nonFeatureMemberContext).let {
                ParseUtil.addRelationship(feature, it as Relationship)
            }
        }
        ctx.metadataBodyFeatureMember()?.forEach { metadataBodyFeatureMemberContext ->
            visitMetadataBodyFeatureMember(metadataBodyFeatureMemberContext).let {
                ParseUtil.addRelationship(feature, it as Relationship)
            }
        }
        ctx.aliasMember()?.forEach { aliasMemberContext ->
            visitAliasMember(aliasMemberContext).let {
                ParseUtil.addRelationship(feature, it as Relationship)
            }
        }
        ctx.importRule()?.forEach { importRuleContext ->
            visitImportRule(importRuleContext).let {
                ParseUtil.addRelationship(feature, it as Relationship)
            }
        }

        registry.exitNamespace(ctx)
    }

    private fun visitMetadataBodyFeatureMember(ctx: MetadataBodyFeatureMemberContext?): Element {
        val featureMembership = registry.registerFeatureMembership(ctx!!)
        ParseUtil.addRelatedElement(featureMembership, visitMetadataBodyFeature(ctx.metadataBodyFeature()))
        return featureMembership
    }

    private fun visitMetadataBodyFeature(ctx: MetadataBodyFeatureContext?): Element {
        val feature = registry.registerFeature(ctx!!)
        ParseUtil.addRelationship(feature, visitOwnedRedefinition(ctx.ownedRedefinition()) as Relationship)
        ctx.featureSpecializationPart()?.let { visitFeatureSpecializationPart(it, feature) }
        ctx.valuePart()?.let { visitValuePart(it, feature) }
        visitMetadataBody(ctx.metadataBody(), feature)
        return feature
    }

    private fun visitExpressionBody(ctx: ExpressionBodyContext?): Element? {
        val expression = registry.registerExpression(ctx!!)

        visitFunctionBodyPart(ctx.functionBodyPart(), expression)

        return expression
    }

    // KerML Expressions
    private fun visitOwnedExpressionMember(ctx: OwnedExpressionMemberContext?): Element? {
        if (ctx == null) return null

        val featureMembership = registry.registerFeatureMembership(ctx)
        featureMembership.ownedRelatedElement.add(visitOwnedExpression(ctx.ownedExpression()) as Element)

        return featureMembership
    }

    private fun visitOwnedExpression(ctx: OwnedExpressionContext?): Element? {
        if (ctx == null) return null

        return visitConditionalExpression(ctx.conditionalExpression())
    }

    private fun visitOwnedExpressionReference(ctx: OwnedExpressionReferenceContext?): Element? {
        if (ctx == null) return null

        val featureReferenceExpression = registry.registerFeatureReferenceExpression(ctx)
        featureReferenceExpression.ownedRelationship.add(visitOwnedExpressionMember(ctx.ownedExpressionMember()) as Relationship)

        return featureReferenceExpression
    }

    private fun visitConditionalExpression(ctx: ConditionalExpressionContext?): Element? {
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

    private fun visitConditionalOperator(ctx: ConditionalOperatorContext?): Element? {
        TODO()
    }

    private fun visitNullCoalescingExpression(ctx: NullCoalescingExpressionContext?): Element? {
        if (ctx == null) return null

        var nullCoalescingExpression = visitImpliesExpression(ctx.impliesExpression())
        val operands: MutableList<Expression> = mutableListOf()
        for (reference in ctx.impliesExpressionReference()) {
            operands.add(visitImpliesExpressionReference(reference) as Expression)
        }

        nullCoalescingExpression = addBinaryExpression(ctx, nullCoalescingExpression as Expression, "??", operands)

        return nullCoalescingExpression
    }

    private fun visitNullCoalescingOperator(ctx: NullCoalescingOperatorContext?): Element? {
        TODO()
    }

    private fun visitImpliesExpressionReference(ctx: ImpliesExpressionReferenceContext?): Element? {
        if (ctx == null) return null

        val featureReferenceExpression = registry.registerFeatureReferenceExpression(ctx)
        featureReferenceExpression.ownedRelationship.add(visitImpliesExpressionMember(ctx.impliesExpressionMember()) as Relationship)

        return featureReferenceExpression
    }

    private fun visitImpliesExpressionMember(ctx: ImpliesExpressionMemberContext?): Element? {
        if (ctx == null) return null

        val featureMembership = registry.registerFeatureMembership(ctx)
        featureMembership.ownedRelatedElement.add(visitImpliesExpression(ctx.impliesExpression()) as Element)

        return featureMembership
    }

    private fun visitImpliesExpression(ctx: ImpliesExpressionContext?): Element? {
        if (ctx == null) return null

        var impliesExpression = visitOrExpression(ctx.orExpression())
        val operands: MutableList<Expression> = mutableListOf()
        for (reference in ctx.orExpressionReference()) {
            operands.add(visitOrExpressionReference(reference) as Expression)
        }

        impliesExpression = addBinaryExpression(ctx, impliesExpression as Expression, "implies", operands)

        return impliesExpression
    }

    private fun visitImpliesOperator(ctx: ImpliesOperatorContext?): Element? {
        TODO()
    }

    private fun visitOrExpressionReference(ctx: OrExpressionReferenceContext?): Element? {
        if (ctx == null) return null

        val featureReferenceExpression = registry.registerFeatureReferenceExpression(ctx)
        featureReferenceExpression.ownedRelationship.add(visitOrExpressionMember(ctx.orExpressionMember()) as Relationship)

        return featureReferenceExpression
    }

    private fun visitOrExpressionMember(ctx: OrExpressionMemberContext?): Element? {
        if (ctx == null) return null

        val featureMembership = registry.registerFeatureMembership(ctx)
        featureMembership.ownedRelatedElement.add(visitOrExpression(ctx.orExpression()) as Element)

        return featureMembership
    }

    private fun visitOrExpression(ctx: OrExpressionContext?): Element? {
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

    private fun visitOrOperator(ctx: OrOperatorContext?): Element? {
        TODO()
    }

    private fun visitConditionalOrOperator(ctx: ConditionalOrOperatorContext?): Element? {
        TODO()
    }

    private fun visitXorExpressionReference(ctx: XorExpressionReferenceContext?): Element? {
        if (ctx == null) return null

        val featureReferenceExpression = registry.registerFeatureReferenceExpression(ctx)
        featureReferenceExpression.ownedRelationship.add(visitXorExpressionMember(ctx.xorExpressionMember()) as Relationship)

        return featureReferenceExpression
    }

    private fun visitXorExpressionMember(ctx: XorExpressionMemberContext?): Element? {
        if (ctx == null) return null

        val featureMembership = registry.registerFeatureMembership(ctx)
        featureMembership.ownedRelatedElement.add(visitXorExpression(ctx.xorExpression()) as Element)

        return featureMembership
    }

    private fun visitXorExpression(ctx: XorExpressionContext?): Element? {
        if (ctx == null) return null

        var xorExpression = visitAndExpression(ctx.andExpression()[0])
        val operands: MutableList<Expression> = mutableListOf()
        for (i in 0 until ctx.xorOperator().size) {
            operands.add(visitAndExpression(ctx.andExpression()[i + 1]) as Expression)
        }
        xorExpression = addBinaryExpression(ctx, xorExpression as Expression, "xor", operands)

        return xorExpression
    }

    private fun visitXorOperator(ctx: XorOperatorContext?): Element? {
        TODO()
    }

    private fun visitAndExpression(ctx: AndExpressionContext?): Element? {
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

    private fun visitAndOperator(ctx: AndOperatorContext?): Element? {
        TODO()
    }

    private fun visitConditionalAndOperator(ctx: ConditionalAndOperatorContext?): Element? {
        TODO()
    }

    private fun visitEqualityExpressionReference(ctx: EqualityExpressionReferenceContext?): Element? {
        if (ctx == null) return null

        val featureReferenceExpression = registry.registerFeatureReferenceExpression(ctx)
        ParseUtil.addRelationship(featureReferenceExpression,visitEqualityExpressionMember(ctx.equalityExpressionMember()) as Relationship)

        return featureReferenceExpression
    }

    private fun visitEqualityExpressionMember(ctx: EqualityExpressionMemberContext?): Element? {
        if (ctx == null) return null

        val featureMembership = registry.registerFeatureMembership(ctx)
        ParseUtil.addRelatedElement(featureMembership,visitEqualityExpression(ctx.equalityExpression()) as Element)

        return featureMembership
    }

    private fun visitEqualityExpression(ctx: EqualityExpressionContext?): Element? {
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

    private fun visitEqualityOperator(ctx: EqualityOperatorContext?): Element? {
        TODO()
    }

    private fun visitClassificationExpression(ctx: ClassificationExpressionContext?): Element? {
        if (ctx == null) return null

        ctx.relationalExpression()?.let {
            var classificationExpression = visitRelationalExpression(ctx.relationalExpression())
            ctx.classificationTestOperator()?.let {
                val newExpression = registry.registerOperatorExpression(ctx)
                newExpression.argument.add(classificationExpression as Expression)
                newExpression.operator = ctx.classificationTestOperator().text
                newExpression.ownedRelationship.add(visitTypeReferenceMember(ctx.typeReferenceMember()) as Relationship)
                classificationExpression = newExpression
            }
            ctx.castOperator()?.let {
                val newExpression = registry.registerOperatorExpression(ctx)
                newExpression.argument.add(classificationExpression as Expression)
                newExpression.operator = "as"
                newExpression.ownedRelationship.add(visitTypeResultMember(ctx.typeResultMember()) as Relationship)
                classificationExpression = newExpression
            }
            return classificationExpression
        }

        ctx.classificationTestOperator()?.let {
            val classificationExpression = registry.registerOperatorExpression(ctx)
            classificationExpression.argument.add(visitSelfReferenceExpression(ctx.selfReferenceExpression()) as Expression)
            classificationExpression.operator = ctx.classificationTestOperator().text
            classificationExpression.ownedRelationship.add(visitTypeReferenceMember(ctx.typeReferenceMember()) as Relationship)
            return classificationExpression
        }

        ctx.metaClassificationTestOperator()?.let {
            val classificationExpression = registry.registerOperatorExpression(ctx)
            classificationExpression.argument.add(visitMetadataReference(ctx.metadataReference()) as Expression)
            classificationExpression.operator = "@@"
            classificationExpression.ownedRelationship.add(visitTypeReferenceMember(ctx.typeReferenceMember()) as Relationship)
            return classificationExpression
        }

        ctx.castOperator()?.let {
            val classificationExpression = registry.registerOperatorExpression(ctx)
            classificationExpression.argument.add(visitSelfReferenceExpression(ctx.selfReferenceExpression()) as Expression)
            classificationExpression.operator = "as"
            classificationExpression.ownedRelationship.add(visitTypeResultMember(ctx.typeResultMember()) as Relationship)
            return classificationExpression
        }

        ctx.metaCastOperator()?.let {
            val classificationExpression = registry.registerOperatorExpression(ctx)
            classificationExpression.argument.add(visitMetadataReference(ctx.metadataReference()) as Expression)
            classificationExpression.operator = "meta"
            classificationExpression.ownedRelationship.add(visitTypeResultMember(ctx.typeResultMember()) as Relationship)
            return classificationExpression
        }

        return null
    }

    private fun visitClassificationTestOperator(ctx: ClassificationTestOperatorContext?): Element? {
        TODO()
    }

    private fun visitMetaClassificationTestOperator(ctx: MetaClassificationTestOperatorContext?): Element? {
        TODO()
    }

    private fun visitCastOperator(ctx: CastOperatorContext?): Element? {
        TODO()
    }

    private fun visitMetaCastOperator(ctx: MetaCastOperatorContext?): Element? {
        TODO()
    }

    private fun visitMetadataReference(ctx: MetadataReferenceContext?): Element? {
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

    private fun visitTypeReferenceMember(ctx: TypeReferenceMemberContext?): Element? {
        if (ctx == null) return null

        val featureMembership = registry.registerFeatureMembership(ctx)
        featureMembership.ownedRelatedElement.add(visitTypeReference(ctx.typeReference()) as Element)

        return featureMembership
    }

    private fun visitTypeResultMember(ctx: TypeResultMemberContext?): Element? {
        if (ctx == null) return null

        val returnParameterMemberShip = registry.registerReturnParameterMembership(ctx)
        returnParameterMemberShip.ownedRelatedElement.add(visitTypeReference(ctx.typeReference()) as Element)

        return returnParameterMemberShip
    }

    private fun visitTypeReference(ctx: TypeReferenceContext?): Element? {
        if (ctx == null) return null

        val feature = registry.registerFeature(ctx)
        feature.ownedRelationship.add(visitReferenceTyping(ctx.referenceTyping()) as Relationship)

        return feature
    }

    private fun visitReferenceTyping(ctx: ReferenceTypingContext?): Element? {
        if (ctx == null) return null

        val featureTyping = registry.registerFeatureTyping(ctx)
        registry.addReferenceAssignment(
            FeatureTypingAssignment(
                registry.getDecl(featureTyping)!!,
                typeName = ctx.qualifiedName().text
            ), ctx
        )
        return featureTyping
    }

    private fun visitSelfReferenceExpression(ctx: SelfReferenceExpressionContext?): Element? {
        if (ctx == null) return null

        val featureReferenceExpression = registry.registerFeatureReferenceExpression(ctx)
        featureReferenceExpression.ownedRelationship.add(visitSelfReferenceMember(ctx.selfReferenceMember()) as Relationship)

        return featureReferenceExpression
    }

    private fun visitSelfReferenceMember(ctx: SelfReferenceMemberContext?): Element? {
        if (ctx == null) return null

        val returnParameterMembership = registry.registerReturnParameterMembership(ctx)
        returnParameterMembership.ownedRelatedElement.add(visitEmptyFeature(ctx.emptyFeature()) as Element)

        return returnParameterMembership
    }

    private fun visitEmptyFeature(ctx: EmptyFeatureContext?): Element? {
        if (ctx == null) return null
        return registry.registerFeature(ctx)
    }

    private fun visitRelationalExpression(ctx: RelationalExpressionContext?): Element? {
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

    private fun visitRelationalOperator(ctx: RelationalOperatorContext?): Element? {
        TODO()
    }

    private fun visitRangeExpression(ctx: RangeExpressionContext?): Element? {
        if (ctx == null) return null

        var rangeExpression = visitAdditiveExpression(ctx.additiveExpression()[0])
        val operands: MutableList<Expression> = mutableListOf()
        for (i in 1 until ctx.additiveExpression().size) {
            operands.add(visitAdditiveExpression(ctx.additiveExpression()[i]) as Expression)
        }
        rangeExpression = addBinaryExpression(ctx, rangeExpression as Expression, "..", operands)

        return rangeExpression
    }

    private fun visitAdditiveExpression(ctx: AdditiveExpressionContext?): Element? {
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

    private fun visitAdditiveOperator(ctx: AdditiveOperatorContext?): Element? {
        TODO()
    }

    private fun visitMultiplicativeExpression(ctx: MultiplicativeExpressionContext?): Element? {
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

    private fun visitMultiplicativeOperator(ctx: MultiplicativeOperatorContext?): Element? {
        TODO()
    }

    private fun visitExponentiationExpression(ctx: ExponentiationExpressionContext?): Element? {
        if (ctx == null) return null

        var exponentiationExpression = visitUnaryExpression(ctx.unaryExpression())
        ctx.exponentiationOperator()?.let {
            val newExpression = registry.registerOperatorExpression(ctx)
            newExpression.argument.add(exponentiationExpression as Expression)
            newExpression.operator = ctx.exponentiationOperator().text
            newExpression.argument.add(visitExponentiationExpression(ctx.exponentiationExpression()) as Expression)
            exponentiationExpression = newExpression
        }

        return exponentiationExpression
    }

    private fun visitExponentiationOperator(ctx: ExponentiationOperatorContext?): Element? {
        TODO()
    }

    private fun visitUnaryExpression(ctx: UnaryExpressionContext?): Element? {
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

    private fun visitUnaryOperator(ctx: UnaryOperatorContext?): Element? {
        TODO()
    }

    private fun visitExtentExpression(ctx: ExtentExpressionContext?): Element? {
        if (ctx == null) return null

        ctx.typeResultMember()?.let {
            val extentExpression = registry.registerOperatorExpression(ctx)
            extentExpression.operator = "all"
            extentExpression.ownedRelationship.add(visitTypeResultMember(ctx.typeResultMember()) as Relationship)
            return extentExpression
        }

        return visitPrimaryExpression(ctx.primaryExpression())
    }

    private fun visitPrimaryExpression(ctx: PrimaryExpressionContext?): Element? {
        if (ctx == null) return null

        var primaryExpression = visitBaseExpression(ctx.baseExpression()) as Expression
        var index = 1
        while (index < ctx.children.size) {
            when (ctx.children[index].text) {
                "." -> {
                    when (val tree = ctx.children[index + 1]) {
                        is FeatureChainMemberContext -> {
                            val newExpression = registry.registerFeatureChainExpression(ctx)
                            newExpression.argument.add(primaryExpression)
                            newExpression.ownedRelationship.add(
                                visitFeatureChainMember(
                                    tree,
                                    ctx.baseExpression()
                                ) as Relationship
                            )
                            primaryExpression = newExpression
                            index += 2
                        }

                        is BodyExpressionContext -> {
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
                    newExpression.argument.add(visitSequenceExpression(ctx.children[index + 2] as SequenceExpressionContext) as Expression)
                    primaryExpression = newExpression
                    index += 4
                }

                "[" -> {
                    val newExpression = registry.registerOperatorExpression(ctx)
                    newExpression.argument.add(primaryExpression)
                    newExpression.operator = "["
                    newExpression.argument.add(visitSequenceExpression(ctx.children[index + 2] as SequenceExpressionContext) as Expression)
                    primaryExpression = newExpression
                    index += 4
                }

                "->" -> {
                    val newExpression = registry.registerInvocationExpression(ctx)
                    newExpression.argument.add(primaryExpression)
                    newExpression.ownedRelationship.add(visitReferenceTyping(ctx.children[index + 1] as ReferenceTypingContext) as Relationship)
                    when (val tree = ctx.children[index + 2]) {
                        is BodyExpressionContext -> newExpression.argument.add(visitBodyExpression(tree) as Expression)
                        is FunctionReferenceExpressionContext -> newExpression.argument.add(
                            visitFunctionReferenceExpression(tree) as Expression
                        )

                        is ArgumentListContext -> visitArgumentList(tree, newExpression)
                    }
                    primaryExpression = newExpression
                    index += 3
                }

                ".?" -> {
                    val newExpression = registry.registerSelectExpression(ctx)
                    newExpression.argument.add(primaryExpression)
                    newExpression.argument.add(visitBodyExpression(ctx.children[index + 1] as BodyExpressionContext) as Expression)
                    primaryExpression = newExpression
                    index += 2
                }
            }
        }

        return primaryExpression
    }

    private fun visitFunctionReferenceExpression(ctx: FunctionReferenceExpressionContext?): Element? {
        if (ctx == null) return null

        val featureReferenceExpression = registry.registerFeatureReferenceExpression(ctx)
        featureReferenceExpression.ownedRelationship.add(visitFunctionReferenceMember(ctx.functionReferenceMember()) as Relationship)

        return featureReferenceExpression
    }

    private fun visitFunctionReferenceMember(ctx: FunctionReferenceMemberContext?): Element? {
        if (ctx == null) return null

        val featureMembership = registry.registerFeatureMembership(ctx)
        featureMembership.ownedRelatedElement.add(visitFunctionReference(ctx.functionReference()) as Element)

        return featureMembership
    }

    private fun visitFunctionReference(ctx: FunctionReferenceContext?): Element? {
        if (ctx == null) return null

        val expression = registry.registerExpression(ctx)
        expression.ownedRelationship.add(visitReferenceTyping(ctx.referenceTyping()) as Relationship)

        return expression
    }

    private fun visitFeatureChainMember(
        ctx: FeatureChainMemberContext?,
        targetCtx: ParserRuleContext? = null
    ): Element? {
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
            visitOwnedFeatureChain(ctx.ownedFeatureChain())?.let {
                ParseUtil.addRelatedElement(membership, it)
            }
        }

        return membership
    }

    private fun visitBaseExpression(ctx: BaseExpressionContext?): Element? {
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

    private fun visitBodyExpression(ctx: BodyExpressionContext?): Element? {
        if (ctx == null) return null

        val featureReferenceExpression = registry.registerFeatureReferenceExpression(ctx)
        featureReferenceExpression.ownedRelationship.add(visitExpressionBodyMember(ctx.expressionBodyMember()) as Relationship)

        return featureReferenceExpression
    }

    private fun visitExpressionBodyMember(ctx: ExpressionBodyMemberContext?): Element? {
        if (ctx == null) return null

        val featureMembership = registry.registerFeatureMembership(ctx)
        featureMembership.ownedRelatedElement.add(visitExpressionBody(ctx.expressionBody()) as Element)

        return featureMembership
    }

    private fun visitBodyParameterMember(ctx: BodyParameterMemberContext?): Element? {
        TODO()
    }

    private fun visitBodyParameter(ctx: BodyParameterContext?): Element? {
        TODO()
    }

    private fun visitSequenceExpression(ctx: SequenceExpressionContext?): Element? {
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

    private fun visitFeatureReferenceExpression(ctx: FeatureReferenceExpressionContext?): Element? {
        if (ctx == null) return null

        val featureReferenceExpression = registry.registerFeatureReferenceExpression(ctx)
        ParseUtil.addRelationship(featureReferenceExpression,visitFeatureReferenceMember(ctx.featureReferenceMember()) as Relationship)
        return featureReferenceExpression
    }

    private fun visitFeatureReferenceMember(ctx: FeatureReferenceMemberContext?): Element? {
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

    private fun visitMetadataAccessExpression(ctx: MetadataAccessExpressionContext?): Element? {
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

    private fun visitInvocationExpression(ctx: InvocationExpressionContext?): Element? {
        if (ctx == null) return null

        val invocationExpression = registry.registerInvocationExpression(ctx)
        ParseUtil.addRelationship(invocationExpression,visitOwnedFeatureTyping(ctx.ownedFeatureTyping()) as Relationship)
        visitArgumentList(ctx.argumentList(), invocationExpression)

        return invocationExpression
    }

    /**
     * @param needReference 处理带有featureChain的特化时会连带处理featureChain，不添加额外的ReferenceAssignment
     */
    private fun visitOwnedFeatureChain(ctx: OwnedFeatureChainContext?, needReference: Boolean = true): Element? {
        if (ctx == null) return null
        val feature = registry.registerFeature(ctx)
        if (needReference) {
            registry.addReferenceAssignment(FeatureChainAssignment(registry.getDecl(feature)!!), ctx)
        }
        visitFeatureChain(ctx.featureChain(), feature)
        return feature
    }

    private fun visitFeatureChain(ctx: FeatureChainContext?, feature: Feature) {
        ctx!!.ownedRelationship.forEach {
            ParseUtil.addRelationship(feature, visitOwnedFeatureChaining(it) as Relationship)
        }
    }

    private fun visitOwnedFeatureChaining(ctx: OwnedFeatureChainingContext?): Element? {
        if (ctx == null) return null
        val featureChaining = registry.registerFeatureChaining(ctx)
        featureChaining.chainingFeature.declaredName = ctx.qualifiedName().text
        return featureChaining
    }

    private fun visitArgumentList(ctx: ArgumentListContext?, expression: Expression) {
        if (ctx == null) return

        ctx.namedArgumentList()?.let { visitNamedArgumentList(it,expression) }
        ctx.positionalArgumentList()?.let { visitPositionalArgumentList(it,expression) }
    }

    private fun visitPositionalArgumentList(ctx: PositionalArgumentListContext?, expression: Expression) {
        if (ctx == null) return

        ctx.argumentMember().forEach { argumentMemberContext ->
            expression.ownedRelationship.add(visitArgumentMember(argumentMemberContext) as Relationship)
        }
    }

    private fun visitArgumentMember(ctx: ArgumentMemberContext?): Element? {
        if (ctx == null) return null

        val parameterMembership = registry.registerParameterMembership(ctx)
        parameterMembership.ownedRelatedElement.add(visitArgument(ctx.argument()) as Element)

        return parameterMembership
    }

    private fun visitArgument(ctx: ArgumentContext?): Element? {
        if (ctx == null) return null

        val feature = registry.registerFeature(ctx)
        feature.ownedRelationship.add(visitArgumentValue(ctx.argumentValue()) as Relationship)

        return feature
    }

    private fun visitNamedArgumentList(ctx: NamedArgumentListContext?, expression: Expression) {
        if (ctx == null) return

        ctx.namedArgumentMember().forEach { namedArgumentMemberContext ->
            expression.ownedRelationship.add(visitNamedArgumentMember(namedArgumentMemberContext) as Relationship)
        }
    }

    private fun visitNamedArgumentMember(ctx: NamedArgumentMemberContext?): Element? {
        if (ctx == null) return null

        val parameterMembership = registry.registerParameterMembership(ctx)
        parameterMembership.ownedRelatedElement.add(visitNamedArgument(ctx.namedArgument()) as Element)

        return parameterMembership
    }

    private fun visitNamedArgument(ctx: NamedArgumentContext?): Element? {
        if (ctx == null) return null

        val feature = registry.registerFeature(ctx)
        feature.ownedRelationship.add(visitParameterRedefinition(ctx.parameterRedefinition()) as Relationship)
        feature.ownedRelationship.add(visitArgumentValue(ctx.argumentValue()) as Relationship)

        return feature
    }

    private fun visitParameterRedefinition(ctx: ParameterRedefinitionContext?): Element? {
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

    private fun visitArgumentValue(ctx: ArgumentValueContext?): Element? {
        if (ctx == null) return null

        val featureValue = registry.registerFeatureValue(ctx)
        featureValue.ownedRelatedElement.add(visitOwnedExpression(ctx.ownedExpression()) as Element)

        return featureValue
    }

    private fun visitNullExpression(ctx: NullExpressionContext?): Element? {
        if (ctx == null) return null
        return registry.registerNullExpression(ctx)
    }

    private fun visitLiteralExpression(ctx: LiteralExpressionContext?): Element? {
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

    private fun visitLiteralBoolean(ctx: LiteralBooleanContext?): Element? {
        if (ctx == null) return null
        val literalBoolean = registry.registerLiteralBoolean(ctx)
        if (ctx.booleanValue().TRUE() != null)
            literalBoolean.value = true
        else
            literalBoolean.value = false
        return literalBoolean
    }

    private fun visitLiteralString(ctx: LiteralStringContext?): Element? {
        if (ctx == null) return null
        val literalString = registry.registerLiteralString(ctx)
        literalString.value = ctx.STRING_VALUE().text
        return literalString
    }

    private fun visitLiteralInteger(ctx: LiteralIntegerContext?): Element? {
        if (ctx == null) return null
        val literalInteger = registry.registerLiteralInteger(ctx)
        literalInteger.value = ctx.DECIMAL_VALUE().text.toInt()
        return literalInteger
    }

    private fun visitLiteralReal(ctx: LiteralRealContext?): Element? {
        if (ctx == null) return null
        val literalRational = registry.registerLiteralRational(ctx)
        literalRational.value = ctx.realValue().text.toDouble()
        return literalRational
    }

    private fun visitLiteralInfinity(ctx: LiteralInfinityContext?): Element? {
        if (ctx == null) return null
        val literalInfinity = registry.registerLiteralInfinity(ctx)
        return literalInfinity
    }

    fun addBinaryExpression(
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

}