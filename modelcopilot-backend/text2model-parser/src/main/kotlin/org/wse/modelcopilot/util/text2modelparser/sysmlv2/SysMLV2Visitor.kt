package org.wse.modelcopilot.util.text2modelparser.sysmlv2

import org.antlr.v4.runtime.CharStreams
import org.antlr.v4.runtime.CommonTokenStream
import org.antlr.v4.runtime.DefaultErrorStrategy
import org.antlr.v4.runtime.ParserRuleContext
import org.wse.modelcopilot.metamodel.generated.kerml.elements.Element
import org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.*
import org.wse.modelcopilot.metamodel.generated.kerml.elements.*
import org.wse.modelcopilot.text2modelparser.SysmlParserLexer
import org.wse.modelcopilot.text2modelparser.SysmlParserParser
import org.wse.modelcopilot.text2modelparser.SysmlParserParser.*
import org.wse.modelcopilot.util.text2modelparser.base.*
import org.wse.modelcopilot.util.text2modelparser.base.finder.*
import org.wse.modelcopilot.util.text2modelparser.exceptions.ParsingException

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

        // 设置一个空的scope作为rootNamespace的scope 没有实际作用
        val rootNamespaceScope = Scope()
        registry.setScope(rootNamespaceScope)

        registry.file = file
        val rootNamespace = visitRootNamespace(root.rootNamespace())
        file.isParsed = true

        // 将需要后处理的内容保存进file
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

    private fun visitRootNamespace(ctx: RootNamespaceContext?): Element? {
        if (ctx == null) return null

        val namespace = registry.registerNamespace(ctx).also {
            registry.curNamespace = it
        }

        registry.enterNamespace(namespace)
        ctx.packageBodyElement().forEach { packageBodyElementContext ->
            ParseUtil.addRelationship(namespace, visitPackageBodyElement(packageBodyElementContext) as Relationship)
        }
        registry.exitNamespace(ctx)
        //registry.createMapForScope() // 为顶层scope创建按名称索引的map
        return namespace
    }

    private fun visitMemberPrefix(ctx: MemberPrefixContext?, membership: Membership) {
        if (ctx?.visibilityIndicator() != null) {
            membership.visibility = SysMLV2ParseUtil.visibilityFromStr(ctx.visibilityIndicator().text)
        } else {
            membership.visibility = VisibilityKind.PUBLIC
        }
    }

    private fun visitIdentification(ctx: IdentificationContext?, element: Element) {
        if (ctx == null) return

        ctx.declaredShortName?.let { element.declaredShortName = ctx.declaredShortName.text }
        ctx.declaredName?.let { element.declaredName = ctx.declaredName.text }
    }

    private fun visitName(ctx: NameContext?): Element? {
        TODO()
    }

    private fun visitRelationshipBody(ctx: RelationshipBodyContext?, relationship: Relationship) {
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

    private fun visitQualifiedName(ctx: QualifiedNameContext?): Element? {
        TODO()
    }

    private fun visitQualification(ctx: QualificationContext?): Element? {
        TODO()
    }

    private fun visitDependency(ctx: DependencyContext?): Element? {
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

    private fun visitDependencyDeclaration(ctx: DependencyDeclarationContext?, dependency: Dependency) {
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

    private fun visitAnnotation(ctx: AnnotationContext?): Element? {
        if (ctx == null) return null
        val annotation = registry.registerAnnotation(ctx)
        registry.addReferenceAssignment(
            ReferenceAssignment(
                registry.getDecl(annotation)!!,
                "annotatedElement",
                ctx.qualifiedName().text,
                Element::class
            ), ctx
        )
        return annotation
    }

    private fun visitOwnedAnnotation(ctx: OwnedAnnotationContext?): Element? {
        if (ctx == null) return null
        val annotation = registry.registerAnnotation(ctx)
        ParseUtil.addRelatedElement(annotation, visitAnnotatingElement(ctx.annotatingElement())!!)
        return annotation
    }

    private fun visitAnnotatingMember(ctx: AnnotatingMemberContext?): Element? {
        if (ctx == null) return null
        val owningMembership = registry.registerOwningMembership(ctx)
        ParseUtil.addRelatedElement(owningMembership, visitAnnotatingElement(ctx.annotatingElement())!!)
        return owningMembership
    }

    private fun visitAnnotatingElement(ctx: AnnotatingElementContext?): Element? {
        if (ctx == null) return null
        return when {
            ctx.comment() != null -> visitComment(ctx.comment())
            ctx.documentation() != null -> visitDocumentation(ctx.documentation())
            ctx.textualRepresentation() != null -> visitTextualRepresentation(ctx.textualRepresentation())
            ctx.metadataUsage() != null -> visitMetadataUsage(ctx.metadataUsage())
            else -> throw ParsingException("AnnotatingElement", ctx, registry.file.name)
        }
    }

    private fun visitComment(ctx: CommentContext?): Element? {
        if (ctx == null) return null
        val comment = registry.registerComment(ctx)

        ctx.identification()?.let { visitIdentification(it, comment) }
        ctx.ownedRelationship?.forEach {
            ParseUtil.addRelationship(comment, visitAnnotation(it) as Relationship)
        }
        ctx.locale?.let { comment.locale = it.text }
        comment.body = ctx.body.text
        return comment
    }

    private fun visitDocumentation(ctx: DocumentationContext?): Element? {
        if (ctx == null) return null
        val documentation = registry.registerDocumentation(ctx)

        ctx.identification()?.let { visitIdentification(it, documentation) }
        ctx.locale?.let { documentation.locale = it.text }
        documentation.body = ctx.body.text
        return documentation
    }

    private fun visitTextualRepresentation(ctx: TextualRepresentationContext?): Element? {
        if (ctx == null) return null
        val textualRepresentation = registry.registerTextualRepresentation(ctx)

        ctx.identification()?.let { visitIdentification(it, textualRepresentation) }
        textualRepresentation.language = ctx.language.text
        textualRepresentation.body = ctx.body.text
        return textualRepresentation
    }

    private fun visitMetadataDefinition(ctx: MetadataDefinitionContext?): Element? {
        if (ctx == null) return null
        val metadataDefinition = registry.registerMetadataDefinition(ctx)

        if (ctx.isAbstract != null) metadataDefinition.isAbstract = true
        ctx.definitionExtensionKeyword().forEach { definitionExtensionKeywordCtx ->
            visitDefinitionExtensionKeyword(definitionExtensionKeywordCtx, metadataDefinition)
        }
        visitDefinition(ctx.definition(), metadataDefinition)
        return metadataDefinition
    }

    private fun visitMetadataTyping(ctx: MetadataTypingContext?): Element? {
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

    private fun visitMetadataUsage(ctx: MetadataUsageContext?): Element? {
        if (ctx == null) return null
        val metadataUsage = registry.registerMetadataUsage(ctx)

        ctx.usageExtensionKeyword().forEach {
            visitUsageExtensionKeyword(it, metadataUsage)
        }
        visitMetadataUsageDeclaration(ctx.metadataUsageDeclaration(), metadataUsage)
        ctx.ownedRelationship.forEach {
            ParseUtil.addRelationship(metadataUsage, visitAnnotation(it) as Relationship)
        }
        visitMetadataBody(ctx.metadataBody(), metadataUsage)

        return metadataUsage
    }

    private fun visitMetadataUsageDeclaration(ctx: MetadataUsageDeclarationContext?, metadataUsage: MetadataUsage) {
        if (ctx == null) return
        if (ctx.identification() != null) visitIdentification(ctx.identification(), metadataUsage)
        ParseUtil.addRelationship(metadataUsage, visitMetadataTyping(ctx.metadataTyping()) as Relationship)
    }

    private fun visitMetadataBody(ctx: MetadataBodyContext?, usage: Usage) {
        if (ctx != null && ctx.SEMI() == null) {
            registry.enterNamespace(usage)
            ctx.definitionMember()?.forEach { definitionMemberContext ->
                visitDefinitionMember(definitionMemberContext).let {
                    ParseUtil.addRelationship(usage, it as Relationship)
                }
            }
            ctx.metadataBodyUsageMember()?.forEach { metadataBodyUsageMemberContext ->
                visitMetadataBodyUsageMember(metadataBodyUsageMemberContext).let {
                    ParseUtil.addRelationship(usage, it as Relationship)
                }
            }
            ctx.aliasMember()?.forEach { aliasMemberContext ->
                visitAliasMember(aliasMemberContext).let {
                    ParseUtil.addRelationship(usage, it as Relationship)
                }
            }
            ctx.importRule()?.forEach { importRuleContext ->
                visitImportRule(importRuleContext).let {
                    ParseUtil.addRelationship(usage, it as Relationship)
                }
            }
            registry.exitNamespace(ctx)
        }
    }

    private fun visitMetadataBodyUsage(ctx: MetadataBodyUsageContext?): Element? {
        if (ctx == null) return null
        val referenceUsage = registry.registerReferenceUsage(ctx)
        ParseUtil.addRelationship(referenceUsage, visitOwnedRedefinition(ctx.ownedRedefinition()) as Relationship)
        ctx.featureSpecializationPart()?.let { visitFeatureSpecializationPart(it, referenceUsage) }
        ctx.valuePart()?.let { visitValuePart(it, referenceUsage) }
        visitMetadataBody(ctx.metadataBody(), referenceUsage)
        return referenceUsage
    }

    private fun visitMetadataBodyUsageMember(ctx: MetadataBodyUsageMemberContext?): Element? {
        if (ctx == null) return null
        val featureMembership = registry.registerFeatureMembership(ctx)
        ParseUtil.addRelatedElement(featureMembership, visitMetadataBodyUsage(ctx.metadataBodyUsage())!!)
        return featureMembership
    }

    private fun visitPrefixMetadataMember(ctx: PrefixMetadataMemberContext?): Element? {
        if (ctx == null) return null
        val owningMembership = registry.registerOwningMembership(ctx)
        ParseUtil.addRelatedElement(owningMembership, visitPrefixMetadataUsage(ctx.prefixMetadataUsage()) as Element)
        return owningMembership
    }

    private fun visitPrefixMetadataUsage(ctx: PrefixMetadataUsageContext?): Element? {
        if (ctx == null) return null
        val metadataUsage: MetadataUsage = registry.registerMetadataUsage(ctx)
        ParseUtil.addRelationship(metadataUsage, visitMetadataTyping(ctx.metadataTyping()) as Relationship)
        return metadataUsage
    }

    private fun visitPrefixMetadataAnnotation(ctx: PrefixMetadataAnnotationContext?): Element? {
        if (ctx == null) return null

        val annotation = registry.registerAnnotation(ctx)
        visitPrefixMetadataUsage((ctx.prefixMetadataUsage()))?.let { ParseUtil.addRelatedElement(annotation, it) }
        return annotation
    }

    private fun visitPackage(ctx: PackageContext?): Element? {
        if (ctx == null) return null
        val packageElement = registry.registerPackage(ctx)
        ctx.prefixMetadataMember().forEach {
            ParseUtil.addRelationship(packageElement, visitPrefixMetadataMember(it) as Relationship)
        }
        visitPackageDeclaration(ctx.packageDeclaration(), packageElement)
        visitPackageBody(ctx.packageBody(), packageElement)

        return packageElement
    }

    private fun visitLibraryPackage(ctx: LibraryPackageContext?): Element? {
        if (ctx == null) return null
        val libraryPackage = registry.registerLibraryPackage(ctx)

        if (ctx.isStandard != null) {
            libraryPackage.isStandard = true
        }
        ctx.prefixMetadataMember().forEach { prefixMetadataMemberCtx ->
            ParseUtil.addRelationship(
                libraryPackage,
                visitPrefixMetadataMember(prefixMetadataMemberCtx) as Relationship
            )
        }
        visitPackageDeclaration(ctx.packageDeclaration(), libraryPackage)
        visitPackageBody(ctx.packageBody(), libraryPackage)

        return libraryPackage
    }

    private fun visitPackageDeclaration(ctx: PackageDeclarationContext?, packageElement: Package) {
        if (ctx?.identification() != null) {
            visitIdentification(ctx.identification(), packageElement)
        }
    }

    private fun visitPackageBody(ctx: PackageBodyContext?, packageElement: Package) {
        if (ctx == null) return

        registry.enterNamespace(packageElement)
        ctx.children.forEach {
            when (it) {
                is PackageMemberContext -> ParseUtil.addRelationship(
                    packageElement,
                    visitPackageMember(it) as Relationship
                )

                is ElementFilterMemberContext -> ParseUtil.addRelationship(
                    packageElement,
                    visitElementFilterMember(it) as Relationship
                )

                is AliasMemberContext -> ParseUtil.addRelationship(packageElement, visitAliasMember(it) as Relationship)
                is ImportRuleContext -> ParseUtil.addRelationship(packageElement, visitImportRule(it) as Relationship)
            }
        }
        registry.exitNamespace(ctx)
    }

    private fun visitPackageBodyElement(ctx: PackageBodyElementContext?): Element? {
        if (ctx == null) return null

        return when {
            ctx.packageMember() != null -> visitPackageMember(ctx.packageMember())
            ctx.elementFilterMember() != null -> visitElementFilterMember(ctx.elementFilterMember())
            ctx.aliasMember() != null -> visitAliasMember(ctx.aliasMember())
            ctx.importRule() != null -> visitImportRule(ctx.importRule())
            else -> throw ParsingException("PackageBodyElement", ctx, registry.file.name)
        }
    }

    private fun visitPackageMember(ctx: PackageMemberContext?): Element? {
        if (ctx == null) return null

        val owningMembership = registry.registerOwningMembership(ctx)

        visitMemberPrefix(ctx.memberPrefix(), owningMembership)
        visitDefinitionElement(ctx.definitionElement())?.let { ParseUtil.addRelatedElement(owningMembership, it) }
        visitUsageElement(ctx.usageElement())?.let { ParseUtil.addRelatedElement(owningMembership, it) }

        return owningMembership
    }

    private fun visitElementFilterMember(ctx: ElementFilterMemberContext?): Element? {
        if (ctx == null) return null
        val elementFilterMember = registry.registerElementFilterMembership(ctx)
        visitMemberPrefix(ctx.memberPrefix(), elementFilterMember)
        visitOwnedExpression(ctx.ownedExpression())?.let { ParseUtil.addRelatedElement(elementFilterMember, it) }
        return elementFilterMember
    }

    private fun visitAliasMember(ctx: AliasMemberContext?): Element? {
        if (ctx == null) return null
        val membership = registry.registerMembership(ctx)
        visitMemberPrefix(ctx.memberPrefix(),membership)
        if (ctx.memberShortName != null)
            membership.memberShortName=ctx.memberShortName.text
        if (ctx.memberName != null)
            membership.memberName=ctx.memberName.text
        registry.addReferenceAssignment(
            ReferenceAssignment(
                registry.getDecl(membership)!!,
                "memberElement",
                ctx.qualifiedName().text,
                Element::class
            ), ctx
        )
        visitRelationshipBody(ctx.relationshipBody(), membership)
        return membership
    }

    private fun visitImportPrefix(ctx: ImportPrefixContext?, importElement: Import) {
        if (ctx == null) return
        if (ctx.visibilityIndicator() != null) {
            importElement.visibility = SysMLV2ParseUtil.visibilityFromStr(ctx.visibilityIndicator().text)
        } else {
            importElement.visibility = VisibilityKind.PUBLIC
        }
        if (ctx.isImportAll != null) {
            importElement.isImportAll = true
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
        if (ctx.isRecursive != null) membershipImport.isRecursive = true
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

        if (ctx.isRecursive != null) namespaceImport.isRecursive = true
        registry.addReferenceAssignment(
            ImportAssignment(
                registry.getDecl(namespaceImport)!!,
                importedName = ctx.qualifiedName().text
            ), ctx
        )
    }

    private fun visitFilterPackage(ctx: FilterPackageContext?): Element? {
        if (ctx == null) return null
        val filterPackage = registry.registerPackage(ctx)
        ParseUtil.addRelationship(filterPackage, visitFilterPackageImport(ctx.filterPackageImport()) as Relationship)
        ctx.filterPackageMember().forEach {
            ParseUtil.addRelationship(filterPackage, visitFilterPackageMember(it) as Relationship)
        }
        return filterPackage
    }

    private fun visitFilterPackageImport(ctx: FilterPackageImportContext?): Element? {
        val importElement = if (ctx!!.filterPackageMembershipImport() != null) {
            visitFilterPackageMembershipImport(ctx.filterPackageMembershipImport())
        } else {
            visitFilterPackageNamespaceImport(ctx.filterPackageNamespaceImport())
        }
        return importElement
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
        elementFilterMembership.visibility = VisibilityKind.PRIVATE
        ParseUtil.addRelatedElement(elementFilterMembership, visitOwnedExpression(ctx.ownedExpression())!!)
        return elementFilterMembership
    }

    private fun visitDefinitionElement(ctx: DefinitionElementContext?): Element? {
        if (ctx == null) return null
        return when {
            ctx.package_() != null -> visitPackage(ctx.package_())
            ctx.libraryPackage() != null -> visitLibraryPackage(ctx.libraryPackage())
            ctx.annotatingElement() != null -> visitAnnotatingElement(ctx.annotatingElement())
            ctx.dependency() != null -> visitDependency(ctx.dependency())
            ctx.attributeDefinition() != null -> visitAttributeDefinition(ctx.attributeDefinition())
            ctx.enumerationDefinition() != null -> visitEnumerationDefinition(ctx.enumerationDefinition())
            ctx.occurrenceDefinition() != null -> visitOccurrenceDefinition(ctx.occurrenceDefinition())
            ctx.individualDefinition() != null -> visitIndividualDefinition(ctx.individualDefinition())
            ctx.itemDefinition() != null -> visitItemDefinition(ctx.itemDefinition())
            ctx.metadataDefinition() != null -> visitMetadataDefinition(ctx.metadataDefinition())
            ctx.partDefinition() != null -> visitPartDefinition(ctx.partDefinition())
            ctx.connectionDefinition() != null -> visitConnectionDefinition(ctx.connectionDefinition())
            ctx.flowConnectionDefinition() != null -> visitFlowConnectionDefinition(ctx.flowConnectionDefinition())
            ctx.interfaceDefinition() != null -> visitInterfaceDefinition(ctx.interfaceDefinition())
            ctx.allocationDefinition() != null -> visitAllocationDefinition(ctx.allocationDefinition())
            ctx.portDefinition() != null -> visitPortDefinition(ctx.portDefinition())
            ctx.actionDefinition() != null -> visitActionDefinition(ctx.actionDefinition())
            ctx.calculationDefinition() != null -> visitCalculationDefinition(ctx.calculationDefinition())
            ctx.stateDefinition() != null -> visitStateDefinition(ctx.stateDefinition())
            ctx.constraintDefinition() != null -> visitConstraintDefinition(ctx.constraintDefinition())
            ctx.requirementDefinition() != null -> visitRequirementDefinition(ctx.requirementDefinition())
            ctx.concernDefinition() != null -> visitConcernDefinition(ctx.concernDefinition())
            ctx.caseDefinition() != null -> visitCaseDefinition(ctx.caseDefinition())
            ctx.analysisCaseDefinition() != null -> visitAnalysisCaseDefinition(ctx.analysisCaseDefinition())
            ctx.verificationCaseDefinition() != null -> visitVerificationCaseDefinition(ctx.verificationCaseDefinition())
            ctx.useCaseDefinition() != null -> visitUseCaseDefinition(ctx.useCaseDefinition())
            ctx.viewDefinition() != null -> visitViewDefinition(ctx.viewDefinition())
            ctx.viewpointDefinition() != null -> visitViewpointDefinition(ctx.viewpointDefinition())
            ctx.renderingDefinition() != null -> visitRenderingDefinition(ctx.renderingDefinition())
            ctx.extendedDefinition() != null -> visitExtendedDefinition(ctx.extendedDefinition())
            else -> throw ParsingException("DefinitionElement", ctx, registry.file.name)
        }
    }

    private fun visitUsageElement(ctx: UsageElementContext?): Element? {
        if (ctx == null) return null
        return when {
            ctx.nonOccurrenceUsageElement() != null -> visitNonOccurrenceUsageElement(ctx.nonOccurrenceUsageElement())
            ctx.occurrenceUsageElement() != null -> visitOccurrenceUsageElement(ctx.occurrenceUsageElement())
            else -> throw ParsingException("UsageElement", ctx, registry.file.name)
        }
    }

    private fun visitSubclassificationPart(ctx: SubclassificationPartContext?, classifier: Classifier) {
        if (ctx == null) return
        ctx.ownedRelationship.forEach { ownedSubclassificationCtx ->
            ParseUtil.addRelationship(
                classifier,
                visitOwnedSubclassification(ownedSubclassificationCtx) as Relationship
            )
        }
    }

    private fun visitOwnedSubclassification(ctx: OwnedSubclassificationContext?): Element? {
        if (ctx == null) return null
        val subclassification: Subclassification = registry.registerSubclassification(ctx)

        registry.addReferenceAssignment(
            SubclassificationAssignment(
                registry.getDecl(subclassification)!!,
                superclassifierName = ctx.qualifiedName()?.text
            ), ctx
        )

        return subclassification
    }

    private fun visitFeatureDeclaration(ctx: FeatureDeclarationContext?, feature: Feature) {
        if (ctx == null) return
        if (ctx.identification() != null) visitIdentification(ctx.identification(), feature)
        visitFeatureSpecializationPart(ctx.featureSpecializationPart(), feature)
    }

    private fun visitFeatureSpecializationPart(ctx: FeatureSpecializationPartContext?, feature: Feature) {
        if (ctx == null) return
        if (ctx.leftFeature.isNotEmpty()) {
            ctx.leftFeature.forEach {
                visitFeatureSpecialization(it, feature)
            }
            if (ctx.multiplicityPart() != null) visitMultiplicityPart(ctx.multiplicityPart(), feature)
            ctx.rightFeature.forEach {
                visitFeatureSpecialization(it, feature)
            }
        } else {
            visitMultiplicityPart(ctx.multiplicityPart(), feature)
            ctx.featureSpecialization().forEach {
                visitFeatureSpecialization(it, feature)
            }
        }
    }

    private fun visitMultiplicityPart(ctx: MultiplicityPartContext?, feature: Feature) {
        if (ctx == null) return

        if (ctx.ownedMultiplicity() != null) {
            ParseUtil.addRelationship(feature, visitOwnedMultiplicity(ctx.ownedMultiplicity()) as Relationship)
        }
        if (ctx.isOrdered != null) feature.isOrdered = true
        if (ctx.isNonunique != null) feature.isUnique = false
    }

    private fun visitFeatureSpecialization(ctx: FeatureSpecializationContext?, feature: Feature) {
        if (ctx == null) return
        when {
            ctx.typings() != null -> visitTypings(ctx.typings(), feature)
            ctx.subsettings() != null -> visitSubsettings(ctx.subsettings(), feature)
            ctx.references() != null -> visitReferences(ctx.references(), feature)
            ctx.redefinitions() != null -> visitRedefinitions(ctx.redefinitions(), feature)
        }
    }

    private fun visitTypings(ctx: TypingsContext?, feature: Feature) {
        visitTypedBy(ctx!!.typedBy(), feature)
        ctx.featureTyping()?.forEach {
            ParseUtil.addRelationship(feature, visitFeatureTyping(it) as Relationship)
        }
    }

    private fun visitTypedBy(ctx: TypedByContext, feature: Feature) {
        ParseUtil.addRelationship(feature, visitFeatureTyping(ctx.featureTyping()) as Relationship)
    }

    private fun visitSubsettings(ctx: SubsettingsContext?, feature: Feature) {
        visitSubsets(ctx!!.subsets(), feature)
        ctx.ownedSubsetting()?.forEach {
            ParseUtil.addRelationship(feature, visitOwnedSubsetting(it) as Relationship)
        }
    }

    private fun visitSubsets(ctx: SubsetsContext, feature: Feature) {
        ParseUtil.addRelationship(feature, visitOwnedSubsetting(ctx.ownedSubsetting()) as Relationship)
    }

    private fun visitReferences(ctx: ReferencesContext?, feature: Feature) {
        if (ctx == null) return
        ParseUtil.addRelationship(
            feature,
            visitOwnedReferenceSubsetting(ctx.ownedReferenceSubsetting()) as Relationship
        )
    }

    private fun visitRedefinitions(ctx: RedefinitionsContext, feature: Feature) {
        visitRedefines(ctx.redefines(), feature)
        ctx.ownedRedefinition()?.forEach {
            ParseUtil.addRelationship(feature, visitOwnedRedefinition(it) as Relationship)
        }
    }

    private fun visitRedefines(ctx: RedefinesContext, feature: Feature) {
        ParseUtil.addRelationship(feature, visitOwnedRedefinition(ctx.ownedRedefinition()) as Relationship)
    }


    private fun visitFeatureTyping(ctx: FeatureTypingContext?): Element? {
        ctx?.ownedFeatureTyping()?.let { return visitOwnedFeatureTyping(it) }
        ctx?.conjugatedPortTyping()?.let { return visitConjugatedPortTyping(it) }
        return null;
    }

    private fun visitOwnedSubsetting(ctx: OwnedSubsettingContext?): Element? {
        if (ctx == null) return null
        val subsetting = registry.registerSubsetting(ctx)

        registry.addReferenceAssignment(
            SubsettingAssignment(
                registry.getDecl(subsetting)!!,
                subsettedFeatureName = ctx.qualifiedName()?.text
            ), ctx
        )
        if (ctx.ownedFeatureChain() != null) {
            ParseUtil.addRelatedElement(subsetting, visitOwnedFeatureChain(ctx.ownedFeatureChain(), needReference = false)!!)
        }

        return subsetting
    }

    private fun visitOwnedReferenceSubsetting(ctx: OwnedReferenceSubsettingContext?): Element? {
        if (ctx == null) return null
        val referenceSubsetting = registry.registerReferenceSubsetting(ctx)

        registry.addReferenceAssignment(
            ReferenceSubsettingAssignment(
                registry.getDecl(referenceSubsetting)!!,
                referencedFeatureName = ctx.qualifiedName()?.text
            ), ctx
        )
        if (ctx.ownedFeatureChain() != null) {
            ParseUtil.addRelatedElement(
                referenceSubsetting,
                visitOwnedFeatureChain(ctx.ownedFeatureChain(), needReference = false)!!
            )
        }
        return referenceSubsetting
    }

    private fun visitOwnedRedefinition(ctx: OwnedRedefinitionContext?): Element? {
        if (ctx == null) return null
        val redefinition = registry.registerRedefinition(ctx)

        registry.addReferenceAssignment(
            RedefineAssignment(
                registry.getDecl(redefinition)!!,
                redefinedFeatureName = ctx.qualifiedName()?.text
            ), ctx
        )
        if (ctx.ownedFeatureChain() != null) {
            ParseUtil.addRelatedElement(
                redefinition,
                visitOwnedFeatureChain(ctx.ownedFeatureChain(), needReference = false)!!
            )
        }
        return redefinition
    }

    private fun visitOwnedMultiplicity(ctx: OwnedMultiplicityContext?): Element? {
        if (ctx == null) return null

        val owningMembership = registry.registerOwningMembership(ctx)
        ParseUtil.addRelatedElement(owningMembership, visitMultiplicityRange(ctx.multiplicityRange())!!)

        return owningMembership
    }

    private fun visitMultiplicityRange(ctx: MultiplicityRangeContext?): Element? {
        if (ctx == null) return null
        val multiplicityRange = registry.registerMultiplicityRange(ctx)
        ctx.ownedRelationship.forEach {
            ParseUtil.addRelationship(multiplicityRange, visitMultiplicityExpressionMember(it) as Relationship)
        }
        // 设置multiplicityRange上下界
        multiplicityRange.upperBound = multiplicityRange.ownedRelationship[0].ownedRelatedElement[0] as Expression
        if (multiplicityRange.ownedRelationship.size > 1) {
            multiplicityRange.lowerBound = multiplicityRange.ownedRelationship[1].ownedRelatedElement[0] as Expression
        }
        return multiplicityRange
    }

    private fun visitMultiplicityExpressionMember(ctx: MultiplicityExpressionMemberContext?): Element? {
        if (ctx == null) return null
        val owningMembership = registry.registerOwningMembership(ctx)
        if (ctx.literalExpression() != null) {
            ParseUtil.addRelatedElement(owningMembership, visitLiteralExpression(ctx.literalExpression())!!)
        } else {
            ParseUtil.addRelatedElement(
                owningMembership,
                visitFeatureReferenceExpression(ctx.featureReferenceExpression())!!
            )
        }
        return owningMembership
    }

    private fun visitBasicDefinitionPrefix(ctx: BasicDefinitionPrefixContext?, definition: Definition) {
        if (ctx == null) return
        if (ctx.isAbstract != null)
            definition.isAbstract = true
        else if (ctx.isVariation != null)
            definition.isVariation = true
    }

    private fun visitDefinitionExtensionKeyword(
        ctx: DefinitionExtensionKeywordContext?,
        definition: Definition
    ) {
        if (ctx == null) return
        ParseUtil.addRelationship(definition, visitPrefixMetadataMember(ctx.prefixMetadataMember()) as Relationship)
    }

    private fun visitDefinitionPrefix(ctx: DefinitionPrefixContext?, definition: Definition) {
        if (ctx == null) return
        visitBasicDefinitionPrefix(ctx.basicDefinitionPrefix(), definition)
        ctx.definitionExtensionKeyword().forEach { definitionExtensionKeywordCtx ->
            visitDefinitionExtensionKeyword(definitionExtensionKeywordCtx, definition)
        }
    }

    private fun visitDefinition(ctx: DefinitionContext?, definition: Definition) {
        visitDefinitionDeclaration(ctx?.definitionDeclaration(), definition)
        visitDefinitionBody(ctx?.definitionBody(), definition)
    }

    private fun visitDefinitionDeclaration(ctx: DefinitionDeclarationContext?, definition: Definition) {
        if (ctx == null) return

        visitIdentification(ctx.identification(), definition)
        visitSubclassificationPart(ctx.subclassificationPart(), definition)
    }

    private fun visitDefinitionBody(ctx: DefinitionBodyContext?, type: Type) {
        if (ctx == null) return
        registry.enterNamespace(type)
        ctx.definitionBodyItem()?.forEach { definitionBodyItemCtx ->
            visitDefinitionBodyItem(definitionBodyItemCtx, type)
        }
        registry.exitNamespace(ctx)
    }

    private fun visitDefinitionBodyItem(ctx: DefinitionBodyItemContext?, type: Type) {
        if (ctx == null) return
        when {
            ctx.definitionMember() != null -> ParseUtil.addRelationship(
                type,
                visitDefinitionMember(ctx.definitionMember()) as Relationship
            )

            ctx.variantUsageMember() != null -> ParseUtil.addRelationship(
                type,
                visitVariantUsageMember(ctx.variantUsageMember()) as Relationship
            )

            ctx.nonOccurrenceUsageMember() != null -> ParseUtil.addRelationship(
                type,
                visitNonOccurrenceUsageMember(ctx.nonOccurrenceUsageMember()) as Relationship
            )

            ctx.occurrenceUsageMember() != null -> {
                ParseUtil.addRelationship(type, visitOccurrenceUsageMember(ctx.occurrenceUsageMember()) as Relationship)
                if (ctx.emptySuccessionMember() != null) {
                    ParseUtil.addRelationship(
                        type,
                        visitEmptySuccessionMember(ctx.emptySuccessionMember()) as Relationship
                    )
                }

            }

            ctx.aliasMember() != null -> ParseUtil.addRelationship(
                type,
                visitAliasMember(ctx.aliasMember()) as Relationship
            )

            else -> ParseUtil.addRelationship(type, visitImportRule(ctx.importRule()) as Relationship)
        }
    }

    private fun visitDefinitionMember(ctx: DefinitionMemberContext?): Element? {
        if (ctx == null) return null

        val owningMembership: OwningMembership = registry.registerOwningMembership(ctx)

        visitMemberPrefix(ctx.memberPrefix(), owningMembership)
        visitDefinitionElement(ctx.definitionElement())?.let { ParseUtil.addRelatedElement(owningMembership, it) }
        return owningMembership
    }

    private fun visitVariantUsageMember(ctx: VariantUsageMemberContext?): Element? {
        if (ctx == null) return null

        val variantMembership = registry.registerVariantMembership(ctx)

        visitMemberPrefix(ctx.memberPrefix(), variantMembership)
        visitVariantUsageElement(ctx.variantUsageElement())?.let { ParseUtil.addRelatedElement(variantMembership, it) }

        return variantMembership
    }

    private fun visitNonOccurrenceUsageMember(ctx: NonOccurrenceUsageMemberContext?): Element? {
        if (ctx == null) return null
        val featureMembership: FeatureMembership = registry.registerFeatureMembership(ctx)

        visitMemberPrefix(ctx.memberPrefix(), featureMembership)
        visitNonOccurrenceUsageElement(ctx.nonOccurrenceUsageElement())?.let {
            ParseUtil.addRelatedElement(featureMembership, it)
        }

        return featureMembership
    }

    private fun visitOccurrenceUsageMember(ctx: OccurrenceUsageMemberContext?): Element? {
        if (ctx == null) return null
        val featureMembership = registry.registerFeatureMembership(ctx)

        visitMemberPrefix(ctx.memberPrefix(), featureMembership)
        visitOccurrenceUsageElement(ctx.occurrenceUsageElement())?.let {
            ParseUtil.addRelatedElement(
                featureMembership,
                it
            )
        }

        return featureMembership
    }

    private fun visitStructureUsageMember(ctx: StructureUsageMemberContext?): Element? {
        if (ctx == null) return null

        val featureMembership = registry.registerFeatureMembership(ctx)

        visitMemberPrefix(ctx.memberPrefix(), featureMembership)
        visitStructureUsageElement(ctx.structureUsageElement())?.let {
            ParseUtil.addRelatedElement(
                featureMembership,
                it
            )
        }

        return featureMembership
    }

    private fun visitBehaviorUsageMember(ctx: BehaviorUsageMemberContext?): Element? {
        if (ctx == null) return null

        val featureMembership = registry.registerFeatureMembership(ctx)

        visitMemberPrefix(ctx.memberPrefix(), featureMembership)
        visitBehaviorUsageElement(ctx.behaviorUsageElement())?.let {
            ParseUtil.addRelatedElement(
                featureMembership,
                it
            )
        }

        return featureMembership
    }


    private fun visitFeatureDirection(ctx: FeatureDirectionContext?): Element? {
        TODO()
    }

    private fun visitRefPrefix(ctx: RefPrefixContext?, usage: Usage) {
        if (ctx == null) return
        ctx.featureDirection()?.let { usage.direction = SysMLV2ParseUtil.featureDirectionFromStr(it.text) }
        ctx.isAbstract?.let { usage.isAbstract = true }
        ctx.isVariation?.let { usage.isVariation = true }
        ctx.isReadOnly?.let { usage.isReadOnly = true }
        ctx.isDerived?.let { usage.isDerived = true }
        ctx.isEnd?.let { usage.isEnd = true }
    }

    private fun visitBasicUsagePrefix(ctx: BasicUsagePrefixContext?, usage: Usage) {
        if (ctx == null) return
        visitRefPrefix(ctx.refPrefix(), usage)
        if (ctx.isReference != null) {
            usage.isReference = true
        }
    }

    private fun visitUsageExtensionKeyword(ctx: UsageExtensionKeywordContext?, usage: Usage) {
        if (ctx == null) return
        visitPrefixMetadataMember(ctx.prefixMetadataMember())?.let {
            ParseUtil.addRelationship(
                usage,
                it as Relationship
            )
        }
    }

    private fun visitUsagePrefix(ctx: UsagePrefixContext?, usage: Usage) {
        if (ctx == null) return
        visitBasicUsagePrefix(ctx.basicUsagePrefix(), usage)
        ctx.usageExtensionKeyword().forEach { usageExtensionKeywordCtx ->
            visitUsageExtensionKeyword(usageExtensionKeywordCtx, usage)
        }
    }

    private fun visitUsage(ctx: UsageContext?, usage: Usage) {
        if (ctx == null) return
        if (ctx.usageDeclaration() != null) visitUsageDeclaration(ctx.usageDeclaration(), usage)
        visitUsageCompletion(ctx.usageCompletion(), usage)
    }

    private fun visitUsageDeclaration(ctx: UsageDeclarationContext?, usage: Usage) {
        visitFeatureDeclaration(ctx?.featureDeclaration(), usage)
    }

    private fun visitUsageCompletion(ctx: UsageCompletionContext?, usage: Usage) {
        if (ctx == null) return
        ctx.valuePart()?.let { visitValuePart(it, usage) }
        visitUsageBody(ctx.usageBody(), usage)
    }

    private fun visitUsageBody(ctx: UsageBodyContext?, usage: Usage) {
        visitDefinitionBody(ctx?.definitionBody(), usage)
    }

    private fun visitValuePart(ctx: ValuePartContext?, feature: Feature) {
        if (ctx == null) return

        visitFeatureValue(ctx.featureValue())?.let { ParseUtil.addRelationship(feature, it as Relationship) }
    }

    private fun visitFeatureValue(ctx: FeatureValueContext?): Element? {
        if (ctx == null) return null
        val featureValue: FeatureValue = registry.registerFeatureValue(ctx)
        ctx.ASSIGN()?.let { featureValue.isInitial = true }
        ctx.DEFAULT()?.let { featureValue.isDefault = true }
        visitOwnedExpression(ctx.ownedExpression())?.let { ParseUtil.addRelatedElement(featureValue, it) }
        return featureValue
    }

    private fun visitDefaultReferenceUsage(ctx: DefaultReferenceUsageContext?): Element? {
        if (ctx == null) return null
        val referenceUsage = registry.registerReferenceUsage(ctx)

        visitRefPrefix(ctx.refPrefix(), referenceUsage)
        visitUsage(ctx.usage(), referenceUsage)
        return referenceUsage
    }

    private fun visitReferenceUsage(ctx: ReferenceUsageContext?): Element? {
        if (ctx == null) return null
        val referenceUsage = registry.registerReferenceUsage(ctx)

        visitRefPrefix(ctx.refPrefix(), referenceUsage)
        visitUsage(ctx.usage(), referenceUsage)
        return referenceUsage
    }

    private fun visitVariantReference(ctx: VariantReferenceContext?): Element? {
        if (ctx == null) return null
        val referenceUsage = registry.registerReferenceUsage(ctx)

        ParseUtil.addRelationship(
            referenceUsage,
            visitOwnedReferenceSubsetting(ctx.ownedReferenceSubsetting()) as Relationship
        )
        ctx.featureSpecialization().forEach { featureSpecializationCtx ->
            visitFeatureSpecialization(featureSpecializationCtx, referenceUsage)
        }
        visitUsageBody(ctx.usageBody(), referenceUsage)
        return referenceUsage
    }

    private fun visitNonOccurrenceUsageElement(ctx: NonOccurrenceUsageElementContext?): Element? {
        if (ctx == null) return null
        return when {
            ctx.defaultReferenceUsage() != null -> visitDefaultReferenceUsage(ctx.defaultReferenceUsage())
            ctx.referenceUsage() != null -> visitReferenceUsage(ctx.referenceUsage())
            ctx.attributeUsage() != null -> visitAttributeUsage(ctx.attributeUsage())
            ctx.enumerationUsage() != null -> visitEnumerationUsage(ctx.enumerationUsage())
            ctx.bindingConnectorAsUsage() != null -> visitBindingConnectorAsUsage(ctx.bindingConnectorAsUsage())
            ctx.successionAsUsage() != null -> visitSuccessionAsUsage(ctx.successionAsUsage())
            ctx.extendedUsage() != null -> visitExtendedUsage(ctx.extendedUsage())
            else -> throw ParsingException("NonOccurrenceUsageElement", ctx, registry.file.name)
        }
    }

    private fun visitOccurrenceUsageElement(ctx: OccurrenceUsageElementContext?): Element? {
        if (ctx == null) return null
        return when {
            ctx.structureUsageElement() != null -> visitStructureUsageElement(ctx.structureUsageElement())
            ctx.behaviorUsageElement() != null -> visitBehaviorUsageElement(ctx.behaviorUsageElement())
            else -> throw ParsingException("OccurrenceUsageElement", ctx, registry.file.name)
        }
    }

    private fun visitStructureUsageElement(ctx: StructureUsageElementContext?): Element? {
        if (ctx == null) return null
        when {
            ctx.occurrenceUsage() != null -> return visitOccurrenceUsage(ctx.occurrenceUsage())
            ctx.individualUsage() != null -> return visitIndividualUsage(ctx.individualUsage())
            ctx.portionUsage() != null -> return visitPortionUsage(ctx.portionUsage())
            ctx.eventOccurrenceUsage() != null -> return visitEventOccurrenceUsage(ctx.eventOccurrenceUsage())
            ctx.itemUsage() != null -> return visitItemUsage(ctx.itemUsage())
            ctx.partUsage() != null -> return visitPartUsage(ctx.partUsage())
            ctx.viewUsage() != null -> return visitViewUsage(ctx.viewUsage())
            ctx.renderingUsage() != null -> return visitRenderingUsage(ctx.renderingUsage())
            ctx.portUsage() != null -> return visitPortUsage(ctx.portUsage())
            ctx.connectionUsage() != null -> return visitConnectionUsage(ctx.connectionUsage())
            ctx.interfaceUsage() != null -> return visitInterfaceUsage(ctx.interfaceUsage())
            ctx.allocationUsage() != null -> return visitAllocationUsage(ctx.allocationUsage())
            ctx.message() != null -> return visitMessage(ctx.message())
            ctx.flowConnectionUsage() != null -> return visitFlowConnectionUsage(ctx.flowConnectionUsage())
            ctx.successionFlowConnectionUsage() != null -> return visitSuccessionFlowConnectionUsage(ctx.successionFlowConnectionUsage())
            else -> throw ParsingException("StructureUsageElement", ctx, registry.file.name)
        }
    }

    private fun visitBehaviorUsageElement(ctx: BehaviorUsageElementContext?): Element? {
        if (ctx == null) return null
        when {
            ctx.actionUsage() != null -> return visitActionUsage(ctx.actionUsage())
            ctx.calculationUsage() != null -> return visitCalculationUsage(ctx.calculationUsage())
            ctx.stateUsage() != null -> return visitStateUsage(ctx.stateUsage())
            ctx.constraintUsage() != null -> return visitConstraintUsage(ctx.constraintUsage())
            ctx.requirementUsage() != null -> return visitRequirementUsage(ctx.requirementUsage())
            ctx.concernUsage() != null -> return visitConcernUsage(ctx.concernUsage())
            ctx.caseUsage() != null -> return visitCaseUsage(ctx.caseUsage())
            ctx.analysisCaseUsage() != null -> return visitAnalysisCaseUsage(ctx.analysisCaseUsage())
            ctx.verificationCaseUsage() != null -> return visitVerificationCaseUsage(ctx.verificationCaseUsage())
            ctx.useCaseUsage() != null -> return visitUseCaseUsage(ctx.useCaseUsage())
            ctx.viewpointUsage() != null -> return visitViewpointUsage(ctx.viewpointUsage())
            ctx.performActionUsage() != null -> return visitPerformActionUsage(ctx.performActionUsage())
            ctx.exhibitStateUsage() != null -> return visitExhibitStateUsage(ctx.exhibitStateUsage())
            ctx.includeUseCaseUsage() != null -> return visitIncludeUseCaseUsage(ctx.includeUseCaseUsage())
            ctx.assertConstraintUsage() != null -> return visitAssertConstraintUsage(ctx.assertConstraintUsage())
            ctx.satisfyRequirementUsage() != null -> return visitSatisfyRequirementUsage(ctx.satisfyRequirementUsage())
            else -> throw ParsingException("BehaviorUsageElement", ctx, registry.file.name)
        }
    }

    private fun visitVariantUsageElement(ctx: VariantUsageElementContext?): Element? {
        if (ctx == null) return null
        return when {
            ctx.variantReference() != null -> visitVariantReference(ctx.variantReference())
            ctx.referenceUsage() != null -> visitReferenceUsage(ctx.referenceUsage())
            ctx.attributeUsage() != null -> visitAttributeUsage(ctx.attributeUsage())
            ctx.bindingConnectorAsUsage() != null -> visitBindingConnectorAsUsage(ctx.bindingConnectorAsUsage())
            ctx.successionAsUsage() != null -> visitSuccessionAsUsage(ctx.successionAsUsage())
            ctx.occurrenceUsage() != null -> visitOccurrenceUsage(ctx.occurrenceUsage())
            ctx.individualUsage() != null -> visitIndividualUsage(ctx.individualUsage())
            ctx.portionUsage() != null -> visitPortionUsage(ctx.portionUsage())
            ctx.eventOccurrenceUsage() != null -> visitEventOccurrenceUsage(ctx.eventOccurrenceUsage())
            ctx.itemUsage() != null -> visitItemUsage(ctx.itemUsage())
            ctx.partUsage() != null -> visitPartUsage(ctx.partUsage())
            ctx.viewUsage() != null -> visitViewUsage(ctx.viewUsage())
            ctx.renderingUsage() != null -> visitRenderingUsage(ctx.renderingUsage())
            ctx.portUsage() != null -> visitPortUsage(ctx.portUsage())
            ctx.connectionUsage() != null -> visitConnectionUsage(ctx.connectionUsage())
            ctx.interfaceUsage() != null -> visitInterfaceUsage(ctx.interfaceUsage())
            ctx.allocationUsage() != null -> visitAllocationUsage(ctx.allocationUsage())
            ctx.message() != null -> visitMessage(ctx.message())
            ctx.flowConnectionUsage() != null -> visitFlowConnectionUsage(ctx.flowConnectionUsage())
            ctx.successionAsUsage() != null -> visitSuccessionAsUsage(ctx.successionAsUsage())
            ctx.behaviorUsageElement() != null -> visitBehaviorUsageElement(ctx.behaviorUsageElement())
            else -> throw ParsingException("VariantUsageElement", ctx, registry.file.name)
        }
    }

    private fun visitExtendedDefinition(ctx: ExtendedDefinitionContext?): Element? {
        if (ctx == null) return null
        val definition = registry.registerDefinition(ctx)
        visitBasicDefinitionPrefix(ctx.basicDefinitionPrefix(), definition)
        ctx.definitionExtensionKeyword().forEach { definitionExtensionKeywordContext ->
            visitDefinitionExtensionKeyword(definitionExtensionKeywordContext, definition)
        }
        visitDefinition(ctx.definition(), definition)
        return definition
    }

    private fun visitExtendedUsage(ctx: ExtendedUsageContext?): Element? {
        if (ctx == null) return null
        val usage = registry.registerUsage(ctx)
        visitBasicUsagePrefix(ctx.basicUsagePrefix(), usage)
        ctx.usageExtensionKeyword().forEach { usageExtensionKeywordContext ->
            visitUsageExtensionKeyword(usageExtensionKeywordContext, usage)
        }
        visitUsage(ctx.usage(), usage)
        return usage
    }

    private fun visitAttributeDefinition(ctx: AttributeDefinitionContext?): Element? {
        if (ctx == null) return null

        val attributeDefinition: AttributeDefinition = registry.registerAttributeDefinition(ctx)

        visitDefinitionPrefix(ctx.definitionPrefix(), attributeDefinition)
        visitDefinition(ctx.definition(), attributeDefinition)
        return attributeDefinition
    }

    private fun visitAttributeUsage(ctx: AttributeUsageContext?): Element? {
        if (ctx == null) return null

        val attributeUsage: AttributeUsage = registry.registerAttributeUsage(ctx)
        visitUsagePrefix(ctx.usagePrefix(), attributeUsage)
        visitUsage(ctx.usage(), attributeUsage)
        return attributeUsage
    }

    private fun visitEnumerationDefinition(ctx: EnumerationDefinitionContext?): Element? {
        if (ctx == null) return null
        val enumerationDefinition = registry.registerEnumerationDefinition(ctx)
        ctx.definitionExtensionKeyword().forEach { definitionExtensionKeywordCtx ->
            visitDefinitionExtensionKeyword(definitionExtensionKeywordCtx, enumerationDefinition)
        }
        visitDefinitionDeclaration(ctx.definitionDeclaration(), enumerationDefinition)
        visitEnumerationBody(ctx.enumerationBody(), enumerationDefinition)
        return enumerationDefinition
    }

    private fun visitEnumerationBody(
        ctx: EnumerationBodyContext?,
        enumerationDefinition: EnumerationDefinition
    ) {
        if (ctx == null) return

        registry.enterNamespace(enumerationDefinition)
        ctx.annotatingMember().forEach { annotatingMemberContext ->
            visitAnnotatingMember(annotatingMemberContext)?.let {
                ParseUtil.addRelationship(
                    enumerationDefinition,
                    it as Relationship
                )
            }
        }
        ctx.enumerationUsageMember().forEach { enumerationUsageMemberCtx ->
            visitEnumerationUsageMember(enumerationUsageMemberCtx)?.let {
                ParseUtil.addRelationship(
                    enumerationDefinition,
                    it as Relationship
                )
            }
        }
        registry.exitNamespace(ctx)
    }

    private fun visitEnumerationUsageMember(ctx: EnumerationUsageMemberContext?): Element? {
        if (ctx == null) return null
        val variantMembership = registry.registerVariantMembership(ctx)
        visitMemberPrefix(ctx.memberPrefix(), variantMembership)
        visitEnumeratedValue(ctx.enumeratedValue())?.let { ParseUtil.addRelatedElement(variantMembership, it) }
        return variantMembership
    }

    private fun visitEnumeratedValue(ctx: EnumeratedValueContext?): Element? {
        if (ctx == null) return null
        val enumerationUsage = registry.registerEnumerationUsage(ctx)
        ctx.usageExtensionKeyword().forEach { usageExtensionKeywordContext ->
            visitUsageExtensionKeyword(usageExtensionKeywordContext, enumerationUsage)
        }
        visitUsage(ctx.usage(), enumerationUsage)
        return enumerationUsage
    }

    private fun visitEnumerationUsage(ctx: EnumerationUsageContext?): Element? {
        if (ctx == null) return null
        val enumerationUsage = registry.registerEnumerationUsage(ctx)
        visitUsagePrefix(ctx.usagePrefix(), enumerationUsage)
        visitUsage(ctx.usage(), enumerationUsage)
        return enumerationUsage
    }

    private fun visitOccurrenceDefinitionPrefix(
        ctx: OccurrenceDefinitionPrefixContext?,
        occurrenceDefinition: OccurrenceDefinition
    ) {
        if (ctx == null) return
        visitBasicDefinitionPrefix(ctx.basicDefinitionPrefix(), occurrenceDefinition)
        if (ctx.isIndividual != null) occurrenceDefinition.isIndividual = true
        //TODO visit lifeClassMembership
        ctx.definitionExtensionKeyword().forEach { definitionExtensionKeywordCtx ->
            visitDefinitionExtensionKeyword(definitionExtensionKeywordCtx, occurrenceDefinition)
        }
    }

    private fun visitOccurrenceDefinition(ctx: OccurrenceDefinitionContext?): Element? {
        if (ctx == null) return null
        val occurrenceDefinition = registry.registerOccurrenceDefinition(ctx)
        visitOccurrenceDefinitionPrefix(ctx.occurrenceDefinitionPrefix(), occurrenceDefinition)
        visitDefinition(ctx.definition(), occurrenceDefinition)
        return occurrenceDefinition
    }

    private fun visitIndividualDefinition(ctx: IndividualDefinitionContext?): Element? {
        if (ctx == null) return null
        val occurrenceDefinition: OccurrenceDefinition = registry.registerOccurrenceDefinition(ctx)

        visitBasicDefinitionPrefix(ctx.basicDefinitionPrefix(), occurrenceDefinition)
        if (ctx.isIndividual != null) occurrenceDefinition.isIndividual = true
        ctx.definitionExtensionKeyword().forEach { definitionExtensionKeywordCtx ->
            visitDefinitionExtensionKeyword(definitionExtensionKeywordCtx, occurrenceDefinition)
        }
        visitDefinition(ctx.definition(), occurrenceDefinition)
        //TODO SysmlParseUtil.addRelationship(occurrenceDefinition, visitLifeClassMembership())
        return occurrenceDefinition
    }

    private fun visitLifeClassMembership(ctx: LifeClassMembershipContext?): Element? {
        TODO()
    }

    private fun visitLifeClass(ctx: LifeClassContext?): Element? {
        TODO()
    }

    private fun visitOccurrenceUsagePrefix(
        ctx: OccurrenceUsagePrefixContext?,
        occurrenceUsage: OccurrenceUsage
    ) {
        if (ctx == null) return
        visitBasicUsagePrefix(ctx.basicUsagePrefix(), occurrenceUsage)
        if (ctx.isIndividual != null) occurrenceUsage.isIndividual = true
        if (ctx.kind != null) occurrenceUsage.portionKind = SysMLV2ParseUtil.portionKindFromStr(ctx.kind.text)
        ctx.usageExtensionKeyword().forEach { usageExtensionKeywordCtx ->
            visitUsageExtensionKeyword(usageExtensionKeywordCtx, occurrenceUsage)
        }
    }

    private fun visitOccurrenceUsage(ctx: OccurrenceUsageContext?): Element? {
        if (ctx == null) return null
        val occurrenceUsage = registry.registerOccurrenceUsage(ctx)

        visitOccurrenceUsagePrefix(ctx.occurrenceUsagePrefix(), occurrenceUsage)
        visitUsage(ctx.usage(), occurrenceUsage)

        return occurrenceUsage
    }

    private fun visitIndividualUsage(ctx: IndividualUsageContext?): Element? {
        if (ctx == null) return null
        val occurrenceUsage = registry.registerOccurrenceUsage(ctx)

        visitBasicUsagePrefix(ctx.basicUsagePrefix(), occurrenceUsage)
        occurrenceUsage.isIndividual = true
        ctx.usageExtensionKeyword().forEach { usageExtensionKeywordCtx ->
            visitUsageExtensionKeyword(usageExtensionKeywordCtx, occurrenceUsage)
        }
        visitUsage(ctx.usage(), occurrenceUsage)

        return occurrenceUsage
    }

    private fun visitPortionUsage(ctx: PortionUsageContext?): Element? {
        if (ctx == null) return null
        val occurrenceUsage = registry.registerOccurrenceUsage(ctx)

        visitBasicUsagePrefix(ctx.basicUsagePrefix(), occurrenceUsage)
        if (ctx.isIndividual != null) occurrenceUsage.isIndividual = true
        occurrenceUsage.portionKind = SysMLV2ParseUtil.portionKindFromStr(ctx.kind.text)
        ctx.usageExtensionKeyword().forEach { usageExtensionKeywordCtx ->
            visitUsageExtensionKeyword(usageExtensionKeywordCtx, occurrenceUsage)
        }
        visitUsage(ctx.usage(), occurrenceUsage)

        return occurrenceUsage
    }

    private fun visitEventOccurrenceUsage(ctx: EventOccurrenceUsageContext?): Element? {
        if (ctx == null) return null
        val occurrenceUsage = registry.registerOccurrenceUsage(ctx)

        visitOccurrenceUsagePrefix(ctx.occurrenceUsagePrefix(), occurrenceUsage)
        if (ctx.ownedReferenceSubsetting() != null) {
            ParseUtil.addRelationship(
                occurrenceUsage,
                visitOwnedReferenceSubsetting(ctx.ownedReferenceSubsetting()) as Relationship
            )
            if (ctx.featureSpecializationPart() != null) {
                visitFeatureSpecializationPart(ctx.featureSpecializationPart(), occurrenceUsage)
            }
        } else {
            if (ctx.usageDeclaration() != null) {
                visitUsageDeclaration(ctx.usageDeclaration(), occurrenceUsage)
            }
        }
        visitUsageCompletion(ctx.usageCompletion(), occurrenceUsage)

        return occurrenceUsage
    }

    private fun visitEmptySuccessionMember(ctx: EmptySuccessionMemberContext?): Element? {
        if (ctx == null) return null

        val featureMembership = registry.registerFeatureMembership(ctx)

        visitEmptySuccession(ctx.emptySuccession())?.let { ParseUtil.addRelatedElement(featureMembership, it) }

        return featureMembership
    }

    private fun visitEmptySuccession(ctx: EmptySuccessionContext?): Element? {
        if (ctx == null) return null

        val successionAsUsage = registry.registerSuccessionAsUsage(ctx)

        visitMultiplicitySourceEndMember(ctx.multiplicitySourceEndMember())?.let {
            successionAsUsage.ownedRelationship.add(
                it as Relationship
            )
        }
        visitEmptyTargetEndMember(ctx.emptyTargetEndMember())?.let {
            ParseUtil.addRelationship(
                successionAsUsage,
                it as Relationship
            )
        }

        return successionAsUsage
    }

    private fun visitMultiplicitySourceEndMember(ctx: MultiplicitySourceEndMemberContext?): Element? {
        if (ctx == null) return null

        val endFeatureMembership = registry.registerEndFeatureMembership(ctx)

        visitMultiplicitySourceEnd(ctx.multiplicitySourceEnd())?.let {
            ParseUtil.addRelatedElement(
                endFeatureMembership,
                it
            )
        }

        return endFeatureMembership
    }

    private fun visitMultiplicitySourceEnd(ctx: MultiplicitySourceEndContext?): Element? {
        if (ctx == null) return null

        val referenceUsage = registry.registerReferenceUsage(ctx)
        visitOwnedMultiplicity(ctx.ownedMultiplicity())?.let {
            ParseUtil.addRelationship(
                referenceUsage,
                it as Relationship
            )
        }

        return referenceUsage
    }

    private fun visitEmptyTargetEndMember(ctx: EmptyTargetEndMemberContext?): Element? {
        if (ctx == null) return null

        val endFeatureMembership = registry.registerEndFeatureMembership(ctx)

        visitEmptyTargetEnd(ctx.emptyTargetEnd())?.let { ParseUtil.addRelatedElement(endFeatureMembership, it) }

        return endFeatureMembership
    }

    private fun visitEmptyTargetEnd(ctx: EmptyTargetEndContext?): Element? {
        if (ctx == null) return null

        val referenceUsage = registry.registerReferenceUsage(ctx)

        return referenceUsage
    }

    private fun visitItemDefinition(ctx: ItemDefinitionContext?): Element? {
        if (ctx == null) return null
        val itemDefinition: ItemDefinition = registry.registerItemDefinition(ctx)

        visitOccurrenceDefinitionPrefix(ctx.occurrenceDefinitionPrefix(), itemDefinition)
        visitDefinition(ctx.definition(), itemDefinition)
        return itemDefinition
    }

    private fun visitItemUsage(ctx: ItemUsageContext?): Element? {
        if (ctx == null) return null
        val itemUsage = registry.registerItemUsage(ctx)

        visitOccurrenceUsagePrefix(ctx.occurrenceUsagePrefix(), itemUsage)
        visitUsage(ctx.usage(), itemUsage)
        return itemUsage
    }

    private fun visitPartDefinition(ctx: PartDefinitionContext?): Element? {
        if (ctx == null) return null

        val partDefinition: PartDefinition = registry.registerPartDefinition(ctx)

        visitOccurrenceDefinitionPrefix(ctx.occurrenceDefinitionPrefix(), partDefinition)
        visitDefinition(ctx.definition(), partDefinition)
        return partDefinition
    }

    private fun visitPartUsage(ctx: PartUsageContext?): Element? {
        if (ctx == null) return null
        val partUsage: PartUsage = registry.registerPartUsage(ctx)
        visitOccurrenceUsagePrefix(ctx.occurrenceUsagePrefix(), partUsage)
        visitUsage(ctx.usage(), partUsage)
        return partUsage
    }

    private fun visitPortDefinition(ctx: PortDefinitionContext?): Element? {
        if (ctx == null) return null
        val portDefinition = registry.registerPortDefinition(ctx)
        visitDefinitionPrefix(ctx.definitionPrefix(), portDefinition)
        visitDefinition(ctx.definition(), portDefinition)
        visitConjugatedPortDefinitionMember(ctx.conjugatedPortDefinitionMember(), portDefinition)?.let {
            portDefinition.ownedRelationship.add(
                it as Relationship
            )
        }
        return portDefinition
    }

    private fun visitConjugatedPortDefinitionMember(
        ctx: ConjugatedPortDefinitionMemberContext?,
        portDefinition: PortDefinition
    ): Element? {
        if (ctx == null) return null
        val owningMembership = registry.registerOwningMembership(ctx)
        ParseUtil.addRelatedElement(
            owningMembership,
            visitConjugatedPortDefinition(ctx.conjugatedPortDefinition(), portDefinition) as Element
        )
        return owningMembership
    }

    private fun visitConjugatedPortDefinition(
        ctx: ConjugatedPortDefinitionContext?,
        portDefinition: PortDefinition
    ): Element? {
        if (ctx == null) return null

        val conjugatedPortDefinition: ConjugatedPortDefinition = registry.registerConjugatedPortDefinition(ctx)
        // TODO: should be processed through effectiveName().
        conjugatedPortDefinition.declaredName = '~' + portDefinition.declaredName.toString()
        ParseUtil.addRelationship(conjugatedPortDefinition, visitPortConjugation(ctx.portConjugation()) as Relationship)
        return conjugatedPortDefinition
    }

    private fun visitPortConjugation(ctx: PortConjugationContext?): Element? {
        //{SysML::PortConjugation}
        if (ctx == null) return null
        val portConjugation = registry.registerPortConjugation(ctx)
        return portConjugation
    }

    private fun visitConjugatedPortTyping(ctx: ConjugatedPortTypingContext?): Element? {
        if (ctx == null) return null
        val conjugatedPortTyping = registry.registerConjugatedPortTyping(ctx)
        registry.addReferenceAssignment(
            ReferenceAssignment(
                registry.getDecl(conjugatedPortTyping)!!,
                "conjugatedPortDefinition",
                ctx.conjugatedQualifiedName().text,
                ConjugatedPortDefinition::class
            ), ctx
        )
        return conjugatedPortTyping
    }

    private fun visitConjugatedQualifiedName(ctx: ConjugatedQualifiedNameContext?): Element? {
        TODO()
    }

    private fun visitPortUsageKeyword(ctx: PortUsageKeywordContext?): Element? {
        TODO()
    }

    private fun visitPortUsage(ctx: PortUsageContext?): Element? {
        if (ctx == null) return null
        val portUsage = registry.registerPortUsage(ctx)
        visitOccurrenceUsagePrefix(ctx.occurrenceUsagePrefix(), portUsage)
        visitUsage(ctx.usage(), portUsage)
        return portUsage
    }

    private fun visitConnectorEndMember(ctx: ConnectorEndMemberContext?): Element? {
        if (ctx == null) return null

        val endFeatureMembership = registry.registerEndFeatureMembership(ctx)

        visitConnectorEnd(ctx.connectorEnd())?.let { ParseUtil.addRelatedElement(endFeatureMembership, it) }

        return endFeatureMembership
    }

    private fun visitConnectorEnd(ctx: ConnectorEndContext?): Element? {
        if (ctx == null) return null

        val referenceUsage = registry.registerReferenceUsage(ctx)

        if (ctx.referencesKeyword() != null)
            referenceUsage.declaredName = ctx.name().text
        visitOwnedReferenceSubsetting(ctx.ownedReferenceSubsetting())?.let {
            ParseUtil.addRelationship(
                referenceUsage,
                it as Relationship
            )
        }
        if (ctx.ownedMultiplicity() != null)
            ParseUtil.addRelationship(referenceUsage, visitOwnedMultiplicity(ctx.ownedMultiplicity()) as Relationship)

        return referenceUsage
    }

    private fun visitBindingConnectorAsUsage(ctx: BindingConnectorAsUsageContext?): Element? {
        if (ctx == null) return null

        val bindingConnectorAsUsage = registry.registerBindingConnectorAsUsage(ctx)

        visitUsagePrefix(ctx.usagePrefix(), bindingConnectorAsUsage)
        if (ctx.bindingKeyword() != null) {
            visitUsageDeclaration(ctx.usageDeclaration(), bindingConnectorAsUsage)
        }
        visitConnectorEndMember(ctx.connectorEndMember()[0])?.let {
            ParseUtil.addRelationship(
                bindingConnectorAsUsage,
                it as Relationship
            )
        }
        visitConnectorEndMember(ctx.connectorEndMember()[1])?.let {
            ParseUtil.addRelationship(
                bindingConnectorAsUsage,
                it as Relationship
            )
        }
        visitUsageBody(ctx.usageBody(), bindingConnectorAsUsage)

        return bindingConnectorAsUsage
    }

    private fun visitSuccessionAsUsage(ctx: SuccessionAsUsageContext?): Element? {
        if (ctx == null) return null

        val successionAsUsage = registry.registerSuccessionAsUsage(ctx)

        visitUsagePrefix(ctx.usagePrefix(), successionAsUsage)
        if (ctx.successionKeyword() != null) {
            visitUsageDeclaration(ctx.usageDeclaration(), successionAsUsage)
        }
        visitConnectorEndMember(ctx.connectorEndMember()[0])?.let {
            ParseUtil.addRelationship(
                successionAsUsage,
                it as Relationship
            )
        }
        visitConnectorEndMember(ctx.connectorEndMember()[1])?.let {
            ParseUtil.addRelationship(
                successionAsUsage,
                it as Relationship
            )
        }
        visitUsageBody(ctx.usageBody(), successionAsUsage)

        return successionAsUsage
    }

    private fun visitConnectionDefinition(ctx: ConnectionDefinitionContext?): Element? {
        if (ctx == null) return null
        val connectionDefinition: ConnectionDefinition = registry.registerConnectionDefinition(ctx)

        visitOccurrenceDefinitionPrefix(ctx.occurrenceDefinitionPrefix(), connectionDefinition)
        visitDefinition(ctx.definition(), connectionDefinition)
        return connectionDefinition
    }

    private fun visitConnectionUsage(ctx: ConnectionUsageContext?): Element? {
        if (ctx == null) return null

        val connectionUsage = registry.registerConnectionUsage(ctx)

        visitOccurrenceUsagePrefix(ctx.occurrenceUsagePrefix(), connectionUsage)
        if (ctx.connectionUsageKeyword() != null) {
            visitUsageDeclaration(ctx.usageDeclaration(), connectionUsage)
            visitValuePart(ctx.valuePart(), connectionUsage)
            visitConnectorPart(ctx.connectorPart(), connectionUsage)
        } else if (ctx.connectorKeyword() != null) {
            visitConnectorPart(ctx.connectorPart(), connectionUsage)
        }
        visitUsageBody(ctx.usageBody(), connectionUsage)

        return connectionUsage
    }

    private fun visitConnectorPart(ctx: ConnectorPartContext?, connectionUsage: ConnectionUsage) {
        if (ctx == null) return

        if (ctx.binaryConnectorPart() != null) {
            visitBinaryConnectorPart(ctx.binaryConnectorPart(), connectionUsage)
        } else {
            visitNaryConnectorPart(ctx.naryConnectorPart(), connectionUsage)
        }
    }

    private fun visitBinaryConnectorPart(ctx: BinaryConnectorPartContext?, connector: Connector) {
        if (ctx == null) return

        visitConnectorEndMember(ctx.connectorEndMember()[0])?.let {
            ParseUtil.addRelationship(
                connector,
                it as Relationship
            )
        }
        visitConnectorEndMember(ctx.connectorEndMember()[1])?.let {
            ParseUtil.addRelationship(
                connector,
                it as Relationship
            )
        }
    }

    private fun visitNaryConnectorPart(ctx: NaryConnectorPartContext?, connector: Connector) {
        if (ctx == null) return

        registry.enterNamespace(connector)
        ctx.connectorEndMember()?.forEach { connectorEndMemberContext ->
            visitConnectorEndMember(connectorEndMemberContext)?.let {
                ParseUtil.addRelationship(
                    connector,
                    it as Relationship
                )
            }
        }
        registry.exitNamespace(ctx)
    }

    private fun visitEmptySourceEndMember(ctx: EmptySourceEndMemberContext?): Element? {
        if (ctx == null) return null

        val endFeatureMembership = registry.registerEndFeatureMembership(ctx)

        visitEmptySourceEnd(ctx.emptySourceEnd())?.let { ParseUtil.addRelatedElement(endFeatureMembership, it) }

        return endFeatureMembership
    }

    private fun visitEmptySourceEnd(ctx: EmptySourceEndContext?): Element? {
        if (ctx == null) return null

        val referenceUsage = registry.registerReferenceUsage(ctx)

        return referenceUsage
    }

    private fun visitFlowConnectionDefinition(ctx: FlowConnectionDefinitionContext?): Element? {
        if (ctx == null) return null
        val flowConnectionDefinition: FlowConnectionDefinition = registry.registerFlowConnectionDefinition(ctx)

        visitOccurrenceDefinitionPrefix(ctx.occurrenceDefinitionPrefix(), flowConnectionDefinition)
        visitDefinition(ctx.definition(), flowConnectionDefinition)

        return flowConnectionDefinition
    }

    private fun visitMessage(ctx: MessageContext?): Element? {
        if (ctx == null) return null

        val flowConnectionUsage = registry.registerFlowConnectionUsage(ctx)

        visitOccurrenceUsagePrefix(ctx.occurrenceUsagePrefix(), flowConnectionUsage)
        visitMessageDeclaration(ctx.messageDeclaration(), flowConnectionUsage)
        visitDefinitionBody(ctx.definitionBody(), flowConnectionUsage)

        return flowConnectionUsage
    }

    private fun visitMessageDeclaration(
        ctx: MessageDeclarationContext?,
        flowConnectionUsage: FlowConnectionUsage
    ) {
        if (ctx == null) return

        visitUsageDeclaration(ctx.usageDeclaration(), flowConnectionUsage)
        visitValuePart(ctx.valuePart(), flowConnectionUsage)
        visitItemFeatureMember(ctx.itemFeatureMember())?.let {
            ParseUtil.addRelationship(
                flowConnectionUsage,
                it as Relationship
            )
        }
        ctx.messageEventMember()?.forEach { messageEventMemberContext ->
            visitMessageEventMember(messageEventMemberContext)?.let {
                ParseUtil.addRelationship(
                    flowConnectionUsage,
                    it as Relationship
                )
            }
        }
    }

    private fun visitMessageEventMember(ctx: MessageEventMemberContext?): Element? {
        if (ctx == null) return null

        val parameterMembership = registry.registerParameterMembership(ctx)

        visitMessageEvent(ctx.messageEvent())?.let { ParseUtil.addRelatedElement(parameterMembership, it) }

        return parameterMembership
    }

    private fun visitMessageEvent(ctx: MessageEventContext?): Element? {
        if (ctx == null) return null

        val eventOccurrenceUsage = registry.registerEventOccurrenceUsage(ctx)

        visitOwnedReferenceSubsetting(ctx.ownedReferenceSubsetting())?.let {
            ParseUtil.addRelationship(eventOccurrenceUsage, it as Relationship)
        }

        return eventOccurrenceUsage
    }

    private fun visitFlowConnectionUsage(ctx: FlowConnectionUsageContext?): Element? {
        if (ctx == null) return null

        val flowConnectionUsage = registry.registerFlowConnectionUsage(ctx)

        visitOccurrenceUsagePrefix(ctx.occurrenceUsagePrefix(), flowConnectionUsage)
        visitFlowConnectionDeclaration(ctx.flowConnectionDeclaration(), flowConnectionUsage)
        visitDefinitionBody(ctx.definitionBody(), flowConnectionUsage)

        return flowConnectionUsage
    }

    private fun visitSuccessionFlowConnectionUsage(ctx: SuccessionFlowConnectionUsageContext?): Element? {
        if (ctx == null) return null

        val successionFlowConnectionUsage = registry.registerSuccessionFlowConnectionUsage(ctx)

        visitOccurrenceUsagePrefix(ctx.occurrenceUsagePrefix(), successionFlowConnectionUsage)
        visitFlowConnectionDeclaration(ctx.flowConnectionDeclaration(), successionFlowConnectionUsage)
        visitDefinitionBody(ctx.definitionBody(), successionFlowConnectionUsage)

        return successionFlowConnectionUsage
    }

    private fun visitFlowConnectionDeclaration(
        ctx: FlowConnectionDeclarationContext?,
        flowConnectionUsage: FlowConnectionUsage
    ) {
        if (ctx == null) return

        visitUsageDeclaration(ctx.usageDeclaration(), flowConnectionUsage)
        visitValuePart(ctx.valuePart(), flowConnectionUsage)
        if (ctx.OF() != null) {
            visitItemFeatureMember(ctx.itemFeatureMember())?.let {
                ParseUtil.addRelationship(
                    flowConnectionUsage,
                    it as Relationship
                )
            }
        }
        ctx.flowEndMember()?.forEach { flowEndMemberContext ->
            visitFlowEndMember(flowEndMemberContext)?.let {
                ParseUtil.addRelationship(
                    flowConnectionUsage,
                    it as Relationship
                )
            }
        }
    }

    private fun visitItemFeatureMember(ctx: ItemFeatureMemberContext?): Element? {
        if (ctx == null) return null

        val featureMembership = registry.registerFeatureMembership(ctx)

        visitItemFeature(ctx.itemFeature())?.let { ParseUtil.addRelatedElement(featureMembership, it) }

        return featureMembership
    }

    private fun visitItemFeature(ctx: ItemFeatureContext?): Element? {
        if (ctx == null) return null

        val itemFeature = registry.registerItemFeature(ctx)
        visitPayloadFeature(ctx.payloadFeature(), itemFeature)

        return itemFeature
    }

    private fun visitPayloadFeature(ctx: PayloadFeatureContext?, feature: Feature) {
        if (ctx == null) return

        when {
            ctx.payloadFeatureSpecializationPart() != null -> {
                visitIdentification(ctx.identification(), feature)
                visitPayloadFeatureSpecializationPart(ctx.payloadFeatureSpecializationPart(), feature)
                visitValuePart(ctx.valuePart(), feature)
            }

            (ctx.valuePart() != null) and (ctx.payloadFeatureSpecializationPart() == null) -> {
                visitIdentification(ctx.identification(), feature)
                visitValuePart(ctx.valuePart(), feature)
            }
        }
        visitOwnedFeatureTyping(ctx.ownedFeatureTyping())?.let {
            ParseUtil.addRelationship(
                feature,
                it as Relationship
            )
        }
        visitOwnedMultiplicity(ctx.ownedMultiplicity())?.let { ParseUtil.addRelationship(feature, it as Relationship) }
    }

    private fun visitPayloadFeatureSpecializationPart(
        ctx: PayloadFeatureSpecializationPartContext?,
        feature: Feature
    ) {
        if (ctx == null) return
        ctx.featureSpecialization().forEach { featureSpecializationContext ->
            visitFeatureSpecialization(featureSpecializationContext, feature)
        }
        if (ctx.multiplicityPart() != null) visitMultiplicityPart(ctx.multiplicityPart(), feature)
    }

    private fun visitFlowEndMember(ctx: FlowEndMemberContext?): Element? {
        if (ctx == null) return null

        val endFeatureMembership = registry.registerEndFeatureMembership(ctx)

        visitFlowEnd(ctx.flowEnd())?.let { ParseUtil.addRelatedElement(endFeatureMembership, it) }

        return endFeatureMembership
    }

    private fun visitFlowEnd(ctx: FlowEndContext?): Element? {
        if (ctx == null) return null

        val itemFlowEnd = registry.registerItemFlowEnd(ctx)

        visitFlowEndSubsetting(ctx.flowEndSubsetting())?.let {
            ParseUtil.addRelationship(
                itemFlowEnd,
                it as Relationship
            )
        }
        visitFlowFeatureMember(
            ctx.flowFeatureMember(),
            ctx.flowEndSubsetting().qualifiedName()
        )?.let { ParseUtil.addRelationship(itemFlowEnd, it as Relationship) }

        return itemFlowEnd
    }

    private fun visitFlowEndSubsetting(ctx: FlowEndSubsettingContext?): Element? {
        if (ctx == null) return null

        val referenceSubsetting = registry.registerReferenceSubsetting(ctx)

        if (ctx.qualifiedName() != null) {
            registry.addReferenceAssignment(
                ReferenceSubsettingAssignment(
                    registry.getDecl(referenceSubsetting)!!,
                    referencedFeatureName = ctx.qualifiedName().text
                ), ctx
            )
        } else {
            visitFeatureChainPrefix(ctx.featureChainPrefix())?.let {
                ParseUtil.addRelatedElement(referenceSubsetting, it)
                referenceSubsetting.referencedFeature = it as Feature
            }
        }

        return referenceSubsetting
    }

    private fun visitFeatureChainPrefix(ctx: FeatureChainPrefixContext?): Element? {
        if (ctx == null) return null

        val feature = registry.registerFeature(ctx)

        ctx.ownedFeatureChaining()?.forEach { ownedFeatureChainingContext ->
            visitOwnedFeatureChaining(ownedFeatureChainingContext)?.let {
                ParseUtil.addRelationship(
                    feature,
                    it as Relationship
                )
            }
        }

        return feature
    }

    private fun visitFlowFeatureMember(ctx: FlowFeatureMemberContext?, targetCtx: ParserRuleContext? = null): Element? {
        if (ctx == null) return null

        val featureMembership = registry.registerFeatureMembership(ctx)

        visitFlowFeature(ctx.flowFeature(), targetCtx)?.let { ParseUtil.addRelatedElement(featureMembership, it) }

        return featureMembership
    }

    private fun visitFlowFeature(ctx: FlowFeatureContext?, targetCtx: ParserRuleContext? = null): Element? {
        if (ctx == null) return null

        val referenceUsage = registry.registerReferenceUsage(ctx)

        visitFlowRedefinition(ctx.flowRedefinition(), targetCtx)?.let {
            ParseUtil.addRelationship(
                referenceUsage,
                it as Relationship
            )
        }

        return referenceUsage
    }

    private fun visitFlowRedefinition(ctx: FlowRedefinitionContext?, targetCtx: ParserRuleContext? = null): Element? {
        if (ctx == null) return null

        val redefinition = registry.registerRedefinition(ctx)

        if (ctx.qualifiedName() != null) {
            registry.addReferenceAssignment(
                RedefineAssignment(
                    registry.getDecl(redefinition)!!,
                    redefinedFeatureName = ctx.qualifiedName().text,
                    targetScopeName = targetCtx?.text?.removeSuffix(".")
                ), ctx
            )
        }

        return redefinition
    }

    private fun visitInterfaceDefinition(ctx: InterfaceDefinitionContext?): Element? {
        if (ctx == null) return null

        val interfaceDefinition = registry.registerInterfaceDefinition(ctx)

        visitOccurrenceDefinitionPrefix(ctx.occurrenceDefinitionPrefix(), interfaceDefinition)
        visitDefinitionDeclaration(ctx.definitionDeclaration(), interfaceDefinition)
        visitInterfaceBody(ctx.interfaceBody(), interfaceDefinition)

        return interfaceDefinition
    }

    private fun visitInterfaceBody(ctx: InterfaceBodyContext?, type: Type) {
        if (ctx == null) return
        if (ctx.SEMI() != null) return

        registry.enterNamespace(type)
        ctx.interfaceBodyItem()?.forEach { interfaceBodyItemContext ->
            visitInterfaceBodyItem(interfaceBodyItemContext, type)
        }
        registry.exitNamespace(ctx)
    }

    private fun visitInterfaceBodyItem(ctx: InterfaceBodyItemContext?, type: Type) {
        if (ctx == null) return

        when {
            ctx.definitionMember() != null -> visitDefinitionMember(ctx.definitionMember())?.let {
                type.ownedRelationship.add(
                    it as Relationship
                )
            }

            ctx.variantUsageMember() != null -> visitVariantUsageMember(ctx.variantUsageMember())?.let {
                type.ownedRelationship.add(
                    it as Relationship
                )
            }

            ctx.interfaceNonOccurrenceUsageMember() != null -> visitInterfaceNonOccurrenceUsageMember(ctx.interfaceNonOccurrenceUsageMember())?.let {
                type.ownedRelationship.add(
                    it as Relationship
                )
            }

            ctx.interfaceOccurrenceUsageMember() != null -> {
                visitEmptySuccessionMember(ctx.emptySuccessionMember())?.let {
                    ParseUtil.addRelationship(
                        type,
                        it as Relationship
                    )
                }
                visitInterfaceOccurrenceUsageMember(ctx.interfaceOccurrenceUsageMember())?.let {
                    type.ownedRelationship.add(
                        it as Relationship
                    )
                }
            }

            ctx.aliasMember() != null -> visitAliasMember(ctx.aliasMember())?.let {
                ParseUtil.addRelationship(
                    type,
                    it as Relationship
                )
            }

            ctx.importRule() != null -> visitImportRule(ctx.importRule())?.let {
                ParseUtil.addRelationship(
                    type,
                    it as Relationship
                )
            }
        }
    }

    private fun visitInterfaceNonOccurrenceUsageMember(ctx: InterfaceNonOccurrenceUsageMemberContext?): Element? {
        if (ctx == null) return null

        val featureMembership = registry.registerFeatureMembership(ctx)

        visitMemberPrefix(ctx.memberPrefix(), featureMembership)
        visitInterfaceNonOccurrenceUsageElement(ctx.interfaceNonOccurrenceUsageElement())?.let {
            featureMembership.ownedRelatedElement.add(
                it
            )
        }

        return featureMembership
    }

    private fun visitInterfaceNonOccurrenceUsageElement(ctx: InterfaceNonOccurrenceUsageElementContext?): Element? {
        if (ctx == null) return null

        return when {
            ctx.referenceUsage() != null -> visitReferenceUsage(ctx.referenceUsage())
            ctx.attributeUsage() != null -> visitAttributeUsage(ctx.attributeUsage())
            ctx.enumerationUsage() != null -> visitEnumerationUsage(ctx.enumerationUsage())
            ctx.bindingConnectorAsUsage() != null -> visitBindingConnectorAsUsage(ctx.bindingConnectorAsUsage())
            ctx.successionAsUsage() != null -> visitSuccessionAsUsage(ctx.successionAsUsage())
            else -> throw ParsingException("InterfaceNonOccurrenceUsageElement", ctx, registry.file.name)
        }
    }

    private fun visitInterfaceOccurrenceUsageMember(ctx: InterfaceOccurrenceUsageMemberContext?): Element? {
        if (ctx == null) return null

        val featureMembership = registry.registerFeatureMembership(ctx)

        visitMemberPrefix(ctx.memberPrefix(), featureMembership)
        visitInterfaceOccurrenceUsageElement(ctx.interfaceOccurrenceUsageElement())?.let {
            featureMembership.ownedRelatedElement.add(
                it
            )
        }

        return featureMembership
    }

    private fun visitInterfaceOccurrenceUsageElement(ctx: InterfaceOccurrenceUsageElementContext?): Element? {
        if (ctx == null) return null

        return when {
            ctx.defaultInterfaceEnd() != null -> visitDefaultInterfaceEnd(ctx.defaultInterfaceEnd())
            ctx.structureUsageElement() != null -> visitStructureUsageElement(ctx.structureUsageElement())
            ctx.behaviorUsageElement() != null -> visitBehaviorUsageElement(ctx.behaviorUsageElement())
            else -> throw ParsingException("InterfaceOccurrenceUsageElement", ctx, registry.file.name)
        }
    }

    private fun visitDefaultInterfaceEnd(ctx: DefaultInterfaceEndContext?): Element? {
        if (ctx == null) return null

        val portUsage = registry.registerPortUsage(ctx)

        if (ctx.featureDirection() != null) {
            portUsage.direction = SysMLV2ParseUtil.featureDirectionFromStr(ctx.featureDirection().text)
        }
        ctx.ABSTRACT()?.let { portUsage.isAbstract = true }
        ctx.VARIATION()?.let { portUsage.isVariation = true }
        ctx.END().let { portUsage.isEnd = true }
        visitUsage(ctx.usage(), portUsage)

        return portUsage
    }

    private fun visitInterfaceUsage(ctx: InterfaceUsageContext?): Element? {
        if (ctx == null) return null

        val interfaceUsage = registry.registerInterfaceUsage(ctx)

        visitOccurrenceUsagePrefix(ctx.occurrenceUsagePrefix(), interfaceUsage)
        visitInterfaceUsageDeclaration(ctx.interfaceUsageDeclaration(), interfaceUsage)
        visitInterfaceBody(ctx.interfaceBody(), interfaceUsage)

        return interfaceUsage
    }

    private fun visitInterfaceUsageDeclaration(
        ctx: InterfaceUsageDeclarationContext?,
        interfaceUsage: InterfaceUsage
    ) {
        if (ctx == null) return

        visitUsageDeclaration(ctx.usageDeclaration(), interfaceUsage)
        visitInterfacePart(ctx.interfacePart(), interfaceUsage)
    }

    private fun visitInterfacePart(ctx: InterfacePartContext?, interfaceUsage: InterfaceUsage) {
        if (ctx == null) return

        if (ctx.binaryInterfacePart() != null) {
            visitBinaryInterfacePart(ctx.binaryInterfacePart(), interfaceUsage)
        } else {
            visitNaryInterfacePart(ctx.naryInterfacePart(), interfaceUsage)
        }
    }

    private fun visitBinaryInterfacePart(ctx: BinaryInterfacePartContext?, interfaceUsage: InterfaceUsage) {
        if (ctx == null) return

        ctx.interfaceEndMember()?.forEach { interfaceEndMemberContext ->
            visitInterfaceEndMember(interfaceEndMemberContext)?.let {
                ParseUtil.addRelationship(
                    interfaceUsage,
                    it as Relationship
                )
            }
        }
    }

    private fun visitNaryInterfacePart(ctx: NaryInterfacePartContext?, interfaceUsage: InterfaceUsage) {
        if (ctx == null) return

        registry.enterNamespace(interfaceUsage)
        ctx.interfaceEndMember()?.forEach { interfaceEndMemberContext ->
            visitInterfaceEndMember(interfaceEndMemberContext)?.let {
                ParseUtil.addRelationship(
                    interfaceUsage,
                    it as Relationship
                )
            }
        }
        registry.exitNamespace(ctx)
    }

    private fun visitInterfaceEndMember(ctx: InterfaceEndMemberContext?): Element? {
        if (ctx == null) return null

        val endFeatureMembership = registry.registerEndFeatureMembership(ctx)

        visitInterfaceEnd(ctx.interfaceEnd())?.let { ParseUtil.addRelatedElement(endFeatureMembership, it) }

        return endFeatureMembership
    }

    private fun visitInterfaceEnd(ctx: InterfaceEndContext?): Element? {
        if (ctx == null) return null

        val portUsage = registry.registerPortUsage(ctx)

        if (ctx.referencesKeyword() != null) portUsage.declaredName = ctx.name().text
        visitOwnedReferenceSubsetting(ctx.ownedReferenceSubsetting())?.let {
            ParseUtil.addRelationship(
                portUsage,
                it as Relationship
            )
        }
        visitOwnedMultiplicity(ctx.ownedMultiplicity())?.let {
            ParseUtil.addRelationship(
                portUsage,
                it as Relationship
            )
        }

        return portUsage
    }

    private fun visitAllocationDefinition(ctx: AllocationDefinitionContext?): Element? {
        if (ctx == null) return null
        val allocationDefinition: AllocationDefinition = registry.registerAllocationDefinition(ctx)

        visitOccurrenceDefinitionPrefix(ctx.occurrenceDefinitionPrefix(), allocationDefinition)
        visitDefinition(ctx.definition(), allocationDefinition)
        return allocationDefinition
    }

    private fun visitAllocationUsage(ctx: AllocationUsageContext?): Element? {
        if (ctx == null) return null

        val allocationUsage = registry.registerAllocationUsage(ctx)

        visitOccurrenceUsagePrefix(ctx.occurrenceUsagePrefix(), allocationUsage)
        visitAllocationUsageDeclaration(ctx.allocationUsageDeclaration(), allocationUsage)
        visitUsageBody(ctx.usageBody(), allocationUsage)

        return allocationUsage
    }

    private fun visitAllocationUsageDeclaration(
        ctx: AllocationUsageDeclarationContext?,
        allocationUsage: AllocationUsage
    ) {
        if (ctx == null) return

        visitUsageDeclaration(ctx.usageDeclaration(), allocationUsage)
        visitConnectorPart(ctx.connectorPart(), allocationUsage)
    }

    private fun visitActionDefinition(ctx: ActionDefinitionContext?): Element? {
        if (ctx == null) return null

        val actionDefinition = registry.registerActionDefinition(ctx)

        visitOccurrenceDefinitionPrefix(ctx.occurrenceDefinitionPrefix(), actionDefinition)
        visitDefinitionDeclaration(ctx.definitionDeclaration(), actionDefinition)
        visitActionBody(ctx.actionBody(), actionDefinition)
        return actionDefinition
    }

    private fun visitActionBody(ctx: ActionBodyContext?, type: Type) {
        if (ctx == null) return
        if (ctx.SEMI() != null) return

        if (registry.curNamespace != type) {
            registry.enterNamespace(type)
            ctx.actionBodyItem()?.forEach { actionBodyItemContext ->
                visitActionBodyItem(actionBodyItemContext, type)
            }
            registry.exitNamespace(ctx)
        } else {
            ctx.actionBodyItem()?.forEach { actionBodyItemContext ->
                visitActionBodyItem(actionBodyItemContext, type)
            }
        }
    }

    // Ignore EmptySuccessionMember
    private fun visitActionBodyItem(ctx: ActionBodyItemContext?, type: Type) {
        if (ctx == null) return
        when {
            ctx.importRule() != null -> ParseUtil.addRelationship(
                type,
                visitImportRule(ctx.importRule()) as Relationship
            )

            ctx.aliasMember() != null -> ParseUtil.addRelationship(
                type,
                visitAliasMember(ctx.aliasMember()) as Relationship
            )

            ctx.definitionMember() != null -> ParseUtil.addRelationship(
                type,
                visitDefinitionMember(ctx.definitionMember()) as Relationship
            )

            ctx.variantUsageMember() != null -> ParseUtil.addRelationship(
                type,
                visitVariantUsageMember(ctx.variantUsageMember()) as Relationship
            )

            ctx.nonOccurrenceUsageMember() != null -> ParseUtil.addRelationship(
                type,
                visitNonOccurrenceUsageMember(ctx.nonOccurrenceUsageMember()) as Relationship
            )

            ctx.structureUsageMember() != null -> {
                /*ctx.emptySuccessionMember()
                    ?.let { SysmlParseUtil.addRelationship(type, visitEmptySuccessionMember(ctx.emptySuccessionMember()) as Relationship) }*/
                ParseUtil.addRelationship(type, visitStructureUsageMember(ctx.structureUsageMember()) as Relationship)
            }

            ctx.initialNodeMember() != null -> {
                ParseUtil.addRelationship(type, visitInitialNodeMember(ctx.initialNodeMember()) as Relationship)
                ctx.targetSuccessionMember()?.forEach { targetSuccessionMemberContext ->
                    ParseUtil.addRelationship(
                        type,
                        visitTargetSuccessionMember(targetSuccessionMemberContext) as Relationship
                    )
                }
            }

            (ctx.behaviorUsageMember() != null) or (ctx.actionNodeMember() != null) -> {
                /*                ctx.emptySuccessionMember()
                                    ?.let { SysmlParseUtil.addRelationship(type, visitEmptySuccessionMember(ctx.emptySuccessionMember()) as Relationship) }*/
                ctx.behaviorUsageMember()
                    ?.let { ParseUtil.addRelationship(type, visitBehaviorUsageMember(it) as Relationship) }
                ctx.actionNodeMember()
                    ?.let { ParseUtil.addRelationship(type, visitActionNodeMember(it) as Relationship) }
                ctx.targetSuccessionMember()?.forEach { targetSuccessionMemberContext ->
                    ParseUtil.addRelationship(
                        type,
                        visitTargetSuccessionMember(targetSuccessionMemberContext) as Relationship
                    )
                }
            }

            ctx.guardedSuccessionMember() != null -> {
                ParseUtil.addRelationship(
                    type,
                    visitGuardedSuccessionMember(ctx.guardedSuccessionMember()) as Relationship
                )
            }

        }
    }

    private fun visitInitialNodeMember(ctx: InitialNodeMemberContext?): Element? {
        if (ctx == null) return null

        val membership = registry.registerMembership(ctx)

        visitMemberPrefix(ctx.memberPrefix(), membership)
        if (ctx.qualifiedName() != null) {
            registry.addReferenceAssignment(
                ReferenceAssignment(
                    registry.getDecl(membership)!!,
                    "memberElement",
                    ctx.qualifiedName().text,
                    Element::class
                ), ctx
            )
        }
        visitRelationshipBody(ctx.relationshipBody(), membership)

        return membership
    }

    private fun visitActionNodeMember(ctx: ActionNodeMemberContext?): Element? {
        if (ctx == null) return null

        val featureMembership = registry.registerFeatureMembership(ctx)

        visitMemberPrefix(ctx.memberPrefix(), featureMembership)
        visitActionNode(ctx.actionNode())?.let { ParseUtil.addRelatedElement(featureMembership, it) }

        return featureMembership
    }

    private fun visitTargetSuccessionMember(ctx: TargetSuccessionMemberContext?): Element? {
        if (ctx == null) return null

        val featureMembership = registry.registerFeatureMembership(ctx)

        visitMemberPrefix(ctx.memberPrefix(), featureMembership)
        visitActionTargetSuccession(ctx.actionTargetSuccession())?.let {
            ParseUtil.addRelatedElement(
                featureMembership,
                it
            )
        }

        return featureMembership
    }

    private fun visitGuardedSuccessionMember(ctx: GuardedSuccessionMemberContext?): Element? {
        if (ctx == null) return null

        val featureMembership = registry.registerFeatureMembership(ctx)

        visitGuardedSuccession(ctx.guardedSuccession())?.let { ParseUtil.addRelatedElement(featureMembership, it) }

        return featureMembership
    }

    private fun visitActionUsage(ctx: ActionUsageContext?): Element? {
        if (ctx == null) return null

        val actionUsage = registry.registerActionUsage(ctx)

        visitOccurrenceUsagePrefix(ctx.occurrenceUsagePrefix(), actionUsage)
        visitActionUsageDeclaration(ctx.actionUsageDeclaration(), actionUsage)
        visitActionBody(ctx.actionBody(), actionUsage)

        return actionUsage
    }

    private fun visitPerformActionUsage(ctx: PerformActionUsageContext?): Element? {
        if (ctx == null) return null

        val performActionUsage = registry.registerPerformActionUsage(ctx)

        visitOccurrenceUsagePrefix(ctx.occurrenceUsagePrefix(), performActionUsage)
        visitPerformActionUsageDeclaration(ctx.performActionUsageDeclaration(), performActionUsage)
        visitActionBody(ctx.actionBody(), performActionUsage)

        return performActionUsage
    }

    private fun visitPerformActionUsageDeclaration(
        ctx: PerformActionUsageDeclarationContext?,
        actionUsage: ActionUsage
    ) {
        if (ctx == null) return

        if (ctx.ownedReferenceSubsetting() != null) {
            visitOwnedReferenceSubsetting(ctx.ownedReferenceSubsetting())?.let {
                ParseUtil.addRelationship(
                    actionUsage,
                    it as Relationship
                )
            }
            visitFeatureSpecializationPart(ctx.featureSpecializationPart(), actionUsage)
        } else if (ctx.actionUsageKeyword() != null) {
            visitUsageDeclaration(ctx.usageDeclaration(), actionUsage)
        }
        visitValuePart(ctx.valuePart(), actionUsage)
    }

    private fun visitActionUsageDeclaration(ctx: ActionUsageDeclarationContext?, actionUsage: ActionUsage) {
        if (ctx == null) return

        visitUsageDeclaration(ctx.usageDeclaration(), actionUsage)
        visitValuePart(ctx.valuePart(), actionUsage)
    }

    private fun visitActionNode(ctx: ActionNodeContext?): Element? {
        if (ctx == null) return null

        return when {
            ctx.sendNode() != null -> visitSendNode(ctx.sendNode())
            ctx.acceptNode() != null -> visitAcceptNode(ctx.acceptNode())
            ctx.assignmentNode() != null -> visitAssignmentNode(ctx.assignmentNode())
            ctx.ifNode() != null -> visitIfNode(ctx.ifNode())
            ctx.whileLoopNode() != null -> visitWhileLoopNode(ctx.whileLoopNode())
            ctx.forLoopNode() != null -> visitForLoopNode(ctx.forLoopNode())
            ctx.controlNode() != null -> visitControlNode(ctx.controlNode())
            else -> throw ParsingException("ActionNode", ctx, registry.file.name)
        }
    }

    private fun visitActionNodeUsageDeclaration(
        ctx: ActionNodeUsageDeclarationContext?,
        actionUsage: ActionUsage
    ) {
        if (ctx == null) return
        visitUsageDeclaration(ctx.usageDeclaration(), actionUsage)
    }

    private fun visitActionNodePrefix(ctx: ActionNodePrefixContext?, actionUsage: ActionUsage) {
        if (ctx == null) return
        visitOccurrenceUsagePrefix(ctx.occurrenceUsagePrefix(), actionUsage)
        visitActionNodeUsageDeclaration(ctx.actionNodeUsageDeclaration(), actionUsage)
    }

    private fun visitAcceptNode(ctx: AcceptNodeContext?): Element? {
        if (ctx == null) return null

        val acceptActionUsage = registry.registerAcceptActionUsage(ctx)

        visitOccurrenceUsagePrefix(ctx.occurrenceUsagePrefix(), acceptActionUsage)
        visitAcceptNodeDeclaration(ctx.acceptNodeDeclaration(), acceptActionUsage)
        visitActionBody(ctx.actionBody(), acceptActionUsage)

        return acceptActionUsage
    }

    private fun visitAcceptNodeDeclaration(
        ctx: AcceptNodeDeclarationContext?,
        actionUsage: ActionUsage
    ) {
        if (ctx == null) return
        visitActionNodeUsageDeclaration(ctx.actionNodeUsageDeclaration(), actionUsage)
        visitAcceptParameterPart(ctx.acceptParameterPart(), actionUsage)
    }

    private fun visitAcceptParameterPart(ctx: AcceptParameterPartContext?, actionUsage: ActionUsage) {
        if (ctx == null) return

        visitPayloadParameterMember(ctx.payloadParameterMember())?.let {
            ParseUtil.addRelationship(
                actionUsage,
                it as Relationship
            )
        }
        if (ctx.VIA() != null) {
            visitNodeParameterMember(ctx.nodeParameterMember())?.let {
                ParseUtil.addRelationship(
                    actionUsage,
                    it as Relationship
                )
            }
        }

    }

    private fun visitPayloadParameterMember(ctx: PayloadParameterMemberContext?): Element? {
        if (ctx == null) return null

        val parameterMembership = registry.registerParameterMembership(ctx)

        visitPayloadParameter(ctx.payloadParameter())?.let { ParseUtil.addRelatedElement(parameterMembership, it) }

        return parameterMembership
    }

    private fun visitPayloadParameter(ctx: PayloadParameterContext?): Element? {
        if (ctx == null) return null

        val referenceUsage = registry.registerReferenceUsage(ctx)

        when {
            ctx.payloadFeature() != null -> visitPayloadFeature(ctx.payloadFeature(), referenceUsage)
            ctx.triggerValuePart() != null -> {
                visitIdentification(ctx.identification(), referenceUsage)
                visitPayloadFeatureSpecializationPart(ctx.payloadFeatureSpecializationPart(), referenceUsage)
                visitTriggerValuePart(ctx.triggerValuePart(), referenceUsage)
            }
        }

        return referenceUsage
    }

    private fun visitTriggerValuePart(ctx: TriggerValuePartContext?, feature: Feature) {
        if (ctx == null) return
        visitTriggerFeatureValue(ctx.triggerFeatureValue())?.let {
            ParseUtil.addRelationship(
                feature,
                it as Relationship
            )
        }
    }

    private fun visitTriggerFeatureValue(ctx: TriggerFeatureValueContext?): Element? {
        if (ctx == null) return null

        val featureValue = registry.registerFeatureValue(ctx)

        visitTriggerExpression(ctx.triggerExpression())?.let { ParseUtil.addRelatedElement(featureValue, it) }

        return featureValue
    }

    private fun visitTriggerExpression(ctx: TriggerExpressionContext?): Element? {
        if (ctx == null) return null

        val triggerInvocationExpression = registry.registerTriggerInvocationExpression(ctx)

        if (ctx.timeTriggerKind() != null) {
            triggerInvocationExpression.kind = SysMLV2ParseUtil.triggerKindFromStr(ctx.timeTriggerKind().text)
            visitArgumentMember(ctx.argumentMember())?.let {
                ParseUtil.addRelationship(
                    triggerInvocationExpression,
                    it as Relationship
                )
            }
        } else {
            triggerInvocationExpression.kind = SysMLV2ParseUtil.triggerKindFromStr(ctx.changeTriggerKind().text)
            visitArgumentExpressionMember(ctx.argumentExpressionMember())?.let {
                triggerInvocationExpression.ownedRelationship.add(
                    it as Relationship
                )
            }
        }

        return triggerInvocationExpression
    }

    private fun visitTimeTriggerKind(ctx: TimeTriggerKindContext?): Element? {
        TODO()
    }

    private fun visitChangeTriggerKind(ctx: ChangeTriggerKindContext?): Element? {
        TODO()
    }

    private fun visitArgumentExpressionMember(ctx: ArgumentExpressionMemberContext?): Element? {
        if (ctx == null) return null

        val parameterMembership = registry.registerParameterMembership(ctx)

        visitArgumentExpression(ctx.argumentExpression())?.let { ParseUtil.addRelatedElement(parameterMembership, it) }

        return parameterMembership
    }

    private fun visitArgumentExpression(ctx: ArgumentExpressionContext?): Element? {
        if (ctx == null) return null

        val feature = registry.registerFeature(ctx)

        visitArgumentExpressionValue(ctx.argumentExpressionValue())?.let {
            ParseUtil.addRelationship(
                feature,
                it as Relationship
            )
        }

        return feature
    }

    private fun visitArgumentExpressionValue(ctx: ArgumentExpressionValueContext?): Element? {
        if (ctx == null) return null

        val featureValue = registry.registerFeatureValue(ctx)

        visitOwnedExpressionReference(ctx.ownedExpressionReference())?.let {
            ParseUtil.addRelatedElement(
                featureValue,
                it
            )
        }

        return featureValue
    }

    private fun visitSendNode(ctx: SendNodeContext?): Element? {
        if (ctx == null) return null

        val sendActionUsage = registry.registerSendActionUsage(ctx)

        visitOccurrenceUsagePrefix(ctx.occurrenceUsagePrefix(), sendActionUsage)
        visitSendNodeDeclaration(ctx.sendNodeDeclaration(), sendActionUsage)
        visitActionBody(ctx.actionBody(), sendActionUsage)

        return sendActionUsage
    }

    private fun visitSendNodeDeclaration(
        ctx: SendNodeDeclarationContext?,
        actionUsage: ActionUsage
    ) {
        if (ctx == null) return
        visitActionNodeUsageDeclaration(ctx.actionNodeUsageDeclaration(), actionUsage)
        val iterator = ctx.nodeParameterMember().iterator()
        visitNodeParameterMember(iterator.next())?.let { ParseUtil.addRelationship(actionUsage, it as Relationship) }
        if (ctx.VIA() != null) {
            visitNodeParameterMember(iterator.next())?.let {
                ParseUtil.addRelationship(
                    actionUsage,
                    it as Relationship
                )
            }
        } else {
            visitEmptyParameterMember(ctx.emptyParameterMember()[0])?.let {
                ParseUtil.addRelationship(
                    actionUsage,
                    it as Relationship
                )
            }
        }
        if (ctx.TO() != null) {
            visitNodeParameterMember(iterator.next())?.let {
                ParseUtil.addRelationship(
                    actionUsage,
                    it as Relationship
                )
            }
        } else {
            visitEmptyParameterMember(ctx.emptyParameterMember()[0])?.let {
                ParseUtil.addRelationship(
                    actionUsage,
                    it as Relationship
                )
            }
        }
    }

    private fun visitNodeParameterMember(ctx: NodeParameterMemberContext?): Element? {
        if (ctx == null) return null

        val parameterMembership = registry.registerParameterMembership(ctx)

        visitNodeParameter(ctx.nodeParameter())?.let { ParseUtil.addRelatedElement(parameterMembership, it) }

        return parameterMembership
    }

    private fun visitNodeParameter(ctx: NodeParameterContext?): Element? {
        if (ctx == null) return null

        val referenceUsage = registry.registerReferenceUsage(ctx)

        visitFeatureBinding(ctx.featureBinding())?.let { ParseUtil.addRelationship(referenceUsage, it as Relationship) }

        return referenceUsage
    }

    private fun visitFeatureBinding(ctx: FeatureBindingContext?): Element? {
        if (ctx == null) return null

        val featureValue = registry.registerFeatureValue(ctx)

        visitOwnedExpression(ctx.ownedExpression())?.let { ParseUtil.addRelatedElement(featureValue, it) }

        return featureValue
    }

    private fun visitAssignmentNode(ctx: AssignmentNodeContext?): Element? {
        if (ctx == null) return null

        val assignmentActionUsage = registry.registerAssignmentActionUsage(ctx)

        visitOccurrenceUsagePrefix(ctx.occurrenceUsagePrefix(), assignmentActionUsage)
        visitAssignmentNodeDeclaration(ctx.assignmentNodeDeclaration(), assignmentActionUsage)
        visitActionBody(ctx.actionBody(), assignmentActionUsage)

        return assignmentActionUsage
    }

    private fun visitAssignmentNodeDeclaration(
        ctx: AssignmentNodeDeclarationContext?,
        actionUsage: ActionUsage
    ) {
        if (ctx == null) return
        visitActionNodeUsageDeclaration(ctx.actionNodeUsageDeclaration(), actionUsage)
        visitAssignmentTargetMember(ctx.assignmentTargetMember())?.let {
            ParseUtil.addRelationship(actionUsage, it as Relationship)
        }
        visitFeatureChainMember(ctx.featureChainMember(), ctx.assignmentTargetMember())?.let {
            ParseUtil.addRelationship(actionUsage, it as Relationship)
        }
        visitNodeParameterMember(ctx.nodeParameterMember())?.let {
            ParseUtil.addRelationship(actionUsage, it as Relationship)
        }
    }

    private fun visitAssignmentTargetMember(ctx: AssignmentTargetMemberContext?): Element? {
        if (ctx == null) return null

        val parameterMembership = registry.registerParameterMembership(ctx)

        visitTargetParameter(ctx.targetParameter())?.let { ParseUtil.addRelatedElement(parameterMembership, it) }

        return parameterMembership
    }

    private fun visitTargetParameter(ctx: TargetParameterContext?): Element? {
        if (ctx == null) return null

        val referenceUsage = registry.registerReferenceUsage(ctx)

        if (ctx.targetBinding() != null) {
            visitTargetBinding(ctx.targetBinding())?.let {
                ParseUtil.addRelationship(
                    referenceUsage,
                    it as Relationship
                )
            }
        }
        visitTargetFeatureMember(ctx.targetFeatureMember())?.let {
            ParseUtil.addRelationship(
                referenceUsage,
                it as Relationship
            )
        }

        return referenceUsage
    }

    private fun visitTargetFeatureMember(ctx: TargetFeatureMemberContext?): Element? {
        if (ctx == null) return null

        val featureMembership = registry.registerFeatureMembership(ctx)

        visitTargetFeature(ctx.targetFeature())?.let { ParseUtil.addRelatedElement(featureMembership, it) }

        return featureMembership
    }

    private fun visitTargetFeature(ctx: TargetFeatureContext?): Element? {
        if (ctx == null) return null

        val referenceUsage = registry.registerReferenceUsage(ctx)

        visitTargetAccessedFeatureMember(ctx.targetAccessedFeatureMember())?.let {
            referenceUsage.ownedRelationship.add(
                it as Relationship
            )
        }

        return referenceUsage
    }

    private fun visitTargetAccessedFeatureMember(ctx: TargetAccessedFeatureMemberContext?): Element? {
        if (ctx == null) return null

        val featureMembership = registry.registerFeatureMembership(ctx)

        visitEmptyUsage(ctx.emptyUsage())?.let { ParseUtil.addRelatedElement(featureMembership, it) }

        return featureMembership
    }

    private fun visitTargetBinding(ctx: TargetBindingContext?): Element? {
        if (ctx == null) return null

        val featureValue = registry.registerFeatureValue(ctx)

        visitTargetExpression(ctx.targetExpression())?.let { ParseUtil.addRelatedElement(featureValue, it) }

        return featureValue
    }

    private fun visitTargetExpression(ctx: TargetExpressionContext?): Element? {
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

    private fun visitExpressionParameterMember(ctx: ExpressionParameterMemberContext?): Element? {
        if (ctx == null) return null

        val parameterMembership = registry.registerParameterMembership(ctx)

        visitOwnedExpression(ctx.ownedExpression())?.let { ParseUtil.addRelatedElement(parameterMembership, it) }

        return parameterMembership
    }

    private fun visitIfNode(ctx: IfNodeContext?): Element? {
        if (ctx == null) return null

        val ifActionUsage = registry.registerIfActionUsage(ctx)

        visitActionNodePrefix(ctx.actionNodePrefix(), ifActionUsage)
        visitExpressionParameterMember(ctx.expressionParameterMember())?.let {
            ParseUtil.addRelationship(
                ifActionUsage,
                it as Relationship
            )
        }
        visitActionBodyParameterMember(ctx.actionBodyParameterMember()[0])?.let {
            ParseUtil.addRelationship(
                ifActionUsage,
                it as Relationship
            )
        }
        if (ctx.ELSE() != null) {
            if (ctx.ifNodeParameterMember() != null) {
                visitIfNodeParameterMember(ctx.ifNodeParameterMember())?.let {
                    ParseUtil.addRelationship(
                        ifActionUsage,
                        it as Relationship
                    )
                }
            } else {
                visitActionBodyParameterMember(ctx.actionBodyParameterMember()[1]).let {
                    ifActionUsage.ownedRelationship.add(
                        it as Relationship
                    )
                }
            }
        }

        return ifActionUsage
    }

    private fun visitActionBodyParameterMember(ctx: ActionBodyParameterMemberContext?): Element? {
        if (ctx == null) return null

        val parameterMembership = registry.registerParameterMembership(ctx)

        visitActionBodyParameter(ctx.actionBodyParameter())?.let {
            ParseUtil.addRelatedElement(
                parameterMembership,
                it
            )
        }

        return parameterMembership
    }

    private fun visitActionBodyParameter(ctx: ActionBodyParameterContext?): Element? {
        if (ctx == null) return null

        val actionUsage = registry.registerActionUsage(ctx)

        visitUsageDeclaration(ctx.usageDeclaration(), actionUsage)

        registry.enterNamespace(actionUsage)
        ctx.actionBodyItem().forEach { actionBodyItemContext ->
            visitActionBodyItem(actionBodyItemContext, actionUsage)
        }
        registry.exitNamespace(ctx)

        return actionUsage
    }

    private fun visitIfNodeParameterMember(ctx: IfNodeParameterMemberContext?): Element? {
        if (ctx == null) return null

        val parameterMembership = registry.registerParameterMembership(ctx)

        visitIfNode(ctx.ifNode())?.let { ParseUtil.addRelatedElement(parameterMembership, it) }

        return parameterMembership
    }

    private fun visitWhileLoopNode(ctx: WhileLoopNodeContext?): Element? {
        if (ctx == null) return null

        val whileLoopActionUsage = registry.registerWhileLoopActionUsage(ctx)

        visitActionNodePrefix(ctx.actionNodePrefix(), whileLoopActionUsage)
        val iterator = ctx.expressionParameterMember().iterator()
        if (ctx.WHILE() != null) {
            visitExpressionParameterMember(iterator.next())?.let {
                ParseUtil.addRelationship(
                    whileLoopActionUsage,
                    it as Relationship
                )
            }
        } else if (ctx.LOOP() != null) {
            visitEmptyParameterMember(ctx.emptyParameterMember())?.let {
                ParseUtil.addRelationship(
                    whileLoopActionUsage,
                    it as Relationship
                )
            }
        }
        visitActionBodyParameterMember(ctx.actionBodyParameterMember())?.let {
            whileLoopActionUsage.ownedRelationship.add(
                it as Relationship
            )
        }
        if (ctx.UNTIL() != null) {
            visitExpressionParameterMember(iterator.next())?.let {
                ParseUtil.addRelationship(
                    whileLoopActionUsage,
                    it as Relationship
                )
            }
        }

        return whileLoopActionUsage
    }

    private fun visitForLoopNode(ctx: ForLoopNodeContext?): Element? {
        if (ctx == null) return null

        val forLoopActionUsage = registry.registerForLoopActionUsage(ctx)

        visitActionNodePrefix(ctx.actionNodePrefix(), forLoopActionUsage)
        visitForVariableDeclarationMember(ctx.forVariableDeclarationMember())?.let {
            forLoopActionUsage.ownedRelationship.add(
                it as Relationship
            )
        }
        visitNodeParameterMember(ctx.nodeParameterMember())?.let {
            ParseUtil.addRelationship(
                forLoopActionUsage,
                it as Relationship
            )
        }
        visitActionBodyParameterMember(ctx.actionBodyParameterMember())?.let {
            forLoopActionUsage.ownedRelationship.add(
                it as Relationship
            )
        }

        return forLoopActionUsage
    }

    private fun visitForVariableDeclarationMember(ctx: ForVariableDeclarationMemberContext?): Element? {
        if (ctx == null) return null

        val featureMembership = registry.registerFeatureMembership(ctx)

        visitForVariableDeclaration(ctx.forVariableDeclaration())?.let {
            ParseUtil.addRelatedElement(
                featureMembership,
                it
            )
        }

        return featureMembership
    }

    private fun visitForVariableDeclaration(ctx: ForVariableDeclarationContext?): Element? {
        if (ctx == null) return null

        val referenceUsage = registry.registerReferenceUsage(ctx)

        visitUsageDeclaration(ctx.usageDeclaration(), referenceUsage)

        return referenceUsage
    }

    private fun visitControlNode(ctx: ControlNodeContext?): Element? {
        if (ctx == null) return null

        return when {
            ctx.mergeNode() != null -> return visitMergeNode(ctx.mergeNode())
            ctx.decisionNode() != null -> return visitDecisionNode(ctx.decisionNode())
            ctx.joinNode() != null -> return visitJoinNode(ctx.joinNode())
            ctx.forkNode() != null -> return visitForkNode(ctx.forkNode())
            else -> throw ParsingException("ControlNode", ctx, registry.file.name)
        }
    }

    private fun visitControlNodePrefix(ctx: ControlNodePrefixContext?, occurrenceUsage: OccurrenceUsage) {
        if (ctx == null) return

        visitRefPrefix(ctx.refPrefix(), occurrenceUsage)
        if (ctx.INDIVIDUAL() != null) occurrenceUsage.isIndividual = true
        if (ctx.portionKind() != null) occurrenceUsage.portionKind =
            SysMLV2ParseUtil.portionKindFromStr(ctx.portionKind().text)
        ctx.usageExtensionKeyword().forEach { usageExtensionKeywordContext ->
            visitUsageExtensionKeyword(usageExtensionKeywordContext, occurrenceUsage)
        }
    }

    private fun visitMergeNode(ctx: MergeNodeContext?): Element? {
        if (ctx == null) return null

        val mergeNode = registry.registerMergeNode(ctx)

        visitControlNodePrefix(ctx.controlNodePrefix(), mergeNode)
        visitUsageDeclaration(ctx.usageDeclaration(), mergeNode)
        visitActionNodeBody(ctx.actionNodeBody(), mergeNode)

        return mergeNode
    }

    private fun visitDecisionNode(ctx: DecisionNodeContext?): Element? {
        if (ctx == null) return null

        val decisionNode = registry.registerDecisionNode(ctx)

        visitControlNodePrefix(ctx.controlNodePrefix(), decisionNode)
        visitUsageDeclaration(ctx.usageDeclaration(), decisionNode)
        visitActionNodeBody(ctx.actionNodeBody(), decisionNode)

        return decisionNode
    }

    private fun visitJoinNode(ctx: JoinNodeContext?): Element? {
        if (ctx == null) return null

        val joinNode = registry.registerJoinNode(ctx)

        visitControlNodePrefix(ctx.controlNodePrefix(), joinNode)
        visitUsageDeclaration(ctx.usageDeclaration(), joinNode)
        visitActionNodeBody(ctx.actionNodeBody(), joinNode)

        return joinNode
    }

    private fun visitForkNode(ctx: ForkNodeContext?): Element? {
        if (ctx == null) return null

        val forkNode = registry.registerForkNode(ctx)

        visitControlNodePrefix(ctx.controlNodePrefix(), forkNode)
        visitUsageDeclaration(ctx.usageDeclaration(), forkNode)
        visitActionNodeBody(ctx.actionNodeBody(), forkNode)

        return forkNode
    }

    private fun visitActionNodeBody(ctx: ActionNodeBodyContext?, controlNode: ControlNode) {
        if (ctx == null) return

        if (ctx.SEMI() != null) return

        registry.enterNamespace(controlNode)
        ctx.annotatingMember().forEach { annotatingMemberContext ->
            visitAnnotatingMember(annotatingMemberContext)?.let {
                ParseUtil.addRelationship(
                    controlNode,
                    it as Relationship
                )
            }
        }
        registry.exitNamespace(ctx)
    }

    private fun visitEmptyParameterMember(ctx: EmptyParameterMemberContext?): Element? {
        if (ctx == null) return null

        val parameterMembership = registry.registerParameterMembership(ctx)

        visitEmptyUsage(ctx.emptyUsage())?.let { ParseUtil.addRelatedElement(parameterMembership, it) }

        return parameterMembership
    }

    private fun visitEmptyUsage(ctx: EmptyUsageContext?): Element? {
        if (ctx == null) return null

        val referenceUsage = registry.registerReferenceUsage(ctx)

        return referenceUsage
    }

    private fun visitActionTargetSuccession(ctx: ActionTargetSuccessionContext?): Element? {
        if (ctx == null) return null

        val usage: Usage

        if (ctx.targetSuccession() != null) {
            usage = visitTargetSuccession(ctx.targetSuccession()) as Usage
        } else if (ctx.guardedTargetSuccession() != null) {
            usage = visitGuardedTargetSuccession(ctx.guardedTargetSuccession()) as Usage
        } else {
            usage = visitDefaultTargetSuccession(ctx.defaultTargetSuccession()) as Usage
        }
        visitUsageBody(ctx.usageBody(), usage)

        return usage
    }

    private fun visitTargetSuccession(ctx: TargetSuccessionContext?): Element? {
        if (ctx == null) return null

        val successionAsUsage = registry.registerSuccessionAsUsage(ctx)

        visitMultiplicitySourceEndMember(ctx.multiplicitySourceEndMember())?.let {
            successionAsUsage.ownedRelationship.add(
                it as Relationship
            )
        }
        visitConnectorEndMember(ctx.connectorEndMember())?.let {
            ParseUtil.addRelationship(
                successionAsUsage,
                it as Relationship
            )
        }

        return successionAsUsage
    }

    private fun visitGuardedTargetSuccession(ctx: GuardedTargetSuccessionContext?): Element? {
        if (ctx == null) return null

        val transitionUsage = registry.registerTransitionUsage(ctx)

        visitEmptyParameterMember(ctx.emptyParameterMember())?.let {
            ParseUtil.addRelationship(
                transitionUsage,
                it as Relationship
            )
        }
        visitGuardExpressionMember(ctx.guardExpressionMember())?.let {
            ParseUtil.addRelationship(
                transitionUsage,
                it as Relationship
            )
        }
        visitTransitionSuccessionMember(ctx.transitionSuccessionMember())?.let {
            transitionUsage.ownedRelationship.add(
                it as Relationship
            )
        }

        return transitionUsage
    }

    private fun visitDefaultTargetSuccession(ctx: DefaultTargetSuccessionContext?): Element? {
        if (ctx == null) return null

        val transitionUsage = registry.registerTransitionUsage(ctx)

        visitEmptyParameterMember(ctx.emptyParameterMember())?.let {
            ParseUtil.addRelationship(
                transitionUsage,
                it as Relationship
            )
        }
        visitTransitionSuccessionMember(ctx.transitionSuccessionMember())?.let {
            transitionUsage.ownedRelationship.add(
                it as Relationship
            )
        }

        return transitionUsage
    }

    private fun visitGuardedSuccession(ctx: GuardedSuccessionContext?): Element? {
        if (ctx == null) return null

        val transitionUsage = registry.registerTransitionUsage(ctx)

        visitUsageDeclaration(ctx.usageDeclaration(), transitionUsage)
        visitTransitionSourceMember(ctx.transitionSourceMember())?.let {
            ParseUtil.addRelationship(
                transitionUsage,
                it as Relationship
            )
        }
        visitEmptyParameterMember(ctx.emptyParameterMember())?.let {
            ParseUtil.addRelationship(
                transitionUsage,
                it as Relationship
            )
        }
        visitGuardExpressionMember(ctx.guardExpressionMember())?.let {
            ParseUtil.addRelationship(
                transitionUsage,
                it as Relationship
            )
        }
        visitTransitionSuccessionMember(ctx.transitionSuccessionMember())?.let {
            transitionUsage.ownedRelationship.add(
                it as Relationship
            )
        }
        visitUsageBody(ctx.usageBody(), transitionUsage)

        return transitionUsage
    }

    private fun visitStateDefinition(ctx: StateDefinitionContext?): Element? {
        if (ctx == null) return null

        val stateDefinition = registry.registerStateDefinition(ctx)

        visitOccurrenceDefinitionPrefix(ctx.occurrenceDefinitionPrefix(), stateDefinition)
        visitDefinitionDeclaration(ctx.definitionDeclaration(), stateDefinition)
        visitStateDefBody(ctx.stateDefBody(), stateDefinition)
        return stateDefinition
    }

    private fun visitStateDefBody(ctx: StateDefBodyContext?, stateDefinition: StateDefinition) {
        if (ctx == null) return

        if (ctx.SEMI() != null) return

        stateDefinition.isParallel = false
        ctx.isParallel?.let { stateDefinition.isParallel = true }

        registry.enterNamespace(stateDefinition)
        visitStateBodyPart(ctx.stateBodyPart(), stateDefinition)
        registry.exitNamespace(ctx)
    }

    private fun visitStateBodyPart(ctx: StateBodyPartContext?, type: Type) {
        ctx?.stateBodyItem()?.forEach { stateBodyItemCtx ->
            visitStateBodyItem(stateBodyItemCtx, type)
        }
    }

    private fun visitStateBodyItem(ctx: StateBodyItemContext?, type: Type) {
        if (ctx == null) return
        when {
            ctx.importRule() != null -> ParseUtil.addRelationship(
                type,
                visitImportRule(ctx.importRule()) as Relationship
            )

            ctx.aliasMember() != null -> ParseUtil.addRelationship(
                type,
                visitAliasMember(ctx.aliasMember()) as Relationship
            )

            ctx.definitionMember() != null -> ParseUtil.addRelationship(
                type,
                visitDefinitionMember(ctx.definitionMember()) as Relationship
            )

            ctx.variantUsageMember() != null -> ParseUtil.addRelationship(
                type,
                visitVariantUsageMember(ctx.variantUsageMember()) as Relationship
            )

            ctx.nonOccurrenceUsageMember() != null -> ParseUtil.addRelationship(
                type,
                visitNonOccurrenceUsageMember(ctx.nonOccurrenceUsageMember()) as Relationship
            )

            ctx.structureUsageMember() != null -> {
                ParseUtil.addRelationship(type, visitStructureUsageMember(ctx.structureUsageMember()) as Relationship)
                ctx.emptySuccessionMember()
                    ?.let {
                        ParseUtil.addRelationship(
                            type,
                            visitEmptySuccessionMember(ctx.emptySuccessionMember()) as Relationship
                        )
                    }
            }

            ctx.behaviorUsageMember() != null -> {
                ParseUtil.addRelationship(type, visitBehaviorUsageMember(ctx.behaviorUsageMember()) as Relationship)
                ctx.emptySuccessionMember()
                    ?.let {
                        ParseUtil.addRelationship(
                            type,
                            visitEmptySuccessionMember(ctx.emptySuccessionMember()) as Relationship
                        )
                    }
                ctx.targetTransitionUsageMember()?.forEach { targetTransitionUsageMemberContext ->
                    ParseUtil.addRelationship(
                        type,
                        visitTargetTransitionUsageMember(targetTransitionUsageMemberContext) as Relationship
                    )
                }
            }

            ctx.transitionUsageMember() != null -> ParseUtil.addRelationship(
                type,
                visitTransitionUsageMember(ctx.transitionUsageMember()) as Relationship
            )

            ctx.entryActionMember() != null -> {
                ParseUtil.addRelationship(type, visitEntryActionMember(ctx.entryActionMember()) as Relationship)
                ctx.entryTransitionMember()?.forEach { entryTransitionMemberContext ->
                    ParseUtil.addRelationship(
                        type,
                        visitEntryTransitionMember(entryTransitionMemberContext) as Relationship
                    )
                }
            }

            ctx.doActionMember() != null -> ParseUtil.addRelationship(
                type,
                visitDoActionMember(ctx.doActionMember()) as Relationship
            )

            ctx.exitActionMember() != null -> ParseUtil.addRelationship(
                type,
                visitExitActionMember(ctx.exitActionMember()) as Relationship
            )
        }
    }

    private fun visitEntryActionMember(ctx: EntryActionMemberContext?): Element? {
        if (ctx == null) return null

        val stateSubactionMembership = registry.registerStateSubactionMembership(ctx)

        visitMemberPrefix(ctx.memberPrefix(), stateSubactionMembership)
        stateSubactionMembership.kind = SysMLV2ParseUtil.stateSubactionKindFromStr("entry")
        visitStateActionUsage(ctx.stateActionUsage())?.let { ParseUtil.addRelatedElement(stateSubactionMembership, it) }

        return stateSubactionMembership
    }

    private fun visitEntryActionKind(ctx: EntryActionKindContext?): Element? {
        TODO()
    }

    private fun visitDoActionMember(ctx: DoActionMemberContext?): Element? {
        if (ctx == null) return null

        val stateSubactionMembership = registry.registerStateSubactionMembership(ctx)

        visitMemberPrefix(ctx.memberPrefix(), stateSubactionMembership)
        stateSubactionMembership.kind = SysMLV2ParseUtil.stateSubactionKindFromStr("do")
        visitStateActionUsage(ctx.stateActionUsage())?.let { ParseUtil.addRelatedElement(stateSubactionMembership, it) }

        return stateSubactionMembership
    }

    private fun visitDoActionKind(ctx: DoActionKindContext?): Element? {
        TODO()
    }

    private fun visitExitActionMember(ctx: ExitActionMemberContext?): Element? {
        if (ctx == null) return null

        val stateSubactionMembership = registry.registerStateSubactionMembership(ctx)

        visitMemberPrefix(ctx.memberPrefix(), stateSubactionMembership)
        stateSubactionMembership.kind = SysMLV2ParseUtil.stateSubactionKindFromStr("exit")
        visitStateActionUsage(ctx.stateActionUsage())?.let { ParseUtil.addRelatedElement(stateSubactionMembership, it) }

        return stateSubactionMembership
    }

    private fun visitExitActionKind(ctx: ExitActionKindContext?): Element? {
        TODO()
    }

    private fun visitEntryTransitionMember(ctx: EntryTransitionMemberContext?): Element? {
        if (ctx == null) return null

        val featureMembership = registry.registerFeatureMembership(ctx)

        visitMemberPrefix(ctx.memberPrefix(), featureMembership)
        when {
            ctx.guardedTargetSuccession() != null -> featureMembership.ownedRelatedElement.add(
                visitGuardedTargetSuccession(ctx.guardedTargetSuccession()) as Element
            )

            ctx.transitionSuccession() != null -> featureMembership.ownedRelatedElement.add(
                visitTransitionSuccession(
                    ctx.transitionSuccession()
                ) as Element
            )
        }

        return featureMembership
    }

    // Ignore EmptyActionUsage
    private fun visitStateActionUsage(ctx: StateActionUsageContext?): Element? {
        if (ctx == null) return null

        if (ctx.SEMI() != null) {
            return null
        } else {
            val actionUsage = visitPerformedActionUsage(ctx.performedActionUsage())
            visitActionBody(ctx.actionBody(), actionUsage as Type)
            return actionUsage
        }
    }

    private fun visitEmptyActionUsage(ctx: EmptyActionUsageContext?): Element? {
        TODO()
    }

    private fun visitPerformedActionUsage(ctx: PerformedActionUsageContext?): Element? {
        if (ctx == null) return null

        return when {
            ctx.performActionUsageDeclaration() != null -> {
                val performActionUsage = registry.registerPerformActionUsage(ctx)
                visitPerformActionUsageDeclaration(ctx.performActionUsageDeclaration(), performActionUsage)
                return performActionUsage
            }

            ctx.acceptNodeDeclaration() != null -> {
                val acceptActionUsage = registry.registerAcceptActionUsage(ctx)
                visitAcceptNodeDeclaration(ctx.acceptNodeDeclaration(), acceptActionUsage)
                return acceptActionUsage
            }

            ctx.sendNodeDeclaration() != null -> {
                val sendActionUsage = registry.registerSendActionUsage(ctx)
                visitSendNodeDeclaration(ctx.sendNodeDeclaration(), sendActionUsage)
                return sendActionUsage
            }

            ctx.assignmentNodeDeclaration() != null -> {
                val assignmentActionUsage = registry.registerAssignmentActionUsage(ctx)
                visitAssignmentNodeDeclaration(ctx.assignmentNodeDeclaration(), assignmentActionUsage)
                return assignmentActionUsage
            }

            else -> throw ParsingException("PerformedActionUsage", ctx, registry.file.name)
        }
    }

    private fun visitTransitionUsageMember(ctx: TransitionUsageMemberContext?): Element? {
        if (ctx == null) return null

        val featureMembership = registry.registerFeatureMembership(ctx)

        visitMemberPrefix(ctx.memberPrefix(), featureMembership)
        visitTransitionUsage(ctx.transitionUsage())?.let { ParseUtil.addRelatedElement(featureMembership, it) }

        return featureMembership
    }

    private fun visitTargetTransitionUsageMember(ctx: TargetTransitionUsageMemberContext?): Element? {
        if (ctx == null) return null

        val featureMembership = registry.registerFeatureMembership(ctx)

        visitMemberPrefix(ctx.memberPrefix(), featureMembership)
        visitTargetTransitionUsage(ctx.targetTransitionUsage())?.let {
            ParseUtil.addRelatedElement(
                featureMembership,
                it
            )
        }

        return featureMembership
    }

    private fun visitStateUsage(ctx: StateUsageContext?): Element? {
        if (ctx == null) return null

        val stateUsage = registry.registerStateUsage(ctx)

        visitOccurrenceUsagePrefix(ctx.occurrenceUsagePrefix(), stateUsage)
        visitActionUsageDeclaration(ctx.actionUsageDeclaration(), stateUsage)
        visitStateUsageBody(ctx.stateUsageBody(), stateUsage)

        return stateUsage
    }

    private fun visitStateUsageBody(ctx: StateUsageBodyContext?, stateUsage: StateUsage) {
        if (ctx == null) return

        when {
            ctx.SEMI() != null -> return
            ctx.stateBodyPart() != null -> {
                stateUsage.isParallel = false
                ctx.PARALLEL()?.let { stateUsage.isParallel = true }

                registry.enterNamespace(stateUsage)
                visitStateBodyPart(ctx.stateBodyPart(), stateUsage)
                registry.exitNamespace(ctx)
            }
        }
    }

    private fun visitExhibitStateUsage(ctx: ExhibitStateUsageContext?): Element? {
        if (ctx == null) return null

        val exhibitStateUsage = registry.registerExhibitStateUsage(ctx)

        visitOccurrenceUsagePrefix(ctx.occurrenceUsagePrefix(), exhibitStateUsage)
        if (ctx.stateUsageKeyword() != null) {
            visitUsageDeclaration(ctx.usageDeclaration(), exhibitStateUsage)
        } else {
            visitOwnedReferenceSubsetting(ctx.ownedReferenceSubsetting())?.let {
                ParseUtil.addRelationship(exhibitStateUsage, it as Relationship)
            }
            visitFeatureSpecializationPart(ctx.featureSpecializationPart(), exhibitStateUsage)
        }
        visitValuePart(ctx.valuePart(), exhibitStateUsage)
        visitStateUsageBody(ctx.stateUsageBody(), exhibitStateUsage)

        return exhibitStateUsage
    }

    // Ignore EmptyParameterMember
    private fun visitTransitionUsage(ctx: TransitionUsageContext?): Element? {
        if (ctx == null) return null

        val transitionUsage = registry.registerTransitionUsage(ctx)

        if (ctx.FIRST() != null) {
            visitUsageDeclaration(ctx.usageDeclaration(), transitionUsage)
        }
        registry.enterNamespace(transitionUsage)
        visitTransitionSourceMember(ctx.transitionSourceMember())?.let {
            ParseUtil.addRelationship(
                transitionUsage,
                it as Relationship
            )
        }
        visitTriggerActionMember(ctx.triggerActionMember())?.let {
            ParseUtil.addRelationship(
                transitionUsage,
                it as Relationship
            )
        }
        visitGuardExpressionMember(ctx.guardExpressionMember())?.let {
            ParseUtil.addRelationship(
                transitionUsage,
                it as Relationship
            )
        }
        visitEffectBehaviorMember(ctx.effectBehaviorMember())?.let {
            ParseUtil.addRelationship(
                transitionUsage,
                it as Relationship
            )
        }
        visitTransitionSuccessionMember(ctx.transitionSuccessionMember())?.let {
            transitionUsage.ownedRelationship.add(
                it as Relationship
            )
        }
        visitActionBody(ctx.actionBody(), transitionUsage)
        registry.exitNamespace(ctx)

        return transitionUsage
    }

    // Ignore EmptyParameterMember
    private fun visitTargetTransitionUsage(ctx: TargetTransitionUsageContext?): Element? {
        if (ctx == null) return null

        val transitionUsage = registry.registerTransitionUsage(ctx)

        visitTriggerActionMember(ctx.triggerActionMember())?.let {
            ParseUtil.addRelationship(
                transitionUsage,
                it as Relationship
            )
        }
        visitGuardExpressionMember(ctx.guardExpressionMember())?.let {
            ParseUtil.addRelationship(
                transitionUsage,
                it as Relationship
            )
        }
        visitEffectBehaviorMember(ctx.effectBehaviorMember())?.let {
            ParseUtil.addRelationship(
                transitionUsage,
                it as Relationship
            )
        }
        visitTransitionSuccessionMember(ctx.transitionSuccessionMember())?.let {
            transitionUsage.ownedRelationship.add(
                it as Relationship
            )
        }
        visitActionBody(ctx.actionBody(), transitionUsage)

        return transitionUsage
    }

    private fun visitTransitionSourceMember(ctx: TransitionSourceMemberContext?): Element? {
        if (ctx == null) return null

        val membership = registry.registerMembership(ctx)

        when {
            ctx.qualifiedName() != null -> {
                registry.addReferenceAssignment(
                    ReferenceAssignment(
                        registry.getDecl(membership)!!,
                        "memberElement",
                        ctx.qualifiedName().text,
                        Element::class
                    ), ctx
                )
            }

            ctx.ownedFeatureChain() != null -> {
                val owningMembership = registry.registerOwningMembership(ctx)
                ParseUtil.addRelatedElement(
                    owningMembership,
                    visitOwnedFeatureChain(ctx.ownedFeatureChain()) as Element
                )
                return owningMembership
            }
        }

        return membership
    }

    private fun visitTriggerActionMember(ctx: TriggerActionMemberContext?): Element? {
        if (ctx == null) return null

        val transitionFeatureMembership = registry.registerTransitionFeatureMembership(ctx)

        transitionFeatureMembership.kind = SysMLV2ParseUtil.transitionFeatureKindFromStr(ctx.ACCEPT().text)
        visitTriggerAction(ctx.triggerAction())?.let { ParseUtil.addRelatedElement(transitionFeatureMembership, it) }

        return transitionFeatureMembership
    }

    private fun visitTriggerAction(ctx: TriggerActionContext?): Element? {
        if (ctx == null) return null

        val acceptActionUsage = registry.registerAcceptActionUsage(ctx)

        visitAcceptParameterPart(ctx.acceptParameterPart(), acceptActionUsage)

        return acceptActionUsage
    }

    private fun visitGuardExpressionMember(ctx: GuardExpressionMemberContext?): Element? {
        if (ctx == null) return null

        val transitionFeatureMembership = registry.registerTransitionFeatureMembership(ctx)

        transitionFeatureMembership.kind = SysMLV2ParseUtil.transitionFeatureKindFromStr(ctx.IF().text)
        visitOwnedExpression(ctx.ownedExpression())?.let {
            ParseUtil.addRelatedElement(
                transitionFeatureMembership,
                it
            )
        }

        return transitionFeatureMembership
    }

    private fun visitEffectBehaviorMember(ctx: EffectBehaviorMemberContext?): Element? {
        if (ctx == null) return null

        val transitionFeatureMembership = registry.registerTransitionFeatureMembership(ctx)

        transitionFeatureMembership.kind = SysMLV2ParseUtil.transitionFeatureKindFromStr(ctx.DO().text)
        visitEffectBehaviorUsage(ctx.effectBehaviorUsage())?.let {
            transitionFeatureMembership.ownedRelatedElement.add(
                it
            )
        }

        return transitionFeatureMembership
    }

    private fun visitEffectBehaviorUsage(ctx: EffectBehaviorUsageContext?): Element? {
        if (ctx == null) return null

        var actionUsage = registry.registerActionUsage(ctx)

        if (ctx.performedActionUsage() != null) {
            actionUsage = visitPerformedActionUsage(ctx.performedActionUsage()) as ActionUsage
            registry.enterNamespace(actionUsage)
            ctx.actionBodyItem().forEach { actionBodyItemContext ->
                visitActionBodyItem(actionBodyItemContext, actionUsage)
            }
            registry.exitNamespace(ctx)
        }

        return actionUsage
    }

    private fun visitTransitionSuccessionMember(ctx: TransitionSuccessionMemberContext?): Element? {
        if (ctx == null) return null

        val owningMembership = registry.registerOwningMembership(ctx)

        visitTransitionSuccession(ctx.transitionSuccession())?.let { ParseUtil.addRelatedElement(owningMembership, it) }

        return owningMembership
    }

    private fun visitTransitionSuccession(ctx: TransitionSuccessionContext?): Element? {
        if (ctx == null) return null

        val successionAsUsage = registry.registerSuccessionAsUsage(ctx)

        visitEmptySourceEndMember(ctx.emptySourceEndMember())?.let {
            ParseUtil.addRelationship(
                successionAsUsage,
                it as Relationship
            )
        }
        visitConnectorEndMember(ctx.connectorEndMember())?.let {
            ParseUtil.addRelationship(
                successionAsUsage,
                it as Relationship
            )
        }

        return successionAsUsage
    }

    private fun visitCalculationDefinition(ctx: CalculationDefinitionContext?): Element? {
        if (ctx == null) return null

        val calculationDefinition = registry.registerCalculationDefinition(ctx)
        visitOccurrenceDefinitionPrefix(ctx.occurrenceDefinitionPrefix(), calculationDefinition)
        visitDefinitionDeclaration(ctx.definitionDeclaration(), calculationDefinition)
        visitCalculationBody(ctx.calculationBody(), calculationDefinition)
        return calculationDefinition
    }

    private fun visitCalculationBody(
        ctx: CalculationBodyContext?,
        type: Type
    ) {
        if (ctx == null) return
        registry.enterNamespace(type)
        visitCalculationBodyPart(ctx.calculationBodyPart(), type)
        registry.exitNamespace(ctx)
    }

    private fun visitCalculationBodyPart(ctx: CalculationBodyPartContext?, type: Type) {
        if (ctx == null) return
        ctx.calculationBodyItem().forEach { calculationBodyItemContext ->
            visitCalculationBodyItem(calculationBodyItemContext, type)
        }
        if (ctx.resultExpressionMember() != null)
            visitResultExpressionMember(ctx.resultExpressionMember())?.let {
                ParseUtil.addRelationship(
                    type,
                    it as Relationship
                )
            }
    }

    private fun visitCalculationBodyItem(ctx: CalculationBodyItemContext?, type: Type) {
        if (ctx == null) return
        visitActionBodyItem(ctx.actionBodyItem(), type)
        visitReturnParameterMember(ctx.returnParameterMember())?.let {
            ParseUtil.addRelationship(
                type,
                it as Relationship
            )
        }
    }

    private fun visitReturnParameterMember(ctx: ReturnParameterMemberContext?): Element? {
        if (ctx == null) return null
        val returnParameterMember = registry.registerReturnParameterMembership(ctx)
        visitMemberPrefix(ctx.memberPrefix(), returnParameterMember)
        visitUsageElement(ctx.usageElement())?.let { ParseUtil.addRelatedElement(returnParameterMember, it) }
        return returnParameterMember
    }

    private fun visitResultExpressionMember(ctx: ResultExpressionMemberContext?): Element? {
        if (ctx == null) return null
        val resultExpressionMembership = registry.registerResultExpressionMembership(ctx)
        visitMemberPrefix(ctx.memberPrefix(), resultExpressionMembership)
        visitOwnedExpression(ctx.ownedExpression())?.let { ParseUtil.addRelatedElement(resultExpressionMembership, it) }
        return resultExpressionMembership
    }

    private fun visitCalculationUsage(ctx: CalculationUsageContext?): Element? {
        if (ctx == null) return null
        val calculationUsage = registry.registerCalculationUsage(ctx)
        visitOccurrenceUsagePrefix(ctx.occurrenceUsagePrefix(), calculationUsage)
        visitActionUsageDeclaration(ctx.actionUsageDeclaration(), calculationUsage)
        visitCalculationBody(ctx.calculationBody(), calculationUsage)
        return calculationUsage
    }

    private fun visitConstraintDefinition(ctx: ConstraintDefinitionContext?): Element? {
        if (ctx == null) return null
        val constraintDefinition = registry.registerConstraintDefinition(ctx)
        visitOccurrenceDefinitionPrefix(ctx.occurrenceDefinitionPrefix(), constraintDefinition)
        visitDefinitionDeclaration(ctx.definitionDeclaration(), constraintDefinition)
        visitCalculationBody(ctx.calculationBody(), constraintDefinition)
        return constraintDefinition
    }

    private fun visitConstraintUsage(ctx: ConstraintUsageContext?): Element? {
        if (ctx == null) return null
        val constraintUsage = registry.registerConstraintUsage(ctx)
        visitOccurrenceUsagePrefix(ctx.occurrenceUsagePrefix(), constraintUsage)
        visitConstraintUsageDeclaration(ctx.constraintUsageDeclaration(), constraintUsage)
        visitCalculationBody(ctx.calculationBody(), constraintUsage)
        return constraintUsage
    }

    private fun visitAssertConstraintUsage(ctx: AssertConstraintUsageContext?): Element? {
        if (ctx == null) return null
        val assertConstraintUsage = registry.registerAssertConstraintUsage(ctx)
        visitOccurrenceUsagePrefix(ctx.occurrenceUsagePrefix(), assertConstraintUsage)
        assertConstraintUsage.isNegated = (ctx.isNegated != null)
        if (ctx.ownedReferenceSubsetting() != null) {
            ParseUtil.addRelationship(
                assertConstraintUsage,
                visitOwnedReferenceSubsetting(ctx.ownedReferenceSubsetting()) as Relationship
            )
            if (ctx.featureSpecializationPart() != null) visitFeatureSpecializationPart(
                ctx.featureSpecializationPart(),
                assertConstraintUsage
            )
        } else {
            visitConstraintUsageDeclaration(ctx.constraintUsageDeclaration(), assertConstraintUsage)
        }
        visitCalculationBody(ctx.calculationBody(), assertConstraintUsage)
        return assertConstraintUsage
    }

    private fun visitConstraintUsageDeclaration(
        ctx: ConstraintUsageDeclarationContext?,
        constraintUsage: ConstraintUsage
    ) {
        if (ctx == null) return

        if (ctx.usageDeclaration() != null) visitUsageDeclaration(ctx.usageDeclaration(), constraintUsage)
        if (ctx.valuePart() != null) visitValuePart(ctx.valuePart(), constraintUsage)
    }

    private fun visitRequirementDefinition(ctx: RequirementDefinitionContext?): Element? {
        if (ctx == null) return null
        val requirementDefinition: RequirementDefinition = registry.registerRequirementDefinition(ctx)

        visitOccurrenceDefinitionPrefix(ctx.occurrenceDefinitionPrefix(), requirementDefinition)
        visitDefinitionDeclaration(ctx.definitionDeclaration(), requirementDefinition)
        visitRequirementBody(ctx.requirementBody(), requirementDefinition)

        return requirementDefinition
    }

    private fun visitRequirementBody(
        ctx: RequirementBodyContext?,
        type: Type
    ) {
        if (ctx == null) return
        registry.enterNamespace(type)
        ctx.requirementBodyItem().forEach { requirementBodyItemContext ->
            visitRequirementBodyItem(requirementBodyItemContext, type)
        }
        registry.exitNamespace(ctx)
    }

    private fun visitRequirementBodyItem(
        ctx: RequirementBodyItemContext?,
        type: Type
    ) {
        if (ctx == null) return

        when {
            ctx.subjectMember() != null -> ParseUtil.addRelationship(
                type,
                visitSubjectMember(ctx.subjectMember()) as Relationship
            )

            ctx.requirementConstraintMember() != null ->
                ParseUtil.addRelationship(
                    type,
                    visitRequirementConstraintMember(ctx.requirementConstraintMember()) as Relationship
                )

            ctx.framedConcernMember() != null -> ParseUtil.addRelationship(
                type,
                visitFramedConcernMember(ctx.framedConcernMember()) as Relationship
            )

            ctx.requirementVerificationMember() != null ->
                ParseUtil.addRelationship(
                    type,
                    visitRequirementVerificationMember(ctx.requirementVerificationMember()) as Relationship
                )

            ctx.actorMember() != null -> ParseUtil.addRelationship(
                type,
                visitActorMember(ctx.actorMember()) as Relationship
            )

            ctx.stakeholderMember() != null -> ParseUtil.addRelationship(
                type,
                visitStakeholderMember(ctx.stakeholderMember()) as Relationship
            )

            else -> {visitDefinitionBodyItem(ctx.definitionBodyItem(), type)}
        }
    }

    private fun visitSubjectMember(ctx: SubjectMemberContext?): Element? {
        if (ctx == null) return null

        val subjectMemberShip: SubjectMembership = registry.registerSubjectMembership(ctx)
        visitMemberPrefix(ctx.memberPrefix(), subjectMemberShip)
        ParseUtil.addRelatedElement(subjectMemberShip, visitSubjectUsage(ctx.subjectUsage()) as Element)

        return subjectMemberShip
    }

    private fun visitSubjectUsage(ctx: SubjectUsageContext?): Element? {
        if (ctx == null) return null

        val referenceUsage: ReferenceUsage = registry.registerReferenceUsage(ctx)
        ctx.usageExtensionKeyword().forEach { usageExtensionKeywordContext ->
            visitUsageExtensionKeyword(usageExtensionKeywordContext, referenceUsage)
        }
        visitUsage(ctx.usage(), referenceUsage)

        return referenceUsage
    }

    private fun visitRequirementConstraintMember(ctx: RequirementConstraintMemberContext?): Element? {
        if (ctx == null) return null

        val requirementConstraintMembership: RequirementConstraintMembership =
            registry.registerRequirementConstraintMembership(ctx)
        visitMemberPrefix(ctx.memberPrefix(), requirementConstraintMembership)
        when {
            ctx.ASSUME() != null -> requirementConstraintMembership.kind = RequirementConstraintKind.ASSUMPTION
            ctx.REQUIRE() != null -> requirementConstraintMembership.kind = RequirementConstraintKind.REQUIREMENT
        }
        requirementConstraintMembership.ownedRelatedElement.add(
            visitRequirementConstraintUsage(ctx.requirementConstraintUsage()) as Element
        )

        return requirementConstraintMembership
    }

    private fun visitRequirementConstraintUsage(ctx: RequirementConstraintUsageContext?): Element? {
        if (ctx == null) return null

        val constraintUsage: ConstraintUsage = registry.registerConstraintUsage(ctx)
        if (ctx.ownedReferenceSubsetting() != null) {
            ParseUtil.addRelationship(
                constraintUsage,
                visitOwnedReferenceSubsetting(ctx.ownedReferenceSubsetting()) as Relationship
            )
            // xtext spec diff
            visitFeatureSpecializationPart(ctx.featureSpecializationPart(), constraintUsage)
            visitRequirementBody(ctx.requirementBody(), constraintUsage)
        } else {
            ctx.usageExtensionKeyword().forEach { usageExtensionKeywordContext ->
                visitUsageExtensionKeyword(usageExtensionKeywordContext, constraintUsage)
            }
            visitConstraintUsageDeclaration(ctx.constraintUsageDeclaration(), constraintUsage)
            visitCalculationBody(ctx.calculationBody(), constraintUsage)
        }

        return constraintUsage
    }

    private fun visitFramedConcernMember(ctx: FramedConcernMemberContext?): Element? {
        if (ctx == null) return null

        val framedConcernMembership: FramedConcernMembership =
            registry.registerFramedConcernMembership(ctx)
        visitMemberPrefix(ctx.memberPrefix(), framedConcernMembership)
        framedConcernMembership.kind = RequirementConstraintKind.REQUIREMENT
        ParseUtil.addRelatedElement(
            framedConcernMembership,
            visitFramedConcernUsage(ctx.framedConcernUsage()) as Element
        )

        return framedConcernMembership
    }

    private fun visitFramedConcernUsage(ctx: FramedConcernUsageContext?): Element? {
        if (ctx == null) return null

        val concernUsage: ConcernUsage = registry.registerConcernUsage(ctx)
        if (ctx.ownedReferenceSubsetting() != null) {
            ParseUtil.addRelationship(
                concernUsage,
                visitOwnedReferenceSubsetting(ctx.ownedReferenceSubsetting()) as Relationship
            )
            // xtext spec diff
            visitFeatureSpecializationPart(ctx.featureSpecializationPart(), concernUsage)
            visitCalculationBody(ctx.calculationBody(), concernUsage)
        } else {
            ctx.usageExtensionKeyword().forEach { usageExtensionKeywordContext ->
                visitUsageExtensionKeyword(usageExtensionKeywordContext, concernUsage)
            }
            visitConstraintUsageDeclaration(ctx.constraintUsageDeclaration(), concernUsage)
            visitCalculationBody(ctx.calculationBody(), concernUsage)
        }

        return concernUsage
    }

    private fun visitActorMember(ctx: ActorMemberContext?): Element? {
        if (ctx == null) return null

        val actorMembership: ActorMembership = registry.registerActorMembership(ctx)
        visitMemberPrefix(ctx.memberPrefix(), actorMembership)
        ParseUtil.addRelatedElement(actorMembership, visitActorUsage(ctx.actorUsage()) as Element)

        return actorMembership
    }

    private fun visitActorUsage(ctx: ActorUsageContext?): Element? {
        if (ctx == null) return null

        val partUsage: PartUsage = registry.registerPartUsage(ctx)
        ctx.usageExtensionKeyword().forEach { usageExtensionKeywordContext ->
            visitUsageExtensionKeyword(usageExtensionKeywordContext, partUsage)
        }
        visitUsage(ctx.usage(), partUsage)

        return partUsage
    }

    private fun visitStakeholderMember(ctx: StakeholderMemberContext?): Element? {
        if (ctx == null) return null

        val stakeholderMembership: StakeholderMembership = registry.registerStakeholderMembership(ctx)
        visitMemberPrefix(ctx.memberPrefix(), stakeholderMembership)
        ParseUtil.addRelatedElement(stakeholderMembership, visitStakeholderUsage(ctx.stakeholderUsage()) as Element)

        return stakeholderMembership
    }

    private fun visitStakeholderUsage(ctx: StakeholderUsageContext?): Element? {
        if (ctx == null) return null

        val partUsage: PartUsage = registry.registerPartUsage(ctx)
        ctx.usageExtensionKeyword().forEach { usageExtensionKeywordContext ->
            visitUsageExtensionKeyword(usageExtensionKeywordContext, partUsage)
        }
        visitUsage(ctx.usage(), partUsage)

        return partUsage
    }

    private fun visitRequirementUsage(ctx: RequirementUsageContext?): Element? {
        if (ctx == null) return null

        val requirementUsage: RequirementUsage = registry.registerRequirementUsage(ctx)
        visitOccurrenceUsagePrefix(ctx.occurrenceUsagePrefix(), requirementUsage)
        visitConstraintUsageDeclaration(ctx.constraintUsageDeclaration(), requirementUsage)
        visitRequirementBody(ctx.requirementBody(), requirementUsage)

        return requirementUsage
    }

    private fun visitSatisfyRequirementUsage(ctx: SatisfyRequirementUsageContext?): Element? {
        if (ctx == null) return null

        val satisfyRequirementUsage: SatisfyRequirementUsage = registry.registerSatisfyRequirementUsage(ctx)
        visitOccurrenceUsagePrefix(ctx.occurrenceUsagePrefix(), satisfyRequirementUsage)
        satisfyRequirementUsage.isNegated = (ctx.isNegated != null)
        if (ctx.ownedReferenceSubsetting() != null) {
            ParseUtil.addRelationship(
                satisfyRequirementUsage,
                visitOwnedReferenceSubsetting(ctx.ownedReferenceSubsetting()) as Relationship
            )
            visitFeatureSpecializationPart(ctx.featureSpecializationPart(), satisfyRequirementUsage)
        } else {
            visitUsageDeclaration(ctx.usageDeclaration(), satisfyRequirementUsage)
        }
        visitValuePart(ctx.valuePart(), satisfyRequirementUsage)
        if (ctx.satisfactionSubjectMember() != null) {
            ParseUtil.addRelationship(
                satisfyRequirementUsage,
                visitSatisfactionSubjectMember(ctx.satisfactionSubjectMember()) as Relationship
            )
        }
        visitRequirementBody(ctx.requirementBody(), satisfyRequirementUsage)

        return satisfyRequirementUsage
    }

    private fun visitSatisfactionSubjectMember(ctx: SatisfactionSubjectMemberContext?): Element? {
        if (ctx == null) return null

        val subjectMembership: SubjectMembership = registry.registerSubjectMembership(ctx)
        ParseUtil.addRelatedElement(
            subjectMembership,
            visitSatisfactionParameter(ctx.satisfactionParameter()) as Element
        )

        return subjectMembership
    }

    private fun visitSatisfactionParameter(ctx: SatisfactionParameterContext?): Element? {
        if (ctx == null) return null

        val referenceUsage: ReferenceUsage = registry.registerReferenceUsage(ctx)
        ParseUtil.addRelationship(
            referenceUsage,
            visitSatisfactionFeatureValue(ctx.satisfactionFeatureValue()) as Relationship
        )

        return referenceUsage
    }

    private fun visitSatisfactionFeatureValue(ctx: SatisfactionFeatureValueContext?): Element? {
        if (ctx == null) return null

        val featureValue: FeatureValue = registry.registerFeatureValue(ctx)
        ParseUtil.addRelatedElement(
            featureValue,
            visitSatisfactionReferenceExpression(ctx.satisfactionReferenceExpression()) as Element
        )

        return featureValue
    }

    private fun visitSatisfactionReferenceExpression(ctx: SatisfactionReferenceExpressionContext?): Element? {
        if (ctx == null) return null

        val featureReferenceExpression: FeatureReferenceExpression = registry.registerFeatureReferenceExpression(ctx)
        ParseUtil.addRelationship(
            featureReferenceExpression,
            visitFeatureChainMember(ctx.featureChainMember()) as Relationship
        )

        return featureReferenceExpression
    }

    private fun visitConcernDefinition(ctx: ConcernDefinitionContext?): Element? {
        if (ctx == null) return null
        val concernDefinition = registry.registerConcernDefinition(ctx)
        visitOccurrenceDefinitionPrefix(ctx.occurrenceDefinitionPrefix(), concernDefinition)
        visitDefinitionDeclaration(ctx.definitionDeclaration(), concernDefinition)
        visitRequirementBody(ctx.requirementBody(), concernDefinition)
        return concernDefinition
    }

    private fun visitConcernUsage(ctx: ConcernUsageContext?): Element? {
        if (ctx == null) return null
        val concernUsage = registry.registerConcernUsage(ctx)
        visitOccurrenceUsagePrefix(ctx.occurrenceUsagePrefix(), concernUsage)
        visitConstraintUsageDeclaration(ctx.constraintUsageDeclaration(), concernUsage)
        visitRequirementBody(ctx.requirementBody(), concernUsage)
        return concernUsage
    }

    private fun visitCaseDefinition(ctx: CaseDefinitionContext?): Element? {
        if (ctx == null) return null
        val caseDefinition = registry.registerCaseDefinition(ctx)

        visitOccurrenceDefinitionPrefix(ctx.occurrenceDefinitionPrefix(), caseDefinition)
        visitDefinitionDeclaration(ctx.definitionDeclaration(), caseDefinition)
        visitCaseBody(ctx.caseBody(), caseDefinition)

        return caseDefinition
    }

    private fun visitCaseBody(ctx: CaseBodyContext?, type: Type) {
        if (ctx == null) return
        registry.enterNamespace(type)
        ctx.caseBodyItem()?.forEach { caseBodyItemCtx ->
            visitCaseBodyItem(caseBodyItemCtx, type)
        }
        if (ctx.resultExpressionMember() != null) {
            ParseUtil.addRelationship(type, visitResultExpressionMember(ctx.resultExpressionMember()) as Relationship)
        }
        registry.exitNamespace(ctx)
    }

    private fun visitCaseBodyItem(ctx: CaseBodyItemContext?, type: Type) {
        if (ctx == null) return
        when {
            ctx.calculationBodyItem() != null -> visitCalculationBodyItem(ctx.calculationBodyItem(), type)
            ctx.subjectMember() != null -> ParseUtil.addRelationship(
                type,
                visitSubjectMember(ctx.subjectMember()) as Relationship
            )

            ctx.actorMember() != null -> ParseUtil.addRelationship(
                type,
                visitActorMember(ctx.actorMember()) as Relationship
            )

            ctx.objectiveMember() != null -> ParseUtil.addRelationship(
                type,
                visitObjectiveMember(ctx.objectiveMember()) as Relationship
            )

            else -> throw ParsingException("CaseBodyItem", ctx, registry.file.name)
        }
    }

    private fun visitObjectiveMember(ctx: ObjectiveMemberContext?): Element? {
        if (ctx == null) return null
        val objectiveMembership = registry.registerObjectiveMembership(ctx)

        visitMemberPrefix(ctx.memberPrefix(), objectiveMembership)
        ParseUtil.addRelatedElement(
            objectiveMembership,
            visitObjectiveRequirementUsage(ctx.objectiveRequirementUsage())!!
        )

        return objectiveMembership
    }

    private fun visitObjectiveRequirementUsage(ctx: ObjectiveRequirementUsageContext?): Element? {
        if (ctx == null) return null
        val objectiveRequirementUsage = registry.registerRequirementUsage(ctx)

        ctx.usageExtensionKeyword().forEach { usageExtensionKeywordCtx ->
            visitUsageExtensionKeyword(usageExtensionKeywordCtx, objectiveRequirementUsage)
        }
        visitConstraintUsageDeclaration(ctx.constraintUsageDeclaration(), objectiveRequirementUsage)
        visitRequirementBody(ctx.requirementBody(), objectiveRequirementUsage)

        return objectiveRequirementUsage
    }

    private fun visitCaseUsage(ctx: CaseUsageContext?): Element? {
        if (ctx == null) return null
        val caseUsage = registry.registerCaseUsage(ctx)
        visitOccurrenceUsagePrefix(ctx.occurrenceUsagePrefix(), caseUsage)
        visitActionUsageDeclaration(ctx.actionUsageDeclaration(), caseUsage)
        visitCaseBody(ctx.caseBody(), caseUsage)
        return caseUsage
    }

    private fun visitAnalysisCaseDefinition(ctx: AnalysisCaseDefinitionContext?): Element? {
        if (ctx == null) return null
        val analysisCaseDefinition = registry.registerAnalysisCaseDefinition(ctx)
        visitOccurrenceDefinitionPrefix(ctx.occurrenceDefinitionPrefix(), analysisCaseDefinition)
        visitDefinitionDeclaration(ctx.definitionDeclaration(), analysisCaseDefinition)
        visitCaseBody(ctx.caseBody(), analysisCaseDefinition)
        return analysisCaseDefinition
    }

    private fun visitAnalysisCaseUsage(ctx: AnalysisCaseUsageContext?): Element? {
        if (ctx == null) return null
        val analysisCaseUsage = registry.registerAnalysisCaseUsage(ctx)
        visitOccurrenceUsagePrefix(ctx.occurrenceUsagePrefix(), analysisCaseUsage)
        visitActionUsageDeclaration(ctx.actionUsageDeclaration(), analysisCaseUsage)
        visitCaseBody(ctx.caseBody(), analysisCaseUsage)
        return analysisCaseUsage
    }

    private fun visitVerificationCaseDefinition(ctx: VerificationCaseDefinitionContext?): Element? {
        if (ctx == null) return null
        val verificationCaseDefinition = registry.registerVerificationCaseDefinition(ctx)
        visitOccurrenceDefinitionPrefix(ctx.occurrenceDefinitionPrefix(), verificationCaseDefinition)
        visitDefinitionDeclaration(ctx.definitionDeclaration(), verificationCaseDefinition)
        visitCaseBody(ctx.caseBody(), verificationCaseDefinition)
        return verificationCaseDefinition
    }

    private fun visitVerificationCaseUsage(ctx: VerificationCaseUsageContext?): Element? {
        if (ctx == null) return null
        val verificationCaseUsage = registry.registerVerificationCaseUsage(ctx)
        visitOccurrenceUsagePrefix(ctx.occurrenceUsagePrefix(), verificationCaseUsage)
        visitActionUsageDeclaration(ctx.actionUsageDeclaration(), verificationCaseUsage)
        visitCaseBody(ctx.caseBody(), verificationCaseUsage)
        return verificationCaseUsage
    }

    private fun visitRequirementVerificationMember(ctx: RequirementVerificationMemberContext?): Element? {
        if (ctx == null) return null
        val requirementVerificationMemberShip = registry.registerRequirementVerificationMembership(ctx)
        visitMemberPrefix(ctx.memberPrefix(), requirementVerificationMemberShip)
        requirementVerificationMemberShip.kind = RequirementConstraintKind.REQUIREMENT //TODO need check
        visitRequirementVerificationUsage(ctx.requirementVerificationUsage())?.let {
            requirementVerificationMemberShip.ownedRelatedElement.add(
                it
            )
        }
        return requirementVerificationMemberShip
    }

    private fun visitRequirementVerificationUsage(ctx: RequirementVerificationUsageContext?): Element? {
        if (ctx == null) return null
        val requirementUsage = registry.registerRequirementUsage(ctx)
        ctx.ownedReferenceSubsetting()?.let {
            ParseUtil.addRelationship(requirementUsage, visitOwnedReferenceSubsetting(ctx.ownedReferenceSubsetting()) as Relationship)
        }
        ctx.featureSpecialization()?.forEach { featureSpecializationContext ->
            visitFeatureSpecialization(featureSpecializationContext, requirementUsage)
        }
        ctx.usageExtensionKeyword()?.forEach { usageExtensionKeywordContext ->
            visitUsageExtensionKeyword(usageExtensionKeywordContext, requirementUsage)
        }
        ctx.constraintUsageDeclaration()?.let {
            visitConstraintUsageDeclaration(ctx.constraintUsageDeclaration(), requirementUsage)
        }
        visitRequirementBody(ctx.requirementBody(), requirementUsage)
        return requirementUsage
    }

    private fun visitUseCaseDefinition(ctx: UseCaseDefinitionContext?): Element? {
        if (ctx == null) return null
        val useCaseDefinition = registry.registerUseCaseDefinition(ctx)
        visitOccurrenceDefinitionPrefix(ctx.occurrenceDefinitionPrefix(), useCaseDefinition)
        visitDefinitionDeclaration(ctx.definitionDeclaration(), useCaseDefinition)
        visitCaseBody(ctx.caseBody(), useCaseDefinition)
        return useCaseDefinition
    }

    private fun visitUseCaseUsage(ctx: UseCaseUsageContext?): Element? {
        if (ctx == null) return null
        val useCaseUsage = registry.registerUseCaseUsage(ctx)
        visitOccurrenceUsagePrefix(ctx.occurrenceUsagePrefix(), useCaseUsage)
        visitActionUsageDeclaration(ctx.actionUsageDeclaration(), useCaseUsage)
        visitCaseBody(ctx.caseBody(), useCaseUsage)
        return useCaseUsage
    }

    private fun visitIncludeUseCaseUsage(ctx: IncludeUseCaseUsageContext?): Element? {
        if (ctx == null) return null
        val includeUseCaseUsage = registry.registerIncludeUseCaseUsage(ctx)
        visitOccurrenceUsagePrefix(ctx.occurrenceUsagePrefix(), includeUseCaseUsage)
        if (ctx.ownedReferenceSubsetting() != null) {
            ParseUtil.addRelationship(
                includeUseCaseUsage,
                visitOwnedReferenceSubsetting(ctx.ownedReferenceSubsetting()) as Relationship
            )
            if (ctx.featureSpecializationPart() != null) visitFeatureSpecializationPart(
                ctx.featureSpecializationPart(),
                includeUseCaseUsage
            )
        } else if (ctx.usageDeclaration() != null) visitUsageDeclaration(ctx.usageDeclaration(), includeUseCaseUsage)
        if (ctx.valuePart() != null) visitValuePart(ctx.valuePart(), includeUseCaseUsage)
        visitCaseBody(ctx.caseBody(), includeUseCaseUsage)
        return includeUseCaseUsage
    }

    private fun visitViewDefinition(ctx: ViewDefinitionContext?): Element? {
        if (ctx == null) return null
        val viewDefinition = registry.registerViewDefinition(ctx)
        visitOccurrenceDefinitionPrefix(ctx.occurrenceDefinitionPrefix(), viewDefinition)
        visitDefinitionDeclaration(ctx.definitionDeclaration(), viewDefinition)
        visitViewDefinitionBody(ctx.viewDefinitionBody(), viewDefinition)
        return viewDefinition
    }

    private fun visitViewDefinitionBody(ctx: ViewDefinitionBodyContext?, viewDefinition: ViewDefinition) {
        if (ctx == null) return
        registry.enterNamespace(viewDefinition)
        ctx.viewDefinitionBodyItem().forEach { viewDefinitionBodyItemCtx ->
            visitViewDefinitionBodyItem(viewDefinitionBodyItemCtx, viewDefinition)
        }
        registry.exitNamespace(ctx)
    }

    private fun visitViewDefinitionBodyItem(
        ctx: ViewDefinitionBodyItemContext?,
        viewDefinition: ViewDefinition
    ) {
        if (ctx == null) return
        when {
            ctx.definitionBodyItem() != null -> visitDefinitionBodyItem(ctx.definitionBodyItem(), viewDefinition)
            ctx.elementFilterMember() != null -> ParseUtil.addRelationship(
                viewDefinition,
                visitElementFilterMember(ctx.elementFilterMember()) as Relationship
            )

            ctx.viewRenderingMember() != null -> ParseUtil.addRelationship(
                viewDefinition,
                visitViewRenderingMember(ctx.viewRenderingMember()) as Relationship
            )
        }
    }

    private fun visitViewRenderingMember(ctx: ViewRenderingMemberContext?): Element? {
        if (ctx == null) return null
        val viewRenderingMembership = registry.registerViewRenderingMembership(ctx)
        visitViewRenderingUsage(ctx.viewRenderingUsage())?.let {
            ParseUtil.addRelatedElement(
                viewRenderingMembership,
                it
            )
        }
        return viewRenderingMembership
    }

    private fun visitViewRenderingUsage(ctx: ViewRenderingUsageContext?): Element? {
        if (ctx == null) return null
        val renderingUsage = registry.registerRenderingUsage(ctx)
        visitOwnedReferenceSubsetting(ctx.ownedReferenceSubsetting())?.let {
            ParseUtil.addRelationship(
                renderingUsage,
                it as Relationship
            )
        }
        ctx.featureSpecialization().forEach { featureSpecializationCtx ->
            visitFeatureSpecialization(featureSpecializationCtx, renderingUsage)
        }
        when {
            ctx.usageExtensionKeyword() != null -> ctx.usageExtensionKeyword().forEach { usageExtensionKetwordCtx ->
                visitUsageExtensionKeyword(usageExtensionKetwordCtx, renderingUsage)
            }

            ctx.usageBody() != null -> visitUsageBody(ctx.usageBody(), renderingUsage)
        }
        visitUsage(ctx.usage(), renderingUsage)
        return renderingUsage
    }

    private fun visitViewUsage(ctx: ViewUsageContext?): Element? {
        if (ctx == null) return null
        val viewUsage = registry.registerViewUsage(ctx)
        visitOccurrenceUsagePrefix(ctx.occurrenceUsagePrefix(), viewUsage)
        if (ctx.usageDeclaration() != null) visitUsageDeclaration(ctx.usageDeclaration(), viewUsage)
        if (ctx.valuePart() != null) visitValuePart(ctx.valuePart(), viewUsage)
        visitViewBody(ctx.viewBody(), viewUsage)
        return viewUsage
    }

    private fun visitViewBody(ctx: ViewBodyContext?, viewUsage: ViewUsage) {
        if (ctx == null) return
        registry.enterNamespace(viewUsage)
        ctx.viewBodyItem().forEach { viewBodyItemCtx ->
            visitViewBodyItem(viewBodyItemCtx, viewUsage)
        }
        registry.exitNamespace(ctx)
    }

    private fun visitViewBodyItem(ctx: ViewBodyItemContext?, viewUsage: ViewUsage) {
        if (ctx == null) return
        when {
            ctx.definitionBodyItem() != null -> visitDefinitionBodyItem(ctx.definitionBodyItem(), viewUsage)
            ctx.elementFilterMember() != null -> ParseUtil.addRelationship(
                viewUsage,
                visitElementFilterMember(ctx.elementFilterMember()) as Relationship
            )

            ctx.expose() != null -> ParseUtil.addRelationship(viewUsage, visitExpose(ctx.expose()) as Relationship)
            ctx.viewRenderingMember() != null -> ParseUtil.addRelationship(
                viewUsage,
                visitViewRenderingMember(ctx.viewRenderingMember()) as Relationship
            )
        }
    }

    private fun visitExposePrefix(ctx: ExposePrefixContext?, expose: Expose) {
        if (ctx == null) return
        if (ctx.visibilityIndicator() != null) {
            expose.visibility = SysMLV2ParseUtil.visibilityFromStr(ctx.visibilityIndicator().text)
        } else {
            expose.visibility = VisibilityKind.PUBLIC
        }
    }

    private fun visitExpose(ctx: ExposeContext?): Element? {
        if (ctx == null) return null
        when {
            ctx.membershipExpose() != null -> {
                val membershipExpose = registry.registerMembershipExpose(ctx)
                visitMembershipExpose(ctx.membershipExpose(), membershipExpose)
                visitRelationshipBody(ctx.relationshipBody(), membershipExpose)
                return membershipExpose
            }

            ctx.namespaceExpose() != null -> {
                val namespaceExpose = registry.registerNamespaceExpose(ctx)
                visitNamespaceExpose(ctx.namespaceExpose(), namespaceExpose)
                visitRelationshipBody(ctx.relationshipBody(), namespaceExpose)
                return namespaceExpose
            }
        }
        return null
    }

    private fun visitMembershipExpose(ctx: MembershipExposeContext?, membershipExpose: MembershipExpose) {
        if (ctx == null) return
        visitExposePrefix(ctx.exposePrefix(), membershipExpose)
        visitImportedMembership(ctx.importedMembership(), membershipExpose)
    }

    private fun visitNamespaceExpose(ctx: NamespaceExposeContext?, namespaceExpose: NamespaceExpose) {
        if (ctx == null) return
        visitExposePrefix(ctx.exposePrefix(), namespaceExpose)
        when {
            ctx.importedNamespace() != null -> visitImportedNamespace(ctx.importedNamespace(), namespaceExpose)
            ctx.filterPackage() != null -> visitFilterPackage(ctx.filterPackage())?.let {
                namespaceExpose.ownedRelatedElement.add(
                    it
                )
            }
        }
    }

    private fun visitViewpointDefinition(ctx: ViewpointDefinitionContext?): Element? {
        if (ctx == null) return null
        val viewpointDefinition = registry.registerViewpointDefinition(ctx)
        visitOccurrenceDefinitionPrefix(ctx.occurrenceDefinitionPrefix(), viewpointDefinition)
        visitDefinitionDeclaration(ctx.definitionDeclaration(), viewpointDefinition)
        visitRequirementBody(ctx.requirementBody(), viewpointDefinition)
        return viewpointDefinition
    }

    private fun visitViewpointUsage(ctx: ViewpointUsageContext?): Element? {
        if (ctx == null) return null
        val viewpointUsage = registry.registerViewpointUsage(ctx)
        visitOccurrenceUsagePrefix(ctx.occurrenceUsagePrefix(), viewpointUsage)
        visitConstraintUsageDeclaration(ctx.constraintUsageDeclaration(), viewpointUsage)
        visitRequirementBody(ctx.requirementBody(), viewpointUsage)
        return viewpointUsage
    }

    private fun visitRenderingDefinition(ctx: RenderingDefinitionContext?): Element? {
        if (ctx == null) return null
        val renderingDefinition = registry.registerRenderingDefinition(ctx)
        visitOccurrenceDefinitionPrefix(ctx.occurrenceDefinitionPrefix(), renderingDefinition)
        visitDefinition(ctx.definition(), renderingDefinition)
        return renderingDefinition
    }

    private fun visitRenderingUsageKeyword(ctx: RenderingUsageKeywordContext?): Element? {
        TODO()
    }

    private fun visitRenderingUsage(ctx: RenderingUsageContext?): Element? {
        if (ctx == null) return null
        val renderingUsage = registry.registerRenderingUsage(ctx)
        visitOccurrenceUsagePrefix(ctx.occurrenceUsagePrefix(), renderingUsage)
        visitUsage(ctx.usage(), renderingUsage)
        return renderingUsage
    }

    override fun visitExpressionBody(ctx: ExpressionBodyContext?): Element? {
        if (ctx == null) return null

        val expression = registry.registerExpression(ctx)
        visitCalculationBody(ctx.calculationBody(), expression)
        return expression
    }

}