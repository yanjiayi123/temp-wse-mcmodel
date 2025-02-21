package org.wse.modelcopilot.util.text2modelparser.sysmlv2

import org.antlr.v4.runtime.CharStreams
import org.antlr.v4.runtime.CommonTokenStream
import org.antlr.v4.runtime.DefaultErrorStrategy
import org.wse.modelcopilot.metamodel.generated.kerml.elements.Element
import org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.*
import org.wse.modelcopilot.metamodel.generated.kerml.elements.*
import org.wse.modelcopilot.metamodel.generated.kerml.elements.Annotation
import org.wse.modelcopilot.metamodel.generated.sysmlv2.elements.impl.*
import org.wse.modelcopilot.text2modelparser.SysmlParserBaseVisitor
import org.wse.modelcopilot.text2modelparser.SysmlParserLexer
import org.wse.modelcopilot.text2modelparser.SysmlParserParser
import org.wse.modelcopilot.text2modelparser.SysmlParserParser.AliasMemberContext
import org.wse.modelcopilot.text2modelparser.SysmlParserParser.ArgumentListContext
import org.wse.modelcopilot.text2modelparser.SysmlParserParser.BodyExpressionContext
import org.wse.modelcopilot.text2modelparser.SysmlParserParser.DefinitionMemberContext
import org.wse.modelcopilot.text2modelparser.SysmlParserParser.ElementFilterMemberContext
import org.wse.modelcopilot.text2modelparser.SysmlParserParser.ExpressionBodyMemberContext
import org.wse.modelcopilot.text2modelparser.SysmlParserParser.FeatureChainMemberContext
import org.wse.modelcopilot.text2modelparser.SysmlParserParser.FunctionReferenceContext
import org.wse.modelcopilot.text2modelparser.SysmlParserParser.FunctionReferenceExpressionContext
import org.wse.modelcopilot.text2modelparser.SysmlParserParser.FunctionReferenceMemberContext
import org.wse.modelcopilot.text2modelparser.SysmlParserParser.ImportRuleContext
import org.wse.modelcopilot.text2modelparser.SysmlParserParser.MetadataBodyUsageMemberContext
import org.wse.modelcopilot.text2modelparser.SysmlParserParser.PackageMemberContext
import org.wse.modelcopilot.text2modelparser.SysmlParserParser.ReferenceTypingContext
import org.wse.modelcopilot.text2modelparser.SysmlParserParser.SequenceExpressionContext
import org.wse.modelcopilot.util.text2modelparser.exceptions.ParsingException

class SysmlVisitor : SysmlParserBaseVisitor<Element?>() {

    private val registry = SysmlRegistry()

    fun parse(file: SysmlFile, errorListener: MyErrorListener): Element? {
        val lexer = SysmlParserLexer(CharStreams.fromString(file.content))
        val tokens = CommonTokenStream(lexer)
        val parser = SysmlParserParser(tokens)

        // 错误监听
        parser.removeErrorListeners()
        parser.addErrorListener(errorListener)
        parser.errorHandler= DefaultErrorStrategy()

        val root = parser.root()
        if (errorListener.errors.isNotEmpty()){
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

    override fun visitRootNamespace(ctx: SysmlParserParser.RootNamespaceContext?): Element? {
        if (ctx == null) return null

        // 如果已有顶层命名空间则不创建
        val namespace = registry.curNamespace ?: registry.registerNamespace().also {
            registry.curNamespace = it
        }

        ctx.packageBodyElement().forEach { packageBodyElementContext ->
            SysmlParseUtil.addRelationship(namespace, visitPackageBodyElement(packageBodyElementContext) as Relationship)
        }

        registry.createMapForScope() // 为顶层scope创建按名称索引的map
        return namespace
    }

    fun visitMemberPrefix(ctx: SysmlParserParser.MemberPrefixContext?, membership: Membership) {
        if (ctx?.visibilityIndicator() != null) {
            membership.visibility = SysmlParseUtil.visibilityFromStr(ctx.visibilityIndicator().text)
        } else {
            membership.visibility = VisibilityKind.PUBLIC
        }
    }

    fun visitIdentification(ctx: SysmlParserParser.IdentificationContext?, element: Element) {
        if (ctx == null) return

        ctx.declaredShortName?.let { element.declaredShortName = ctx.declaredShortName.text }
        ctx.declaredName?.let { element.declaredName = ctx.declaredName.text }
    }

    override fun visitName(ctx: SysmlParserParser.NameContext?): Element? {
        return super.visitName(ctx)
    }

    fun visitRelationshipBody(ctx: SysmlParserParser.RelationshipBodyContext?, relationship: Relationship) {
        if (ctx == null) return
        ctx.ownedAnnotation().forEach { ownedAnnotationContext ->
            visitOwnedAnnotation(ownedAnnotationContext)?.let { SysmlParseUtil.addRelationship(relationship, it as Relationship) }
        }
    }

    override fun visitQualifiedName(ctx: SysmlParserParser.QualifiedNameContext?): Element? {
        return super.visitQualifiedName(ctx)
    }

    override fun visitQualification(ctx: SysmlParserParser.QualificationContext?): Element? {
        return super.visitQualification(ctx)
    }

    override fun visitDependency(ctx: SysmlParserParser.DependencyContext?): Element? {
        if(ctx == null) return null
        val dependency = registry.registerDependency()
        ctx.prefixMetadataAnnotation().forEach { prefixMetadataAnnotationContext ->
            SysmlParseUtil.addRelationship(dependency, visitPrefixMetadataAnnotation(prefixMetadataAnnotationContext) as Relationship)
        }
        visitDependencyDeclaration(ctx.dependencyDeclaration(),dependency)
        visitRelationshipBody(ctx.relationshipBody(),dependency)
        return dependency
    }

    fun visitDependencyDeclaration(ctx: SysmlParserParser.DependencyDeclarationContext?,dependency:Dependency) {
        if(ctx==null) return
        if(ctx.identification() !=null) visitIdentification(ctx.identification(),dependency)
        //todo
        ctx.client.forEach { qualifiedNameContext ->
            registry.addReferenceAssignment(
                ReferenceAssignment(
                    dependency,
                    "client",
                    qualifiedNameContext.text,
                    Element::class
                )
            )
        }
        ctx.supplier.forEach { qualifiedNameContext ->
            registry.addReferenceAssignment(
                ReferenceAssignment(
                    dependency,
                    "supplier",
                    qualifiedNameContext.text,
                    Element::class
                )
            )
        }
//        ctx.qualifiedName().forEach { qualifiedNameContext ->
//            dependency.client.add()
//        }
    }

    override fun visitAnnotation(ctx: SysmlParserParser.AnnotationContext?): Element? {
        if(ctx==null) return null
        val annotation = registry.registerAnnotation()
        registry.addReferenceAssignment(
            ReferenceAssignment(
                annotation,
                "annotatedElement",
                ctx.qualifiedName().text,
                Element::class
            )
        )
        //annotation.annotatedElement.declaredName = ctx!!.qualifiedName().text // TODO 仅命名未处理
        return annotation
    }

    override fun visitOwnedAnnotation(ctx: SysmlParserParser.OwnedAnnotationContext?): Element? {
        val annotation = registry.registerAnnotation()
        SysmlParseUtil.addRelatedElement(annotation, visitAnnotatingElement(ctx!!.annotatingElement())!!)
        return annotation
    }

    override fun visitAnnotatingMember(ctx: SysmlParserParser.AnnotatingMemberContext?): Element? {
        val owningMembership = registry.registerOwningMembership()
        SysmlParseUtil.addRelatedElement(owningMembership, visitAnnotatingElement(ctx!!.annotatingElement())!!)
        return owningMembership
    }

    override fun visitAnnotatingElement(ctx: SysmlParserParser.AnnotatingElementContext?): Element? {
        if (ctx == null) return null
        return when {
            ctx.comment() != null -> visitComment(ctx.comment())
            ctx.documentation() != null -> visitDocumentation(ctx.documentation())
            ctx.textualRepresentation() != null -> visitTextualRepresentation(ctx.textualRepresentation())
            ctx.metadataUsage() != null -> visitMetadataUsage(ctx.metadataUsage())
            else -> throw ParsingException("AnnotatingElement", ctx.start.line)
        }
    }

    override fun visitComment(ctx: SysmlParserParser.CommentContext?): Element? {
        if (ctx == null) return null
        val comment = registry.registerComment()

        ctx.identification()?.let { visitIdentification(it, comment) }
        ctx.ownedRelationship?.forEach {
            SysmlParseUtil.addRelationship(comment, visitAnnotation(it) as Relationship)
        }
        ctx.locale?.let { comment.locale = it.text }
        comment.body = ctx.body.text
        return comment
    }

    override fun visitDocumentation(ctx: SysmlParserParser.DocumentationContext?): Element? {
        if (ctx == null) return null
        val documentation = registry.registerDocumentation()

        ctx.identification()?.let { visitIdentification(it, documentation) }
        ctx.locale?.let { documentation.locale = it.text }
        documentation.body = ctx.body.text
        return documentation
    }

    override fun visitTextualRepresentation(ctx: SysmlParserParser.TextualRepresentationContext?): Element? {
        if (ctx == null) return null
        val textualRepresentation = registry.registerTextualRepresentation()

        ctx.identification()?.let { visitIdentification(it, textualRepresentation) }
        textualRepresentation.language = ctx.language.text
        textualRepresentation.body = ctx.body.text
        return textualRepresentation
    }

    override fun visitMetadataDefinition(ctx: SysmlParserParser.MetadataDefinitionContext?): Element? {
        if (ctx == null) return null
        val metadataDefinition = registry.registerMetadataDefinition()

        if (ctx.isAbstract != null) metadataDefinition.isAbstract = true
        ctx.definitionExtensionKeyword().forEach { definitionExtensionKeywordCtx ->
            visitDefinitionExtensionKeyword(definitionExtensionKeywordCtx, metadataDefinition)
        }
        visitDefinition(ctx.definition(), metadataDefinition)
        return metadataDefinition
    }

    override fun visitMetadataTyping(ctx: SysmlParserParser.MetadataTypingContext?): Element? {
        if(ctx==null) return null
        val featureTyping = registry.registerFeatureTyping()
        registry.addReferenceAssignment(
            ReferenceAssignment(
                featureTyping,
                "type",
                ctx.qualifiedName().text,
                Metadata::class
            )
        )
        return featureTyping
    }

    override fun visitMetadataUsage(ctx: SysmlParserParser.MetadataUsageContext?): Element? {
        if (ctx == null) return null
        val metadataUsage = registry.registerMetadataUsage()

        ctx.usageExtensionKeyword().forEach {
            visitUsageExtensionKeyword(it, metadataUsage)
        }
        visitMetadataUsageDeclaration(ctx.metadataUsageDeclaration(), metadataUsage)
        ctx.ownedRelationship.forEach {
            SysmlParseUtil.addRelationship(metadataUsage, visitAnnotation(it) as Relationship)
        }
        visitMetadataBody(ctx.metadataBody(), metadataUsage)

        return metadataUsage
    }

    fun visitMetadataUsageDeclaration(ctx: SysmlParserParser.MetadataUsageDeclarationContext?, metadataUsage: MetadataUsage) {
        if (ctx == null) return
        if (ctx.identification() != null) visitIdentification(ctx.identification(), metadataUsage)
        SysmlParseUtil.addRelationship(metadataUsage, visitMetadataTyping(ctx.metadataTyping()) as Relationship)
    }

    fun visitMetadataBody(ctx: SysmlParserParser.MetadataBodyContext?, usage: Usage) {
        if (ctx != null && ctx.children.size > 0) {
            registry.enterNamespace(usage)
            ctx.children.forEach {
                SysmlParseUtil.addRelationship(usage,  when (it) {
                    is DefinitionMemberContext -> visitDefinitionMember(it)
                    is MetadataBodyUsageMemberContext -> visitMetadataBodyUsageMember(it)
                    is AliasMemberContext -> visitAliasMember(it)
                    is ImportRuleContext -> visitImportRule(it)
                    else -> throw ParsingException("MetadataBody", ctx.start.line)
                } as Relationship)
            }
            registry.exitNamespace()
        }
    }

    override fun visitMetadataBodyUsage(ctx: SysmlParserParser.MetadataBodyUsageContext?): Element? {
        val referenceUsage = registry.registerReferenceUsage()
        SysmlParseUtil.addRelationship(referenceUsage, visitOwnedRedefinition(ctx!!.ownedRedefinition()) as Relationship)
        ctx.featureSpecializationPart()?.let { visitFeatureSpecializationPart(it, referenceUsage) }
        ctx.valuePart()?.let { visitValuePart(it, referenceUsage) }
        visitMetadataBody(ctx.metadataBody(), referenceUsage)
        return referenceUsage
    }

    override fun visitMetadataBodyUsageMember(ctx: SysmlParserParser.MetadataBodyUsageMemberContext?): Element? {
        if (ctx == null) return null
        val featureMembership = registry.registerFeatureMembership()
        SysmlParseUtil.addRelatedElement(featureMembership, visitMetadataBodyUsage(ctx.metadataBodyUsage())!!)
        return featureMembership
    }

    override fun visitPrefixMetadataMember(ctx: SysmlParserParser.PrefixMetadataMemberContext?): Element? {
        if (ctx == null) return null
        val owningMembership = registry.registerOwningMembership()
        SysmlParseUtil.addRelatedElement(owningMembership, visitPrefixMetadataUsage(ctx.prefixMetadataUsage()) as Element)
        return owningMembership
    }

    override fun visitPrefixMetadataUsage(ctx: SysmlParserParser.PrefixMetadataUsageContext?): Element? {
        if (ctx == null) return null
        val metadataUsage: MetadataUsage = registry.registerMetadataUsage()
        SysmlParseUtil.addRelationship(metadataUsage, visitMetadataTyping(ctx.metadataTyping()) as Relationship)
        return metadataUsage
    }
    fun visitPrefixMetadataAnnotation(ctx: SysmlParserParser.PrefixMetadataAnnotationContext?,annotation:Annotation) {
        if(ctx==null) return
        visitPrefixMetadataUsage((ctx.prefixMetadataUsage()))?.let { SysmlParseUtil.addRelatedElement(annotation, it) }
    }

    override fun visitPackage(ctx: SysmlParserParser.PackageContext?): Element? {
        val packageElement = registry.registerPackage()
        ctx!!.prefixMetadataMember().forEach {
            SysmlParseUtil.addRelationship(packageElement, visitPrefixMetadataMember(it) as Relationship)
        }
        visitPackageDeclaration(ctx.packageDeclaration(), packageElement)
        visitPackageBody(ctx.packageBody(), packageElement)

        return packageElement
    }

    override fun visitLibraryPackage(ctx: SysmlParserParser.LibraryPackageContext?): Element? {
        if (ctx == null) return null
        val libraryPackage = registry.registerLibraryPackage()

        if (ctx.isStandard != null) {
            libraryPackage.isStandard = true
        }
        ctx.prefixMetadataMember().forEach { prefixMetadataMemberCtx ->
            SysmlParseUtil.addRelationship(libraryPackage, visitPrefixMetadataMember(prefixMetadataMemberCtx) as Relationship)
        }
        visitPackageDeclaration(ctx.packageDeclaration(), libraryPackage)
        visitPackageBody(ctx.packageBody(), libraryPackage)

        return libraryPackage
    }

    fun visitPackageDeclaration(ctx: SysmlParserParser.PackageDeclarationContext?, packageElement: Package) {
        if (ctx?.identification() != null) {
            visitIdentification(ctx.identification(), packageElement)
        }
    }

    fun visitPackageBody(ctx: SysmlParserParser.PackageBodyContext?, packageElement: Package) {
        if (ctx == null) return

        registry.enterNamespace(packageElement)
        ctx.children.forEach {
            when (it) {
                is PackageMemberContext -> SysmlParseUtil.addRelationship(packageElement, visitPackageMember(it) as Relationship)
                is ElementFilterMemberContext -> SysmlParseUtil.addRelationship(packageElement, visitElementFilterMember(it) as Relationship)
                is AliasMemberContext -> SysmlParseUtil.addRelationship(packageElement, visitAliasMember(it) as Relationship)
                is ImportRuleContext -> SysmlParseUtil.addRelationship(packageElement, visitImportRule(it) as Relationship)
            }
        }
        registry.exitNamespace()
    }

    override fun visitPackageBodyElement(ctx: SysmlParserParser.PackageBodyElementContext?): Element? {
        if (ctx == null) return null

        return when {
            ctx.packageMember() != null -> visitPackageMember(ctx.packageMember())
            ctx.elementFilterMember() != null -> visitElementFilterMember(ctx.elementFilterMember())
            ctx.aliasMember() != null -> visitAliasMember(ctx.aliasMember())
            ctx.importRule() != null -> visitImportRule(ctx.importRule())
            else -> throw ParsingException("PackageBodyElement")
        }
    }

    override fun visitPackageMember(ctx: SysmlParserParser.PackageMemberContext?): Element? {
        if (ctx == null) return null

        val owningMembership = registry.registerOwningMembership()

        visitMemberPrefix(ctx.memberPrefix(), owningMembership)
        visitDefinitionElement(ctx.definitionElement())?.let { SysmlParseUtil.addRelatedElement(owningMembership, it) }
        visitUsageElement(ctx.usageElement())?.let { SysmlParseUtil.addRelatedElement(owningMembership, it) }

        return owningMembership
    }

    override fun visitElementFilterMember(ctx: SysmlParserParser.ElementFilterMemberContext?): Element? {
        if(ctx==null) return null
        val elementFilterMember = registry.registerElementFilterMembership()
        visitMemberPrefix(ctx.memberPrefix(),elementFilterMember)
        visitOwnedExpression(ctx.ownedExpression())?.let { SysmlParseUtil.addRelatedElement(elementFilterMember, it) }
        return elementFilterMember
    }

    override fun visitAliasMember(ctx: SysmlParserParser.AliasMemberContext?): Element? {
        if(ctx==null) return null
        val membership = registry.registerMembership()
        visitMemberPrefix(ctx.memberPrefix(),membership)
        membership.memberShortName=ctx.memberShortName.text
        membership.memberName=ctx.memberName.text
        registry.addReferenceAssignment(
            ReferenceAssignment(
                membership,
                "memberElement",
                ctx.qualifiedName().text,
                Element::class
            )
        )
        visitRelationshipBody(ctx.relationshipBody(),membership)
        return membership
    }

    fun visitImportPrefix(ctx: SysmlParserParser.ImportPrefixContext?, importElement: Import) {
        if (ctx == null) return
        if (ctx.visibilityIndicator() != null) {
            importElement.visibility = SysmlParseUtil.visibilityFromStr(ctx.visibilityIndicator().text)
        } else {
            importElement.visibility = VisibilityKind.PUBLIC
        }
        if (ctx.isImportAll != null) {
            importElement.isImportAll = true
        }
    }

    override fun visitImportRule(ctx: SysmlParserParser.ImportRuleContext?): Element? {
        if (ctx == null) return null
        val importElement = if (ctx.membershipImport() != null) {
            visitMembershipImport(ctx.membershipImport())
        } else {
            visitNamespaceImport(ctx.namespaceImport())
        }
        visitRelationshipBody(ctx.relationshipBody(), importElement as Import)
        return importElement
    }

    override fun visitMembershipImport(ctx: SysmlParserParser.MembershipImportContext?): Element? {
        val membershipImport = registry.registerMembershipImport()
        visitImportPrefix(ctx!!.importPrefix(), membershipImport)
        visitImportedMembership(ctx.importedMembership(), membershipImport)
        return membershipImport
    }

    fun visitImportedMembership(ctx: SysmlParserParser.ImportedMembershipContext?, membershipImport: MembershipImport) {
        registry.addReferenceAssignment(
            ReferenceAssignment(
                membershipImport,
                "importedMembership",
                ctx!!.qualifiedName().text,
                Membership::class
            )
        )
        //membershipImport.importedMembership.declaredName = ctx!!.qualifiedName().text // TODO 仅命名未处理
        if (ctx.isRecursive != null) membershipImport.isRecursive = true
    }

    override fun visitNamespaceImport(ctx: SysmlParserParser.NamespaceImportContext?): Element? {
        val namespaceImport = registry.registerNamespaceImport()
        visitImportPrefix(ctx!!.importPrefix(), namespaceImport)
        if (ctx.importedNamespace() != null) {
            visitImportedNamespace(ctx.importedNamespace(), namespaceImport)
        } else {
            SysmlParseUtil.addRelatedElement(namespaceImport, visitFilterPackage(ctx.filterPackage())!!)
        }
        return namespaceImport
    }

    fun visitImportedNamespace(ctx: SysmlParserParser.ImportedNamespaceContext?, namespaceImport: NamespaceImport) {
        registry.addReferenceAssignment(
            ReferenceAssignment(
                namespaceImport,
                "importedNamespace",
                ctx!!.qualifiedName().text,
                Namespace::class
            )
        )
        //namespaceImport.importedNamespace.declaredName = ctx!!.qualifiedName().text // TODO 仅命名未处理
        if (ctx.isRecursive != null) namespaceImport.isRecursive = true
    }

    override fun visitFilterPackage(ctx: SysmlParserParser.FilterPackageContext?): Element? {
        val filterPackage = registry.registerPackage()
        SysmlParseUtil.addRelationship(filterPackage, visitFilterPackageImport(ctx!!.filterPackageImport()) as Relationship)
        ctx.filterPackageMember().forEach {
            SysmlParseUtil.addRelationship(filterPackage, visitFilterPackageMember(it) as Relationship)
        }
        return filterPackage
    }

    override fun visitFilterPackageImport(ctx: SysmlParserParser.FilterPackageImportContext?): Element? {
        val importElement = if (ctx!!.filterPackageMembershipImport() != null) {
            visitFilterPackageMembershipImport(ctx.filterPackageMembershipImport())
        } else {
            visitFilterPackageNamespaceImport(ctx.filterPackageNamespaceImport())
        }
        return importElement
    }

    override fun visitFilterPackageMembershipImport(ctx: SysmlParserParser.FilterPackageMembershipImportContext?): Element? {
        val membershipImport = registry.registerMembershipImport()
        visitImportedMembership(ctx!!.importedMembership(), membershipImport)
        return membershipImport
    }

    override fun visitFilterPackageNamespaceImport(ctx: SysmlParserParser.FilterPackageNamespaceImportContext?): Element? {
        val namespaceImport = registry.registerNamespaceImport()
        visitImportedNamespace(ctx!!.importedNamespace(), namespaceImport)
        return namespaceImport
    }

    override fun visitFilterPackageMember(ctx: SysmlParserParser.FilterPackageMemberContext?): Element? {
        val elementFilterMembership = registry.registerElementFilterMembership()
        elementFilterMembership.visibility = VisibilityKind.PRIVATE
        SysmlParseUtil.addRelatedElement(elementFilterMembership, visitOwnedExpression(ctx!!.ownedExpression())!!)
        return elementFilterMembership
    }

    override fun visitDefinitionElement(ctx: SysmlParserParser.DefinitionElementContext?): Element? {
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
            ctx.caseDefinition() != null -> visitCaseDefinition(ctx.caseDefinition())
            ctx.analysisCaseDefinition() != null -> visitAnalysisCaseDefinition(ctx.analysisCaseDefinition())
            ctx.verificationCaseDefinition() != null -> visitVerificationCaseDefinition(ctx.verificationCaseDefinition())
            ctx.useCaseDefinition() != null -> visitUseCaseDefinition(ctx.useCaseDefinition())
            ctx.viewDefinition() != null -> visitViewDefinition(ctx.viewDefinition())
            ctx.viewpointDefinition() != null -> visitViewpointDefinition(ctx.viewpointDefinition())
            ctx.renderingDefinition() != null -> visitRenderingDefinition(ctx.renderingDefinition())
            ctx.extendedDefinition() != null -> visitExtendedDefinition(ctx.extendedDefinition())
            else -> throw ParsingException("DefinitionElement")
        }
    }

    override fun visitUsageElement(ctx: SysmlParserParser.UsageElementContext?): Element? {
        if (ctx == null) return null
        return when {
            ctx.nonOccurrenceUsageElement() != null -> visitNonOccurrenceUsageElement(ctx.nonOccurrenceUsageElement())
            ctx.occurrenceUsageElement() != null -> visitOccurrenceUsageElement(ctx.occurrenceUsageElement())
            else -> throw ParsingException("UsageElement")
        }
    }

    fun visitSubclassificationPart(ctx: SysmlParserParser.SubclassificationPartContext?, classifier: Classifier) {
        if (ctx == null) return
        ctx.ownedRelationship.forEach { ownedSubclassificationCtx ->
            SysmlParseUtil.addRelationship(classifier, visitOwnedSubclassification(ownedSubclassificationCtx) as Relationship)
        }
    }

    override fun visitOwnedSubclassification(ctx: SysmlParserParser.OwnedSubclassificationContext?): Element? {
        if (ctx == null) return null
        val subclassification: Subclassification = registry.registerSubclassification(ctx)

        registry.addReferenceAssignment(
            ReferenceAssignment(
                subclassification,
                "superclassifier",
                ctx.qualifiedName().text,
                Classifier::class
            )
        )

        return subclassification
    }

    fun visitFeatureDeclaration(ctx: SysmlParserParser.FeatureDeclarationContext?, feature: Feature) {
        if (ctx == null) return
        if (ctx.identification() != null) visitIdentification(ctx.identification(), feature)
        visitFeatureSpecializationPart(ctx.featureSpecializationPart(), feature)
    }

    fun visitFeatureSpecializationPart(ctx: SysmlParserParser.FeatureSpecializationPartContext?, feature: Feature) {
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

    fun visitMultiplicityPart(ctx: SysmlParserParser.MultiplicityPartContext?, feature: Feature) {
        if (ctx == null) return

        if (ctx!!.ownedMultiplicity() != null) {
            SysmlParseUtil.addRelationship(feature, visitOwnedMultiplicity(ctx.ownedMultiplicity()) as Relationship)
        }
        if (ctx.isOrdered != null) feature.isOrdered = true
        if (ctx.isNonunique != null) feature.isUnique = false
    }

    fun visitFeatureSpecialization(ctx: SysmlParserParser.FeatureSpecializationContext?, feature: Feature) {
        if (ctx == null) return
        when {
            ctx.typings() != null -> visitTypings(ctx.typings(), feature)
            ctx.subsettings() != null -> visitSubsettings(ctx.subsettings(), feature)
            ctx.references() != null -> visitReferences(ctx.references(), feature)
            ctx.redefinitions() != null -> visitRedefinitions(ctx.redefinitions(), feature)
        }
    }

    fun visitTypings(ctx: SysmlParserParser.TypingsContext?, feature: Feature) {
        visitTypedBy(ctx!!.typedBy(), feature)
        ctx.featureTyping()?.forEach {
            SysmlParseUtil.addRelationship(feature, visitFeatureTyping(it) as Relationship)
        }
    }

    fun visitTypedBy(ctx: SysmlParserParser.TypedByContext, feature: Feature) {
        SysmlParseUtil.addRelationship(feature, visitFeatureTyping(ctx.featureTyping()) as Relationship)
    }

    fun visitSubsettings(ctx: SysmlParserParser.SubsettingsContext?, feature: Feature) {
        visitSubsets(ctx!!.subsets(), feature)
        ctx.ownedSubsetting()?.forEach {
            SysmlParseUtil.addRelationship(feature, visitOwnedSubsetting(it) as Relationship)
        }
    }

    fun visitSubsets(ctx: SysmlParserParser.SubsetsContext, feature: Feature) {
        SysmlParseUtil.addRelationship(feature, visitOwnedSubsetting(ctx.ownedSubsetting()) as Relationship)
    }

    fun visitReferences(ctx: SysmlParserParser.ReferencesContext?, feature: Feature) {
        if (ctx == null) return
        SysmlParseUtil.addRelationship(feature, visitOwnedReferenceSubsetting(ctx.ownedReferenceSubsetting()) as Relationship)
    }

    fun visitRedefinitions(ctx: SysmlParserParser.RedefinitionsContext, feature: Feature) {
        visitRedefines(ctx.redefines(), feature)
        ctx.ownedRedefinition()?.forEach {
            SysmlParseUtil.addRelationship(feature, visitOwnedRedefinition(it) as Relationship)
        }
    }

    fun visitRedefines(ctx: SysmlParserParser.RedefinesContext, feature: Feature) {
        SysmlParseUtil.addRelationship(feature, visitOwnedRedefinition(ctx.ownedRedefinition()) as Relationship)
    }


    override fun visitFeatureTyping(ctx: SysmlParserParser.FeatureTypingContext?): Element? {
        ctx?.ownedFeatureTyping()?.let { return visitOwnedFeatureTyping(it) }
        ctx?.conjugatedPortTyping()?.let { return visitConjugatedPortTyping(it) }
        return null;
    }

    override fun visitOwnedSubsetting(ctx: SysmlParserParser.OwnedSubsettingContext?): Element? {
        val subsetting = registry.registerSubsetting(ctx)

        if (ctx!!.qualifiedName() != null) {
            registry.addReferenceAssignment(
                ReferenceAssignment(
                    subsetting,
                    "subsettedFeature",
                    ctx.qualifiedName().text,
                    Feature::class
                )
            )
        } else {
            SysmlParseUtil.addRelatedElement(subsetting, visitOwnedFeatureChain(ctx.ownedFeatureChain())!!)
        }

        return subsetting
    }

    override fun visitOwnedReferenceSubsetting(ctx: SysmlParserParser.OwnedReferenceSubsettingContext?): Element? {
        if (ctx == null) return null
        val referenceSubsetting = registry.registerReferenceSubsetting(ctx)
        if (ctx.qualifiedName() != null) {
            registry.addReferenceAssignment(
                ReferenceAssignment(
                    referenceSubsetting,
                    "referencedFeature",
                    ctx.qualifiedName().text,
                    Feature::class
                )
            )
        } else {
            SysmlParseUtil.addRelatedElement(referenceSubsetting, visitOwnedFeatureChain(ctx.ownedFeatureChain())!!)
        }
        return referenceSubsetting
    }

    override fun visitOwnedRedefinition(ctx: SysmlParserParser.OwnedRedefinitionContext?): Element? {
        val redefinition = registry.registerRedefinition(ctx)
        if (ctx!!.qualifiedName() != null) {
            registry.addReferenceAssignment(
                ReferenceAssignment(
                    redefinition,
                    "redefinedFeature",
                    ctx.qualifiedName().text,
                    Feature::class
                )
            )
        } else {
            SysmlParseUtil.addRelatedElement(redefinition, visitOwnedFeatureChain(ctx.ownedFeatureChain())!!)
        }
        return redefinition
    }

    //TODO
    override fun visitOwnedMultiplicity(ctx: SysmlParserParser.OwnedMultiplicityContext?): Element? {
        if (ctx == null) return null

        val owningMembership = registry.registerOwningMembership()
        SysmlParseUtil.addRelatedElement(owningMembership, visitMultiplicityRange(ctx.multiplicityRange())!!)

        return owningMembership
    }

    override fun visitMultiplicityRange(ctx: SysmlParserParser.MultiplicityRangeContext?): Element? {
        val multiplicityRange = registry.registerMultiplicityRange()
        ctx!!.ownedRelationship.forEach {
            SysmlParseUtil.addRelationship(multiplicityRange, visitMultiplicityExpressionMember(it) as Relationship)
        }
        // 设置multiplicityRange上下界
        multiplicityRange.upperBound = multiplicityRange.ownedRelationship[0].ownedRelatedElement[0] as Expression
        if (multiplicityRange.ownedRelationship.size > 1) {
            multiplicityRange.lowerBound = multiplicityRange.ownedRelationship[1].ownedRelatedElement[0] as Expression
        }
        return multiplicityRange
    }

    override fun visitMultiplicityExpressionMember(ctx: SysmlParserParser.MultiplicityExpressionMemberContext?): Element? {
        val owningMembership = registry.registerOwningMembership()
        if (ctx!!.literalExpression() != null) {
            SysmlParseUtil.addRelatedElement(owningMembership, visitLiteralExpression(ctx.literalExpression())!!)
        } else {
            SysmlParseUtil.addRelatedElement(owningMembership, visitFeatureReferenceExpression(ctx.featureReferenceExpression())!!)
        }
        return owningMembership
    }

    fun visitBasicDefinitionPrefix(ctx: SysmlParserParser.BasicDefinitionPrefixContext?, definition: Definition) {
        if (ctx == null) return
        if (ctx.isAbstract != null)
            definition.isAbstract = true
        else if (ctx.isVariation != null)
            definition.isVariation = true
    }

    fun visitDefinitionExtensionKeyword(
        ctx: SysmlParserParser.DefinitionExtensionKeywordContext?,
        definition: Definition
    ) {
        if (ctx == null) return
        SysmlParseUtil.addRelationship(definition, visitPrefixMetadataMember(ctx.prefixMetadataMember()) as Relationship)
    }

    fun visitDefinitionPrefix(ctx: SysmlParserParser.DefinitionPrefixContext?, definition: Definition) {
        if (ctx == null) return
        visitBasicDefinitionPrefix(ctx.basicDefinitionPrefix(), definition)
        ctx.definitionExtensionKeyword().forEach { definitionExtensionKeywordCtx ->
            visitDefinitionExtensionKeyword(definitionExtensionKeywordCtx, definition)
        }
    }

    fun visitDefinition(ctx: SysmlParserParser.DefinitionContext?, definition: Definition) {
        visitDefinitionDeclaration(ctx?.definitionDeclaration(), definition)
        visitDefinitionBody(ctx?.definitionBody(), definition)
    }

    fun visitDefinitionDeclaration(ctx: SysmlParserParser.DefinitionDeclarationContext?, definition: Definition) {
        if (ctx == null) return

        visitIdentification(ctx.identification(), definition)
        visitSubclassificationPart(ctx.subclassificationPart(), definition)
    }

    fun visitDefinitionBody(ctx: SysmlParserParser.DefinitionBodyContext?, type: Type) {
        registry.enterNamespace(type)
        ctx?.definitionBodyItem()?.forEach { definitionBodyItemCtx ->
            visitDefinitionBodyItem(definitionBodyItemCtx, type)
        }
        registry.exitNamespace()
    }

    fun visitDefinitionBodyItem(ctx: SysmlParserParser.DefinitionBodyItemContext?, type: Type) {
        if (ctx == null) return
        when {
            ctx.definitionMember() != null -> SysmlParseUtil.addRelationship(type, visitDefinitionMember(ctx.definitionMember()) as Relationship)
            ctx.variantUsageMember() != null -> SysmlParseUtil.addRelationship(type, visitVariantUsageMember(ctx.variantUsageMember()) as Relationship)
            ctx.nonOccurrenceUsageMember() != null -> SysmlParseUtil.addRelationship(type, visitNonOccurrenceUsageMember(ctx.nonOccurrenceUsageMember()) as Relationship)
            ctx.occurrenceUsageMember() != null -> {
                SysmlParseUtil.addRelationship(type, visitOccurrenceUsageMember(ctx.occurrenceUsageMember()) as Relationship)
                if (ctx.emptySuccessionMember() != null) {
                    SysmlParseUtil.addRelationship(type, visitEmptySuccessionMember(ctx.emptySuccessionMember()) as Relationship)
                }

            }

            ctx.aliasMember() != null -> SysmlParseUtil.addRelationship(type, visitAliasMember(ctx.aliasMember()) as Relationship)
            else -> SysmlParseUtil.addRelationship(type, visitImportRule(ctx.importRule()) as Relationship)
        }
    }

    override fun visitDefinitionMember(ctx: SysmlParserParser.DefinitionMemberContext?): Element? {
        if (ctx == null) return null

        val owningMembership: OwningMembership = registry.registerOwningMembership()

        visitMemberPrefix(ctx.memberPrefix(), owningMembership)
        visitDefinitionElement(ctx.definitionElement())?.let { SysmlParseUtil.addRelatedElement(owningMembership, it) }
        return owningMembership
    }

    override fun visitVariantUsageMember(ctx: SysmlParserParser.VariantUsageMemberContext?): Element? {
        if (ctx == null) return null

        val variantMembership = registry.registerVariantMembership()

        visitMemberPrefix(ctx.memberPrefix(), variantMembership)
        visitVariantUsageElement(ctx.variantUsageElement())?.let { SysmlParseUtil.addRelatedElement(variantMembership, it) }

        return variantMembership
    }

    override fun visitNonOccurrenceUsageMember(ctx: SysmlParserParser.NonOccurrenceUsageMemberContext?): Element? {
        if (ctx == null) return null
        val featureMembership: FeatureMembership = registry.registerFeatureMembership()

        visitMemberPrefix(ctx.memberPrefix(), featureMembership)
        visitNonOccurrenceUsageElement(ctx.nonOccurrenceUsageElement())?.let {
            featureMembership.ownedRelatedElement.add(
                it
            )
        }

        return featureMembership
    }

    override fun visitOccurrenceUsageMember(ctx: SysmlParserParser.OccurrenceUsageMemberContext?): Element? {
        if (ctx == null) return null
        val featureMembership = registry.registerFeatureMembership()

        visitMemberPrefix(ctx.memberPrefix(), featureMembership)
        visitOccurrenceUsageElement(ctx.occurrenceUsageElement())?.let { SysmlParseUtil.addRelatedElement(featureMembership, it) }

        return featureMembership
    }

    override fun visitStructureUsageMember(ctx: SysmlParserParser.StructureUsageMemberContext?): Element? {
        if (ctx == null) return null

        val featureMembership = registry.registerFeatureMembership()

        visitMemberPrefix(ctx.memberPrefix(), featureMembership)
        visitStructureUsageElement(ctx.structureUsageElement())?.let { SysmlParseUtil.addRelatedElement(featureMembership, it) }

        return featureMembership
    }

    override fun visitBehaviorUsageMember(ctx: SysmlParserParser.BehaviorUsageMemberContext?): Element? {
        if (ctx == null) return null

        val featureMembership = registry.registerFeatureMembership()

        visitMemberPrefix(ctx.memberPrefix(), featureMembership)
        visitBehaviorUsageElement(ctx.behaviorUsageElement())?.let { SysmlParseUtil.addRelatedElement(featureMembership, it) }

        return featureMembership
    }


    override fun visitFeatureDirection(ctx: SysmlParserParser.FeatureDirectionContext?): Element? {
        return super.visitFeatureDirection(ctx)
    }

    fun visitRefPrefix(ctx: SysmlParserParser.RefPrefixContext?, usage: Usage) {
        if (ctx == null) return
        ctx.featureDirection()?.let { usage.direction = SysmlParseUtil.featureDirectionFromStr(it.text) }
        ctx.isAbstract?.let { usage.isAbstract = true }
        ctx.isVariation?.let { usage.isVariation = true }
        ctx.isReadOnly?.let { usage.isReadOnly = true }
        ctx.isDerived?.let { usage.isDerived = true }
        ctx.isEnd?.let { usage.isEnd = true }
    }

    fun visitBasicUsagePrefix(ctx: SysmlParserParser.BasicUsagePrefixContext?, usage: Usage) {
        if (ctx == null) return
        visitRefPrefix(ctx.refPrefix(), usage)
        if (ctx.isReference != null) {
            usage.isReference = true
        }
    }

    fun visitUsageExtensionKeyword(ctx: SysmlParserParser.UsageExtensionKeywordContext?, usage: Usage) {
        if (ctx == null) return
        visitPrefixMetadataMember(ctx.prefixMetadataMember())?.let { SysmlParseUtil.addRelationship(usage, it as Relationship) }
    }

    fun visitUsagePrefix(ctx: SysmlParserParser.UsagePrefixContext?, usage: Usage) {
        if (ctx == null) return
        visitBasicUsagePrefix(ctx.basicUsagePrefix(), usage)
        ctx.usageExtensionKeyword().forEach { usageExtensionKeywordCtx ->
            visitUsageExtensionKeyword(usageExtensionKeywordCtx, usage)
        }
    }

    fun visitUsage(ctx: SysmlParserParser.UsageContext?, usage: Usage) {
        if (ctx == null) return
        if (ctx.usageDeclaration() != null) visitUsageDeclaration(ctx.usageDeclaration(), usage)
        visitUsageCompletion(ctx.usageCompletion(), usage)
    }

    fun visitUsageDeclaration(ctx: SysmlParserParser.UsageDeclarationContext?, usage: Usage) {
        visitFeatureDeclaration(ctx?.featureDeclaration(), usage)
    }

    fun visitUsageCompletion(ctx: SysmlParserParser.UsageCompletionContext?, usage: Usage) {
        if (ctx == null) return
        ctx.valuePart()?.let { visitValuePart(it, usage) }
        visitUsageBody(ctx.usageBody(), usage)
    }

    fun visitUsageBody(ctx: SysmlParserParser.UsageBodyContext?, usage: Usage) {
        visitDefinitionBody(ctx?.definitionBody(), usage)
    }

    fun visitValuePart(ctx: SysmlParserParser.ValuePartContext?, feature: Feature) {
        if (ctx == null) return

        visitFeatureValue(ctx.featureValue())?.let { SysmlParseUtil.addRelationship(feature, it as Relationship) }
    }

    override fun visitFeatureValue(ctx: SysmlParserParser.FeatureValueContext?): Element? {
        if (ctx == null) return null
        val featureValue: FeatureValue = registry.registerFeatureValue()
        ctx.ASSIGN()?.let { featureValue.isInitial = true }
        ctx.DEFAULT()?.let { featureValue.isDefault = true }
        visitOwnedExpression(ctx.ownedExpression())?.let { SysmlParseUtil.addRelatedElement(featureValue, it) }
        return featureValue
    }

    override fun visitDefaultReferenceUsage(ctx: SysmlParserParser.DefaultReferenceUsageContext?): Element? {
        if (ctx == null) return null
        val referenceUsage = registry.registerReferenceUsage()

        visitRefPrefix(ctx.refPrefix(), referenceUsage)
        visitUsage(ctx.usage(), referenceUsage)
        return referenceUsage
    }

    override fun visitReferenceUsage(ctx: SysmlParserParser.ReferenceUsageContext?): Element? {
        if (ctx == null) return null
        val referenceUsage = registry.registerReferenceUsage()

        visitRefPrefix(ctx.refPrefix(), referenceUsage)
        visitUsage(ctx.usage(), referenceUsage)
        return referenceUsage
    }

    override fun visitVariantReference(ctx: SysmlParserParser.VariantReferenceContext?): Element? {
        if (ctx == null) return null
        val referenceUsage = registry.registerReferenceUsage()

        SysmlParseUtil.addRelationship(referenceUsage, visitOwnedReferenceSubsetting(ctx.ownedReferenceSubsetting()) as Relationship)
        ctx.featureSpecialization().forEach { featureSpecializationCtx ->
            visitFeatureSpecialization(featureSpecializationCtx, referenceUsage)
        }
        visitUsageBody(ctx.usageBody(), referenceUsage)
        return referenceUsage
    }

    override fun visitNonOccurrenceUsageElement(ctx: SysmlParserParser.NonOccurrenceUsageElementContext?): Element? {
        if (ctx == null) return null
        return when {
            ctx.defaultReferenceUsage() != null -> visitDefaultReferenceUsage(ctx.defaultReferenceUsage())
            ctx.referenceUsage() != null -> visitReferenceUsage(ctx.referenceUsage())
            ctx.attributeUsage() != null -> visitAttributeUsage(ctx.attributeUsage())
            ctx.enumerationUsage() != null -> visitEnumerationUsage(ctx.enumerationUsage())
            ctx.bindingConnectorAsUsage() != null -> visitBindingConnectorAsUsage(ctx.bindingConnectorAsUsage())
            ctx.successionAsUsage() != null -> visitSuccessionAsUsage(ctx.successionAsUsage())
            ctx.extendedUsage() != null -> visitExtendedUsage(ctx.extendedUsage())
            else -> throw ParsingException("NonOccurrenceUsageElement")
        }
    }

    override fun visitOccurrenceUsageElement(ctx: SysmlParserParser.OccurrenceUsageElementContext?): Element? {
        if (ctx == null) return null
        return when {
            ctx.structureUsageElement() != null -> visitStructureUsageElement(ctx.structureUsageElement())
            ctx.behaviorUsageElement() != null -> visitBehaviorUsageElement(ctx.behaviorUsageElement())
            else -> throw ParsingException("OccurrenceUsageElement")
        }
    }

    override fun visitStructureUsageElement(ctx: SysmlParserParser.StructureUsageElementContext?): Element? {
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
            else -> throw ParsingException("StructureUsageElement")
        }
    }

    override fun visitBehaviorUsageElement(ctx: SysmlParserParser.BehaviorUsageElementContext?): Element? {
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
            else -> throw ParsingException("BehaviorUsageElement")
        }
    }

    override fun visitVariantUsageElement(ctx: SysmlParserParser.VariantUsageElementContext?): Element? {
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
            else -> throw ParsingException("VariantUsageElement")
        }
    }

    override fun visitExtendedDefinition(ctx: SysmlParserParser.ExtendedDefinitionContext?): Element? {
        if(ctx == null) return null
        val definition = registry.registerDefinition()
        visitBasicDefinitionPrefix(ctx.basicDefinitionPrefix(),definition)
        ctx.definitionExtensionKeyword().forEach { definitionExtensionKeywordContext ->
            visitDefinitionExtensionKeyword(definitionExtensionKeywordContext,definition)
        }
        visitDefinition(ctx.definition(),definition)
        return definition
    }

    override fun visitExtendedUsage(ctx: SysmlParserParser.ExtendedUsageContext?): Element? {
        if(ctx==null) return null
        val usage = registry.registerUsage()
        visitBasicUsagePrefix(ctx.basicUsagePrefix(),usage)
        ctx.usageExtensionKeyword().forEach { usageExtensionKeywordContext ->
            visitUsageExtensionKeyword(usageExtensionKeywordContext,usage)
        }
        visitUsage(ctx.usage(),usage)
        return usage
    }

    override fun visitAttributeDefinition(ctx: SysmlParserParser.AttributeDefinitionContext?): Element? {
        if (ctx == null) return null

        val attributeDefinition: AttributeDefinition = registry.registerAttributeDefinition()

        visitDefinitionPrefix(ctx.definitionPrefix(), attributeDefinition)
        visitDefinition(ctx.definition(), attributeDefinition)
        return attributeDefinition
    }

    override fun visitAttributeUsage(ctx: SysmlParserParser.AttributeUsageContext?): Element? {
        if (ctx == null) return null

        val attributeUsage: AttributeUsage = registry.registerAttributeUsage()
        visitUsagePrefix(ctx.usagePrefix(), attributeUsage)
        visitUsage(ctx.usage(), attributeUsage)
        return attributeUsage
    }

    override fun visitEnumerationDefinition(ctx: SysmlParserParser.EnumerationDefinitionContext?): Element? {
        if (ctx == null) return null
        val enumerationDefinition = registry.registerEnumerationDefinition()
        ctx.definitionExtensionKeyword().forEach { definitionExtensionKeywordCtx ->
            visitDefinitionExtensionKeyword(definitionExtensionKeywordCtx, enumerationDefinition)
        }
        visitDefinitionDeclaration(ctx.definitionDeclaration(), enumerationDefinition)
        visitEnumerationBody(ctx.enumerationBody(), enumerationDefinition)
        return enumerationDefinition
    }

    fun visitEnumerationBody(
        ctx: SysmlParserParser.EnumerationBodyContext?,
        enumerationDefinition: EnumerationDefinition
    ) {
        if (ctx == null) return

        registry.enterNamespace(enumerationDefinition)
        ctx.annotatingMember().forEach { annotatingMemberContext ->
            visitAnnotatingMember(annotatingMemberContext)?.let { SysmlParseUtil.addRelationship(enumerationDefinition, it as Relationship) }
        }
        ctx.enumerationUsageMember().forEach { enumerationUsageMemberCtx ->
            visitEnumerationUsageMember(enumerationUsageMemberCtx)?.let { SysmlParseUtil.addRelationship(enumerationDefinition, it as Relationship) }
        }
        registry.exitNamespace()
    }

    override fun visitEnumerationUsageMember(ctx: SysmlParserParser.EnumerationUsageMemberContext?): Element? {
        if (ctx == null) return null
        val variantMembership = registry.registerVariantMembership()
        visitMemberPrefix(ctx.memberPrefix(), variantMembership)
        visitEnumeratedValue(ctx.enumeratedValue())?.let { SysmlParseUtil.addRelatedElement(variantMembership, it) }
        return variantMembership
    }

    override fun visitEnumeratedValue(ctx: SysmlParserParser.EnumeratedValueContext?): Element? {
        if (ctx == null) return null
        val enumerationUsage = registry.registerEnumerationUsage()
        ctx.usageExtensionKeyword().forEach { usageExtensionKeywordContext ->
            visitUsageExtensionKeyword(usageExtensionKeywordContext, enumerationUsage)
        }
        visitUsage(ctx.usage(), enumerationUsage)
        return enumerationUsage
    }

    override fun visitEnumerationUsage(ctx: SysmlParserParser.EnumerationUsageContext?): Element? {
        if (ctx == null) return null
        val enumerationUsage = registry.registerEnumerationUsage()
        visitUsagePrefix(ctx.usagePrefix(), enumerationUsage)
        visitUsage(ctx.usage(), enumerationUsage)
        return enumerationUsage
    }

    override fun visitOccurrenceKeyword(ctx: SysmlParserParser.OccurrenceKeywordContext?): Element? {
        return super.visitOccurrenceKeyword(ctx)
    }

    override fun visitOccurrenceDefKeyword(ctx: SysmlParserParser.OccurrenceDefKeywordContext?): Element? {
        return super.visitOccurrenceDefKeyword(ctx)
    }

    fun visitOccurrenceDefinitionPrefix(
        ctx: SysmlParserParser.OccurrenceDefinitionPrefixContext?,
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

    override fun visitOccurrenceDefinition(ctx: SysmlParserParser.OccurrenceDefinitionContext?): Element? {
        if (ctx == null) return null
        val occurrenceDefinition = registry.registerOccurrenceDefinition()
        visitOccurrenceDefinitionPrefix(ctx.occurrenceDefinitionPrefix(), occurrenceDefinition)
        visitDefinition(ctx.definition(), occurrenceDefinition)
        return occurrenceDefinition
    }

    override fun visitIndividualDefinition(ctx: SysmlParserParser.IndividualDefinitionContext?): Element? {
        if (ctx == null) return null
        val occurrenceDefinition: OccurrenceDefinition = registry.registerOccurrenceDefinition()

        visitBasicDefinitionPrefix(ctx.basicDefinitionPrefix(), occurrenceDefinition)
        if (ctx.isIndividual != null) occurrenceDefinition.isIndividual = true
        ctx.definitionExtensionKeyword().forEach { definitionExtensionKeywordCtx ->
            visitDefinitionExtensionKeyword(definitionExtensionKeywordCtx, occurrenceDefinition)
        }
        visitDefinition(ctx.definition(), occurrenceDefinition)
        //TODO SysmlParseUtil.addRelationship(occurrenceDefinition, visitLifeClassMembership())
        return occurrenceDefinition
    }

    override fun visitLifeClassMembership(ctx: SysmlParserParser.LifeClassMembershipContext?): Element? {
        return super.visitLifeClassMembership(ctx)
    }

    override fun visitLifeClass(ctx: SysmlParserParser.LifeClassContext?): Element? {
        return super.visitLifeClass(ctx)
    }

    override fun visitOccurrenceUsageKeyword(ctx: SysmlParserParser.OccurrenceUsageKeywordContext?): Element? {
        return super.visitOccurrenceUsageKeyword(ctx)
    }

    fun visitOccurrenceUsagePrefix(
        ctx: SysmlParserParser.OccurrenceUsagePrefixContext?,
        occurrenceUsage: OccurrenceUsage
    ) {
        if (ctx == null) return
        visitBasicUsagePrefix(ctx.basicUsagePrefix(), occurrenceUsage)
        if (ctx.isIndividual != null) occurrenceUsage.isIndividual = true
        if (ctx.kind != null) occurrenceUsage.portionKind = SysmlParseUtil.portionKindFromStr(ctx.kind.text)
        ctx.usageExtensionKeyword().forEach { usageExtensionKeywordCtx ->
            visitUsageExtensionKeyword(usageExtensionKeywordCtx, occurrenceUsage)
        }
    }

    override fun visitOccurrenceUsage(ctx: SysmlParserParser.OccurrenceUsageContext?): Element? {
        if (ctx == null) return null
        val occurrenceUsage = registry.registerOccurrenceUsage()

        visitOccurrenceUsagePrefix(ctx.occurrenceUsagePrefix(), occurrenceUsage)
        visitUsage(ctx.usage(), occurrenceUsage)

        return occurrenceUsage
    }

    override fun visitIndividualUsage(ctx: SysmlParserParser.IndividualUsageContext?): Element? {
        if (ctx == null) return null
        val occurrenceUsage = registry.registerOccurrenceUsage()

        visitBasicUsagePrefix(ctx.basicUsagePrefix(), occurrenceUsage)
        occurrenceUsage.isIndividual = true
        ctx.usageExtensionKeyword().forEach { usageExtensionKeywordCtx ->
            visitUsageExtensionKeyword(usageExtensionKeywordCtx, occurrenceUsage)
        }
        visitUsage(ctx.usage(), occurrenceUsage)

        return occurrenceUsage
    }

    override fun visitPortionUsage(ctx: SysmlParserParser.PortionUsageContext?): Element? {
        if (ctx == null) return null
        val occurrenceUsage = registry.registerOccurrenceUsage()

        visitBasicUsagePrefix(ctx.basicUsagePrefix(), occurrenceUsage)
        if (ctx.isIndividual != null) occurrenceUsage.isIndividual = true
        occurrenceUsage.portionKind = SysmlParseUtil.portionKindFromStr(ctx.kind.text)
        ctx.usageExtensionKeyword().forEach { usageExtensionKeywordCtx ->
            visitUsageExtensionKeyword(usageExtensionKeywordCtx, occurrenceUsage)
        }
        visitUsage(ctx.usage(), occurrenceUsage)

        return occurrenceUsage
    }

    override fun visitEventOccurrenceUsage(ctx: SysmlParserParser.EventOccurrenceUsageContext?): Element? {
        if (ctx == null) return null
        val occurrenceUsage = registry.registerOccurrenceUsage()

        visitOccurrenceUsagePrefix(ctx.occurrenceUsagePrefix(), occurrenceUsage)
        if (ctx.ownedReferenceSubsetting() != null) {
            SysmlParseUtil.addRelationship(occurrenceUsage, visitOwnedReferenceSubsetting(ctx.ownedReferenceSubsetting()) as Relationship)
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

    override fun visitEmptySuccessionMember(ctx: SysmlParserParser.EmptySuccessionMemberContext?): Element? {
        if (ctx == null) return null

        val featureMembership = registry.registerFeatureMembership()

        visitEmptySuccession(ctx.emptySuccession())?.let { SysmlParseUtil.addRelatedElement(featureMembership, it) }

        return featureMembership
    }

    override fun visitEmptySuccession(ctx: SysmlParserParser.EmptySuccessionContext?): Element? {
        if (ctx == null) return null

        val successionAsUsage = registry.registerSuccessionAsUsage()

        visitMultiplicitySourceEndMember(ctx.multiplicitySourceEndMember())?.let {
            successionAsUsage.ownedRelationship.add(
                it as Relationship
            )
        }
        visitEmptyTargetEndMember(ctx.emptyTargetEndMember())?.let { SysmlParseUtil.addRelationship(successionAsUsage, it as Relationship) }

        return successionAsUsage
    }

    override fun visitMultiplicitySourceEndMember(ctx: SysmlParserParser.MultiplicitySourceEndMemberContext?): Element? {
        if (ctx == null) return null

        val endFeatureMembership = registry.registerEndFeatureMembership()

        visitMultiplicitySourceEnd(ctx.multiplicitySourceEnd())?.let { SysmlParseUtil.addRelatedElement(endFeatureMembership, it) }

        return endFeatureMembership
    }

    override fun visitMultiplicitySourceEnd(ctx: SysmlParserParser.MultiplicitySourceEndContext?): Element? {
        if (ctx == null) return null

        val referenceUsage = registry.registerReferenceUsage()
        visitOwnedMultiplicity(ctx.ownedMultiplicity())?.let { SysmlParseUtil.addRelationship(referenceUsage, it as Relationship) }

        return referenceUsage
    }

    override fun visitEmptyTargetEndMember(ctx: SysmlParserParser.EmptyTargetEndMemberContext?): Element? {
        if (ctx == null) return null

        val endFeatureMembership = registry.registerEndFeatureMembership()

        visitEmptyTargetEnd(ctx.emptyTargetEnd())?.let { SysmlParseUtil.addRelatedElement(endFeatureMembership, it) }

        return endFeatureMembership
    }

    override fun visitEmptyTargetEnd(ctx: SysmlParserParser.EmptyTargetEndContext?): Element? {
        if (ctx == null) return null

        val referenceUsage = registry.registerReferenceUsage()

        return referenceUsage
    }

    override fun visitItemKeyword(ctx: SysmlParserParser.ItemKeywordContext?): Element? {
        return super.visitItemKeyword(ctx)
    }

    override fun visitItemDefKeyword(ctx: SysmlParserParser.ItemDefKeywordContext?): Element? {
        return super.visitItemDefKeyword(ctx)
    }

    override fun visitItemUsageKeyword(ctx: SysmlParserParser.ItemUsageKeywordContext?): Element? {
        return super.visitItemUsageKeyword(ctx)
    }

    override fun visitItemDefinition(ctx: SysmlParserParser.ItemDefinitionContext?): Element? {
        if (ctx == null) return null
        val itemDefinition: ItemDefinition = registry.registerItemDefinition()

        visitOccurrenceDefinitionPrefix(ctx.occurrenceDefinitionPrefix(), itemDefinition)
        visitDefinition(ctx.definition(), itemDefinition)
        return itemDefinition
    }

    override fun visitItemUsage(ctx: SysmlParserParser.ItemUsageContext?): Element? {
        if (ctx == null) return null
        val itemUsage = registry.registerItemUsage()

        visitOccurrenceUsagePrefix(ctx.occurrenceUsagePrefix(), itemUsage)
        visitUsage(ctx.usage(), itemUsage)
        return itemUsage
    }

    override fun visitPartDefinition(ctx: SysmlParserParser.PartDefinitionContext?): Element? {
        if (ctx == null) return null

        val partDefinition: PartDefinition = registry.registerPartDefinition()

        visitOccurrenceDefinitionPrefix(ctx.occurrenceDefinitionPrefix(), partDefinition)
        visitDefinition(ctx.definition(), partDefinition)
        return partDefinition
    }

    override fun visitPartUsage(ctx: SysmlParserParser.PartUsageContext?): Element? {
        if (ctx == null) return null
        val partUsage: PartUsage = registry.registerPartUsage()
        visitOccurrenceUsagePrefix(ctx.occurrenceUsagePrefix(), partUsage)
        visitUsage(ctx.usage(), partUsage)
        return partUsage
    }

    override fun visitPartUsageKeyword(ctx: SysmlParserParser.PartUsageKeywordContext?): Element? {
        return super.visitPartUsageKeyword(ctx)
    }

    override fun visitPortDefKeyword(ctx: SysmlParserParser.PortDefKeywordContext?): Element? {
        return super.visitPortDefKeyword(ctx)
    }

    override fun visitPortDefinition(ctx: SysmlParserParser.PortDefinitionContext?): Element? {
        if (ctx == null) return null
        val portDefinition = registry.registerPortDefinition()
        visitDefinitionPrefix(ctx.definitionPrefix(), portDefinition)
        visitDefinition(ctx.definition(), portDefinition)
//        visitConjugatedPortDefinitionMember(ctx.conjugatedPortDefinitionMember())?.let {
//            portDefinition.ownedRelationship.add(
//                it as Relationship
//            )
//        }
        return portDefinition
    }

    override fun visitConjugatedPortDefinitionMember(ctx: SysmlParserParser.ConjugatedPortDefinitionMemberContext?): Element? {
        if (ctx == null) return null
        val owningMembership = registry.registerOwningMembership()
        SysmlParseUtil.addRelatedElement(owningMembership, visitConjugatedPortDefinition(ctx.conjugatedPortDefinition()) as Element)
        return owningMembership
    }

    override fun visitConjugatedPortDefinition(ctx: SysmlParserParser.ConjugatedPortDefinitionContext?): Element? {
        if (ctx == null) return null

        val conjugatedPortDefinition: ConjugatedPortDefinition = registry.registerConjugatedPortDefinition()
        SysmlParseUtil.addRelationship(conjugatedPortDefinition, visitPortConjugation(ctx.portConjugation()) as Relationship)
        return conjugatedPortDefinition
    }

    override fun visitPortConjugation(ctx: SysmlParserParser.PortConjugationContext?): Element? {
        //{SysML::PortConjugation}
        val portConjugation = registry.registerPortConjugation()
        return portConjugation
    }

    override fun visitConjugatedPortTyping(ctx: SysmlParserParser.ConjugatedPortTypingContext?): Element? {
        if (ctx == null) return null
        // val featureTyping = registry.registerFeatureTyping(needProcess = true, lineNumber = ctx!!.start.line)
        val conjugatedPortTyping = registry.registerConjugatedPortTyping()
        registry.addReferenceAssignment(
            ReferenceAssignment(
                conjugatedPortTyping,
                "conjugatedPortDefinition",
                ctx.conjugatedQualifiedName().text,
                ConjugatedPortDefinition::class
            )
        )
        //conjugatedPortTyping.conjugatedPortDefinition.declaredName = ctx.conjugatedQualifiedName().text
        return conjugatedPortTyping
        //conjugatedPortDefinition = [SysML::ConjugatedPortDefinition | ConjugatedQualifiedName]
    }

    override fun visitConjugatedQualifiedName(ctx: SysmlParserParser.ConjugatedQualifiedNameContext?): Element? {
        return super.visitConjugatedQualifiedName(ctx)
    }

    override fun visitPortUsageKeyword(ctx: SysmlParserParser.PortUsageKeywordContext?): Element? {
        return super.visitPortUsageKeyword(ctx)
    }

    override fun visitPortUsage(ctx: SysmlParserParser.PortUsageContext?): Element? {
        if (ctx == null) return null
        val portUsage = registry.registerPortUsage()
        visitOccurrenceUsagePrefix(ctx.occurrenceUsagePrefix(), portUsage)
        visitUsage(ctx.usage(), portUsage)
        return portUsage
    }

    override fun visitConnectorEndMember(ctx: SysmlParserParser.ConnectorEndMemberContext?): Element? {
        if (ctx == null) return null

        val endFeatureMembership = registry.registerEndFeatureMembership()

        visitConnectorEnd(ctx.connectorEnd())?.let { SysmlParseUtil.addRelatedElement(endFeatureMembership, it) }

        return endFeatureMembership
    }

    override fun visitConnectorEnd(ctx: SysmlParserParser.ConnectorEndContext?): Element? {
        if (ctx == null) return null

        val referenceUsage = registry.registerReferenceUsage()

        if (ctx.referencesKeyword() != null)
            referenceUsage.declaredName = ctx.name().text
        visitOwnedReferenceSubsetting(ctx.ownedReferenceSubsetting())?.let { SysmlParseUtil.addRelationship(referenceUsage, it as Relationship) }
        if (ctx.ownedMultiplicity() != null)
            SysmlParseUtil.addRelationship(referenceUsage, visitOwnedMultiplicity(ctx.ownedMultiplicity()) as Relationship)

        return referenceUsage
    }

    override fun visitBindingKeyword(ctx: SysmlParserParser.BindingKeywordContext?): Element? {
        return super.visitBindingKeyword(ctx)
    }

    override fun visitBindingConnectorAsUsage(ctx: SysmlParserParser.BindingConnectorAsUsageContext?): Element? {
        if (ctx == null) return null

        val bindingConnectorAsUsage = registry.registerBindingConnectorAsUsage()

        visitUsagePrefix(ctx.usagePrefix(), bindingConnectorAsUsage)
        if (ctx.bindingKeyword() != null) {
            visitUsageDeclaration(ctx.usageDeclaration(), bindingConnectorAsUsage)
        }
        visitConnectorEndMember(ctx.connectorEndMember()[0])?.let { SysmlParseUtil.addRelationship(bindingConnectorAsUsage, it as Relationship) }
        visitConnectorEndMember(ctx.connectorEndMember()[1])?.let { SysmlParseUtil.addRelationship(bindingConnectorAsUsage, it as Relationship) }
        visitUsageBody(ctx.usageBody(), bindingConnectorAsUsage)

        return bindingConnectorAsUsage
    }

    override fun visitSuccessionKeyword(ctx: SysmlParserParser.SuccessionKeywordContext?): Element? {
        return super.visitSuccessionKeyword(ctx)
    }

    override fun visitSuccessionAsUsage(ctx: SysmlParserParser.SuccessionAsUsageContext?): Element? {
        if (ctx == null) return null

        val successionAsUsage = registry.registerSuccessionAsUsage()

        visitUsagePrefix(ctx.usagePrefix(), successionAsUsage)
        if (ctx.successionKeyword() != null) {
            visitUsageDeclaration(ctx.usageDeclaration(), successionAsUsage)
        }
        visitConnectorEndMember(ctx.connectorEndMember()[0])?.let { SysmlParseUtil.addRelationship(successionAsUsage, it as Relationship) }
        visitConnectorEndMember(ctx.connectorEndMember()[1])?.let { SysmlParseUtil.addRelationship(successionAsUsage, it as Relationship) }
        visitUsageBody(ctx.usageBody(), successionAsUsage)

        return successionAsUsage
    }

    override fun visitConnectionKeyword(ctx: SysmlParserParser.ConnectionKeywordContext?): Element? {
        return super.visitConnectionKeyword(ctx)
    }

    override fun visitConnectionDefKeyword(ctx: SysmlParserParser.ConnectionDefKeywordContext?): Element? {
        return super.visitConnectionDefKeyword(ctx)
    }

    override fun visitConnectionDefinition(ctx: SysmlParserParser.ConnectionDefinitionContext?): Element? {
        if (ctx == null) return null
        val connectionDefinition: ConnectionDefinition = registry.registerConnectionDefinition()

        visitOccurrenceDefinitionPrefix(ctx.occurrenceDefinitionPrefix(), connectionDefinition)
        visitDefinition(ctx.definition(), connectionDefinition)
        return connectionDefinition
    }

    override fun visitConnectorKeyword(ctx: SysmlParserParser.ConnectorKeywordContext?): Element? {
        return super.visitConnectorKeyword(ctx)
    }

    override fun visitConnectionUsageKeyword(ctx: SysmlParserParser.ConnectionUsageKeywordContext?): Element? {
        return super.visitConnectionUsageKeyword(ctx)
    }

    override fun visitConnectionUsage(ctx: SysmlParserParser.ConnectionUsageContext?): Element? {
        if (ctx == null) return null

        val connectionUsage = registry.registerConnectionUsage()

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

    fun visitConnectorPart(ctx: SysmlParserParser.ConnectorPartContext?, connectionUsage: ConnectionUsage) {
        if (ctx == null) return

        if (ctx.binaryConnectorPart() != null) {
            visitBinaryConnectorPart(ctx.binaryConnectorPart(), connectionUsage)
        } else {
            visitNaryConnectorPart(ctx.naryConnectorPart(), connectionUsage)
        }
    }

    fun visitBinaryConnectorPart(ctx: SysmlParserParser.BinaryConnectorPartContext?, connector: Connector) {
        if (ctx == null) return

        visitConnectorEndMember(ctx.connectorEndMember()[0])?.let { SysmlParseUtil.addRelationship(connector, it as Relationship) }
        visitConnectorEndMember(ctx.connectorEndMember()[1])?.let { SysmlParseUtil.addRelationship(connector, it as Relationship) }
    }

    fun visitNaryConnectorPart(ctx: SysmlParserParser.NaryConnectorPartContext?, connector: Connector) {
        if (ctx == null) return

        ctx.connectorEndMember()?.forEach { connectorEndMemberContext ->
            visitConnectorEndMember(connectorEndMemberContext)?.let { SysmlParseUtil.addRelationship(connector, it as Relationship) }
        }
    }

    override fun visitEmptySourceEndMember(ctx: SysmlParserParser.EmptySourceEndMemberContext?): Element? {
        if (ctx == null) return null

        val endFeatureMembership = registry.registerEndFeatureMembership()

        visitEmptySourceEnd(ctx.emptySourceEnd())?.let { SysmlParseUtil.addRelatedElement(endFeatureMembership, it) }

        return endFeatureMembership
    }

    override fun visitEmptySourceEnd(ctx: SysmlParserParser.EmptySourceEndContext?): Element? {
        if (ctx == null) return null

        val referenceUsage = registry.registerReferenceUsage()

        return referenceUsage
    }

    override fun visitFlowConnectionKeyword(ctx: SysmlParserParser.FlowConnectionKeywordContext?): Element? {
        return super.visitFlowConnectionKeyword(ctx)
    }

    override fun visitFlowConnectionDefKeyword(ctx: SysmlParserParser.FlowConnectionDefKeywordContext?): Element? {
        return super.visitFlowConnectionDefKeyword(ctx)
    }

    override fun visitFlowConnectionDefinition(ctx: SysmlParserParser.FlowConnectionDefinitionContext?): Element? {
        if (ctx == null) return null
        val flowConnectionDefinition: FlowConnectionDefinition = registry.registerFlowConnectionDefinition()

        visitOccurrenceDefinitionPrefix(ctx.occurrenceDefinitionPrefix(), flowConnectionDefinition)
        visitDefinition(ctx.definition(), flowConnectionDefinition)

        return flowConnectionDefinition
    }

    override fun visitMessageKeyword(ctx: SysmlParserParser.MessageKeywordContext?): Element? {
        return super.visitMessageKeyword(ctx)
    }

    override fun visitMessage(ctx: SysmlParserParser.MessageContext?): Element? {
        if (ctx == null) return null

        val flowConnectionUsage = registry.registerFlowConnectionUsage()

        visitOccurrenceUsagePrefix(ctx.occurrenceUsagePrefix(), flowConnectionUsage)
        visitMessageDeclaration(ctx.messageDeclaration(), flowConnectionUsage)
        visitDefinitionBody(ctx.definitionBody(), flowConnectionUsage)

        return flowConnectionUsage
    }

    fun visitMessageDeclaration(
        ctx: SysmlParserParser.MessageDeclarationContext?,
        flowConnectionUsage: FlowConnectionUsage
    ) {
        if (ctx == null) return

        visitUsageDeclaration(ctx.usageDeclaration(), flowConnectionUsage)
        visitValuePart(ctx.valuePart(), flowConnectionUsage)
        visitItemFeatureMember(ctx.itemFeatureMember())?.let { SysmlParseUtil.addRelationship(flowConnectionUsage, it as Relationship) }
        ctx.messageEventMember()?.forEach { messageEventMemberContext ->
            visitMessageEventMember(messageEventMemberContext)?.let { SysmlParseUtil.addRelationship(flowConnectionUsage, it as Relationship) }
        }
    }

    override fun visitMessageEventMember(ctx: SysmlParserParser.MessageEventMemberContext?): Element? {
        if (ctx == null) return null

        val parameterMembership = registry.registerParameterMembership()

        visitMessageEvent(ctx.messageEvent())?.let { SysmlParseUtil.addRelatedElement(parameterMembership, it) }

        return parameterMembership
    }

    override fun visitMessageEvent(ctx: SysmlParserParser.MessageEventContext?): Element? {
        if (ctx == null) return null

        val eventOccurrenceUsage = registry.registerEventOccurrenceUsage()

        visitOwnedReferenceSubsetting(ctx.ownedReferenceSubsetting())?.let {
            eventOccurrenceUsage.ownedRelationship.add(
                it as Relationship
            )
        }

        return eventOccurrenceUsage
    }

    override fun visitFlowConnectionUsage(ctx: SysmlParserParser.FlowConnectionUsageContext?): Element? {
        if (ctx == null) return null

        val flowConnectionUsage = registry.registerFlowConnectionUsage()

        visitOccurrenceUsagePrefix(ctx.occurrenceUsagePrefix(), flowConnectionUsage)
        visitFlowConnectionDeclaration(ctx.flowConnectionDeclaration(), flowConnectionUsage)
        visitDefinitionBody(ctx.definitionBody(), flowConnectionUsage)

        return flowConnectionUsage
    }

    override fun visitSuccessionFlowConnectionKeyword(ctx: SysmlParserParser.SuccessionFlowConnectionKeywordContext?): Element? {
        return super.visitSuccessionFlowConnectionKeyword(ctx)
    }

    override fun visitSuccessionFlowConnectionUsage(ctx: SysmlParserParser.SuccessionFlowConnectionUsageContext?): Element? {
        if (ctx == null) return null

        val successionFlowConnectionUsage = registry.registerSuccessionFlowConnectionUsage()

        visitOccurrenceUsagePrefix(ctx.occurrenceUsagePrefix(), successionFlowConnectionUsage)
        visitFlowConnectionDeclaration(ctx.flowConnectionDeclaration(), successionFlowConnectionUsage)
        visitDefinitionBody(ctx.definitionBody(), successionFlowConnectionUsage)

        return successionFlowConnectionUsage
    }

    fun visitFlowConnectionDeclaration(
        ctx: SysmlParserParser.FlowConnectionDeclarationContext?,
        flowConnectionUsage: FlowConnectionUsage
    ) {
        if (ctx == null) return

        visitUsageDeclaration(ctx.usageDeclaration(), flowConnectionUsage)
        visitValuePart(ctx.valuePart(), flowConnectionUsage)
        if (ctx.OF() != null) {
            visitItemFeatureMember(ctx.itemFeatureMember())?.let { SysmlParseUtil.addRelationship(flowConnectionUsage, it as Relationship) }
        }
        ctx.flowEndMember()?.forEach { flowEndMemberContext ->
            visitFlowEndMember(flowEndMemberContext)?.let { SysmlParseUtil.addRelationship(flowConnectionUsage, it as Relationship) }
        }
    }

    override fun visitItemFeatureMember(ctx: SysmlParserParser.ItemFeatureMemberContext?): Element? {
        if (ctx == null) return null

        val featureMembership = registry.registerFeatureMembership()

        visitItemFeature(ctx.itemFeature())?.let { SysmlParseUtil.addRelatedElement(featureMembership, it) }

        return featureMembership
    }

    override fun visitItemFeature(ctx: SysmlParserParser.ItemFeatureContext?): Element? {
        if (ctx == null) return null

        val itemFeature = registry.registerItemFeature()
        visitPayloadFeature(ctx.payloadFeature(), itemFeature)

        return itemFeature
    }

    fun visitPayloadFeature(ctx: SysmlParserParser.PayloadFeatureContext?, feature: Feature) {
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
        visitOwnedFeatureTyping(ctx.ownedFeatureTyping())?.let { SysmlParseUtil.addRelationship(feature, it as Relationship) }
        visitOwnedMultiplicity(ctx.ownedMultiplicity())?.let { SysmlParseUtil.addRelationship(feature, it as Relationship) }
    }

    fun visitPayloadFeatureSpecializationPart(
        ctx: SysmlParserParser.PayloadFeatureSpecializationPartContext?,
        feature: Feature
    ) {
        //( -> FeatureSpecialization )+ MultiplicityPart? FeatureSpecialization*
        //	| MultiplicityPart FeatureSpecialization+
        if (ctx == null) return
        ctx.featureSpecialization().forEach { featureSpecializationContext ->
            visitFeatureSpecialization(featureSpecializationContext, feature)
        }
        if (ctx.multiplicityPart() != null) visitMultiplicityPart(ctx.multiplicityPart(), feature)
    }

    override fun visitFlowEndMember(ctx: SysmlParserParser.FlowEndMemberContext?): Element? {
        if (ctx == null) return null

        val endFeatureMembership = registry.registerEndFeatureMembership()

        visitFlowEnd(ctx.flowEnd())?.let { SysmlParseUtil.addRelatedElement(endFeatureMembership, it) }

        return endFeatureMembership
    }

    override fun visitFlowEnd(ctx: SysmlParserParser.FlowEndContext?): Element? {
        if (ctx == null) return null

        val itemFlowEnd = registry.registerItemFlowEnd()

        visitFlowEndSubsetting(ctx.flowEndSubsetting())?.let { SysmlParseUtil.addRelationship(itemFlowEnd, it as Relationship) }
        visitFlowFeatureMember(ctx.flowFeatureMember())?.let { SysmlParseUtil.addRelationship(itemFlowEnd, it as Relationship) }

        return itemFlowEnd
    }

    override fun visitFlowEndSubsetting(ctx: SysmlParserParser.FlowEndSubsettingContext?): Element? {
        if (ctx == null) return null

        val referenceSubsetting = registry.registerReferenceSubsetting()

        if (ctx.qualifiedName() != null) {
            registry.addReferenceAssignment(
                ReferenceAssignment(
                    referenceSubsetting,
                    "referencedFeature",
                    ctx.qualifiedName().text,
                    Feature::class
                )
            )
        } else {
            visitFeatureChainPrefix(ctx.featureChainPrefix())?.let {
                SysmlParseUtil.addRelatedElement(referenceSubsetting, it)
                referenceSubsetting.referencedFeature = it as Feature
            }
        }

        return referenceSubsetting
    }

    override fun visitFeatureChainPrefix(ctx: SysmlParserParser.FeatureChainPrefixContext?): Element? {
        if (ctx == null) return null

        val feature = registry.registerFeature()

        ctx.ownedFeatureChaining()?.forEach { ownedFeatureChainingContext ->
            visitOwnedFeatureChaining(ownedFeatureChainingContext)?.let { SysmlParseUtil.addRelationship(feature, it as Relationship) }
        }

        return feature
    }

    override fun visitFlowFeatureMember(ctx: SysmlParserParser.FlowFeatureMemberContext?): Element? {
        if (ctx == null) return null

        val featureMembership = registry.registerFeatureMembership()

        visitFlowFeature(ctx.flowFeature())?.let { SysmlParseUtil.addRelatedElement(featureMembership, it) }

        return featureMembership
    }

    override fun visitFlowFeature(ctx: SysmlParserParser.FlowFeatureContext?): Element? {
        if (ctx == null) return null

        val referenceUsage = registry.registerReferenceUsage()

        visitFlowRedefinition(ctx.flowRedefinition())?.let { SysmlParseUtil.addRelationship(referenceUsage, it as Relationship) }

        return referenceUsage
    }

    override fun visitFlowRedefinition(ctx: SysmlParserParser.FlowRedefinitionContext?): Element? {
        if (ctx == null) return null

        val redefinition = registry.registerRedefinition()

        //TODO 依赖前面的featureChain
/*        if (ctx.qualifiedName() != null) {
            registry.addReferenceAssignment(
                ReferenceAssignment(
                    redefinition,
                    "redefinedFeature",
                    ctx.qualifiedName().text,
                    Feature::class
                )
            )
        }*/

        return redefinition
    }

    override fun visitInterfaceKeyword(ctx: SysmlParserParser.InterfaceKeywordContext?): Element? {
        return super.visitInterfaceKeyword(ctx)
    }

    override fun visitInterfaceDefKeyword(ctx: SysmlParserParser.InterfaceDefKeywordContext?): Element? {
        return super.visitInterfaceDefKeyword(ctx)
    }

    override fun visitInterfaceDefinition(ctx: SysmlParserParser.InterfaceDefinitionContext?): Element? {
        if (ctx == null) return null

        val interfaceDefinition = registry.registerInterfaceDefinition()

        visitOccurrenceDefinitionPrefix(ctx.occurrenceDefinitionPrefix(), interfaceDefinition)
        visitDefinitionDeclaration(ctx.definitionDeclaration(), interfaceDefinition)
        visitInterfaceBody(ctx.interfaceBody(), interfaceDefinition)

        return interfaceDefinition
    }

    fun visitInterfaceBody(ctx: SysmlParserParser.InterfaceBodyContext?, type: Type) {
        if (ctx == null) return
        if (ctx.SEMI() != null) return

        registry.enterNamespace(type)
        ctx.interfaceBodyItem()?.forEach { interfaceBodyItemContext ->
            visitInterfaceBodyItem(interfaceBodyItemContext, type)
        }
        registry.exitNamespace()
    }

    fun visitInterfaceBodyItem(ctx: SysmlParserParser.InterfaceBodyItemContext?, type: Type) {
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
                visitEmptySuccessionMember(ctx.emptySuccessionMember())?.let { SysmlParseUtil.addRelationship(type, it as Relationship) }
                visitInterfaceOccurrenceUsageMember(ctx.interfaceOccurrenceUsageMember())?.let {
                    type.ownedRelationship.add(
                        it as Relationship
                    )
                }
            }

            ctx.aliasMember() != null -> visitAliasMember(ctx.aliasMember())?.let { SysmlParseUtil.addRelationship(type, it as Relationship) }
            ctx.importRule() != null -> visitImportRule(ctx.importRule())?.let { SysmlParseUtil.addRelationship(type, it as Relationship) }
        }
    }

    override fun visitInterfaceNonOccurrenceUsageMember(ctx: SysmlParserParser.InterfaceNonOccurrenceUsageMemberContext?): Element? {
        if (ctx == null) return null

        val featureMembership = registry.registerFeatureMembership()

        visitMemberPrefix(ctx.memberPrefix(), featureMembership)
        visitInterfaceNonOccurrenceUsageElement(ctx.interfaceNonOccurrenceUsageElement())?.let {
            featureMembership.ownedRelatedElement.add(
                it
            )
        }

        return featureMembership
    }

    override fun visitInterfaceNonOccurrenceUsageElement(ctx: SysmlParserParser.InterfaceNonOccurrenceUsageElementContext?): Element? {
        if (ctx == null) return null

        return when {
            ctx.referenceUsage() != null -> visitReferenceUsage(ctx.referenceUsage())
            ctx.attributeUsage() != null -> visitAttributeUsage(ctx.attributeUsage())
            ctx.enumerationUsage() != null -> visitEnumerationUsage(ctx.enumerationUsage())
            ctx.bindingConnectorAsUsage() != null -> visitBindingConnectorAsUsage(ctx.bindingConnectorAsUsage())
            ctx.successionAsUsage() != null -> visitSuccessionAsUsage(ctx.successionAsUsage())
            else -> throw ParsingException("InterfaceNonOccurrenceUsageElement")
        }
    }

    override fun visitInterfaceOccurrenceUsageMember(ctx: SysmlParserParser.InterfaceOccurrenceUsageMemberContext?): Element? {
        if (ctx == null) return null

        val featureMembership = registry.registerFeatureMembership()

        visitMemberPrefix(ctx.memberPrefix(), featureMembership)
        visitInterfaceOccurrenceUsageElement(ctx.interfaceOccurrenceUsageElement())?.let {
            featureMembership.ownedRelatedElement.add(
                it
            )
        }

        return featureMembership
    }

    override fun visitInterfaceOccurrenceUsageElement(ctx: SysmlParserParser.InterfaceOccurrenceUsageElementContext?): Element? {
        if (ctx == null) return null

        return when {
            ctx.defaultInterfaceEnd() != null -> visitDefaultInterfaceEnd(ctx.defaultInterfaceEnd())
            ctx.structureUsageElement() != null -> visitStructureUsageElement(ctx.structureUsageElement())
            ctx.behaviorUsageElement() != null -> visitBehaviorUsageElement(ctx.behaviorUsageElement())
            else -> throw ParsingException("InterfaceOccurrenceUsageElement")
        }
    }

    override fun visitDefaultInterfaceEnd(ctx: SysmlParserParser.DefaultInterfaceEndContext?): Element? {
        if (ctx == null) return null

        val portUsage = registry.registerPortUsage()

        if (ctx.featureDirection() != null) {
            portUsage.direction = SysmlParseUtil.featureDirectionFromStr(ctx.featureDirection().text)
        }
        ctx.ABSTRACT()?.let { portUsage.isAbstract = true }
        ctx.VARIATION()?.let { portUsage.isVariation = true }
        ctx.END().let { portUsage.isEnd = true }
        visitUsage(ctx.usage(), portUsage)

        return portUsage
    }

    override fun visitInterfaceUsageKeyword(ctx: SysmlParserParser.InterfaceUsageKeywordContext?): Element? {
        return super.visitInterfaceUsageKeyword(ctx)
    }

    override fun visitInterfaceUsage(ctx: SysmlParserParser.InterfaceUsageContext?): Element? {
        if (ctx == null) return null

        val interfaceUsage = registry.registerInterfaceUsage()

        visitOccurrenceUsagePrefix(ctx.occurrenceUsagePrefix(), interfaceUsage)
        visitInterfaceUsageDeclaration(ctx.interfaceUsageDeclaration(), interfaceUsage)
        visitInterfaceBody(ctx.interfaceBody())

        return interfaceUsage
    }

    fun visitInterfaceUsageDeclaration(
        ctx: SysmlParserParser.InterfaceUsageDeclarationContext?,
        interfaceUsage: InterfaceUsage
    ) {
        if (ctx == null) return

        visitUsageDeclaration(ctx.usageDeclaration(), interfaceUsage)
        visitInterfacePart(ctx.interfacePart(), interfaceUsage)
    }

    fun visitInterfacePart(ctx: SysmlParserParser.InterfacePartContext?, interfaceUsage: InterfaceUsage) {
        if (ctx == null) return

        if (ctx.binaryInterfacePart() != null) {
            visitBinaryInterfacePart(ctx.binaryInterfacePart(), interfaceUsage)
        } else {
            visitNaryInterfacePart(ctx.naryInterfacePart(), interfaceUsage)
        }
    }

    fun visitBinaryInterfacePart(ctx: SysmlParserParser.BinaryInterfacePartContext?, interfaceUsage: InterfaceUsage) {
        if (ctx == null) return

        ctx.interfaceEndMember()?.forEach { interfaceEndMemberContext ->
            visitInterfaceEndMember(interfaceEndMemberContext)?.let { SysmlParseUtil.addRelationship(interfaceUsage, it as Relationship) }
        }
    }

    fun visitNaryInterfacePart(ctx: SysmlParserParser.NaryInterfacePartContext?, interfaceUsage: InterfaceUsage) {
        if (ctx == null) return

        ctx.interfaceEndMember()?.forEach { interfaceEndMemberContext ->
            visitInterfaceEndMember(interfaceEndMemberContext)?.let { SysmlParseUtil.addRelationship(interfaceUsage, it as Relationship) }
        }
    }

    override fun visitInterfaceEndMember(ctx: SysmlParserParser.InterfaceEndMemberContext?): Element? {
        if (ctx == null) return null

        val endFeatureMembership = registry.registerEndFeatureMembership()

        visitInterfaceEnd(ctx.interfaceEnd())?.let { SysmlParseUtil.addRelatedElement(endFeatureMembership, it) }

        return endFeatureMembership
    }

    override fun visitInterfaceEnd(ctx: SysmlParserParser.InterfaceEndContext?): Element? {
        if (ctx == null) return null

        val portUsage = registry.registerPortUsage()

        if (ctx.referencesKeyword() != null) portUsage.declaredName = ctx.name().text
        visitOwnedReferenceSubsetting(ctx.ownedReferenceSubsetting())?.let { SysmlParseUtil.addRelationship(portUsage, it as Relationship) }
        visitOwnedMultiplicity(ctx.ownedMultiplicity())?.let { SysmlParseUtil.addRelationship(portUsage, it as Relationship) }

        return portUsage
    }

    override fun visitAllocationKeyword(ctx: SysmlParserParser.AllocationKeywordContext?): Element? {
        return super.visitAllocationKeyword(ctx)
    }

    override fun visitAllocationDefKeyword(ctx: SysmlParserParser.AllocationDefKeywordContext?): Element? {
        return super.visitAllocationDefKeyword(ctx)
    }

    override fun visitAllocationDefinition(ctx: SysmlParserParser.AllocationDefinitionContext?): Element? {
        if (ctx == null) return null
        val allocationDefinition: AllocationDefinition = registry.registerAllocationDefinition()

        visitOccurrenceDefinitionPrefix(ctx.occurrenceDefinitionPrefix(), allocationDefinition)
        visitDefinition(ctx.definition(), allocationDefinition)
        return allocationDefinition
    }

    override fun visitAllocationUsageKeyword(ctx: SysmlParserParser.AllocationUsageKeywordContext?): Element? {
        return super.visitAllocationUsageKeyword(ctx)
    }

    override fun visitAllocateKeyword(ctx: SysmlParserParser.AllocateKeywordContext?): Element? {
        return super.visitAllocateKeyword(ctx)
    }

    override fun visitAllocationUsage(ctx: SysmlParserParser.AllocationUsageContext?): Element? {
        if (ctx == null) return null

        val allocationUsage = registry.registerAllocationUsage()

        visitOccurrenceUsagePrefix(ctx.occurrenceUsagePrefix(), allocationUsage)
        visitAllocationUsageDeclaration(ctx.allocationUsageDeclaration(), allocationUsage)
        visitUsageBody(ctx.usageBody(), allocationUsage)

        return allocationUsage
    }

    fun visitAllocationUsageDeclaration(
        ctx: SysmlParserParser.AllocationUsageDeclarationContext?,
        allocationUsage: AllocationUsage
    ) {
        if (ctx == null) return

        visitUsageDeclaration(ctx.usageDeclaration(), allocationUsage)
        visitConnectorPart(ctx.connectorPart(), allocationUsage)
    }

    override fun visitActionKeyword(ctx: SysmlParserParser.ActionKeywordContext?): Element? {
        return super.visitActionKeyword(ctx)
    }

    override fun visitActionDefKeyword(ctx: SysmlParserParser.ActionDefKeywordContext?): Element? {
        return super.visitActionDefKeyword(ctx)
    }

    override fun visitActionDefinition(ctx: SysmlParserParser.ActionDefinitionContext?): Element? {
        if (ctx == null) return null

        val actionDefinition = registry.registerActionDefinition()

        visitOccurrenceDefinitionPrefix(ctx.occurrenceDefinitionPrefix(), actionDefinition)
        visitDefinitionDeclaration(ctx.definitionDeclaration(), actionDefinition)
        visitActionBody(ctx.actionBody(), actionDefinition)
        return actionDefinition
    }

    fun visitActionBody(ctx: SysmlParserParser.ActionBodyContext?, type: Type) {
        if (ctx == null) return
        if (ctx.SEMI() != null) return

        registry.enterNamespace(type)
        ctx.actionBodyItem()?.forEach { actionBodyItemContext ->
            visitActionBodyItem(actionBodyItemContext, type)
        }
        registry.exitNamespace()
    }

    // Ignore EmptySuccessionMember
    fun visitActionBodyItem(ctx: SysmlParserParser.ActionBodyItemContext?, type: Type) {
        if (ctx == null) return
        when {
            ctx.importRule() != null -> SysmlParseUtil.addRelationship(type, visitImportRule(ctx.importRule()) as Relationship)
            ctx.aliasMember() != null -> SysmlParseUtil.addRelationship(type, visitAliasMember(ctx.aliasMember()) as Relationship)
            ctx.definitionMember() != null -> SysmlParseUtil.addRelationship(type, visitDefinitionMember(ctx.definitionMember()) as Relationship)
            ctx.variantUsageMember() != null -> SysmlParseUtil.addRelationship(type, visitVariantUsageMember(ctx.variantUsageMember()) as Relationship)
            ctx.nonOccurrenceUsageMember() != null -> SysmlParseUtil.addRelationship(type, visitNonOccurrenceUsageMember(ctx.nonOccurrenceUsageMember()) as Relationship)
            ctx.structureUsageMember() != null -> {
                /*ctx.emptySuccessionMember()
                    ?.let { SysmlParseUtil.addRelationship(type, visitEmptySuccessionMember(ctx.emptySuccessionMember()) as Relationship) }*/
                SysmlParseUtil.addRelationship(type, visitStructureUsageMember(ctx.structureUsageMember()) as Relationship)
            }

            ctx.initialNodeMember() != null -> {
                SysmlParseUtil.addRelationship(type, visitInitialNodeMember(ctx.initialNodeMember()) as Relationship)
                ctx.targetSuccessionMember()?.forEach { targetSuccessionMemberContext ->
                    SysmlParseUtil.addRelationship(type, visitTargetSuccessionMember(targetSuccessionMemberContext) as Relationship)
                }
            }

            (ctx.behaviorUsageMember() != null) or (ctx.actionNodeMember() != null) -> {
                /*                ctx.emptySuccessionMember()
                                    ?.let { SysmlParseUtil.addRelationship(type, visitEmptySuccessionMember(ctx.emptySuccessionMember()) as Relationship) }*/
                ctx.behaviorUsageMember()
                    ?.let { SysmlParseUtil.addRelationship(type, visitBehaviorUsageMember(it) as Relationship) }
                ctx.actionNodeMember()?.let { SysmlParseUtil.addRelationship(type, visitActionNodeMember(it) as Relationship) }
                ctx.targetSuccessionMember()?.forEach { targetSuccessionMemberContext ->
                    SysmlParseUtil.addRelationship(type, visitTargetSuccessionMember(targetSuccessionMemberContext) as Relationship)
                }
            }

            ctx.guardedSuccessionMember() != null -> {
                SysmlParseUtil.addRelationship(type, visitGuardedSuccessionMember(ctx.guardedSuccessionMember()) as Relationship)
            }

        }
    }

    override fun visitInitialNodeMember(ctx: SysmlParserParser.InitialNodeMemberContext?): Element? {
        if (ctx == null) return null

        val membership = registry.registerMembership()

        visitMemberPrefix(ctx.memberPrefix(), membership)
        if (ctx.qualifiedName() != null) {
            registry.addReferenceAssignment(
                ReferenceAssignment(
                    membership,
                    "memberElement",
                    ctx.qualifiedName().text,
                    Element::class
                )
            )
        }
        visitRelationshipBody(ctx.relationshipBody(), membership)

        return membership
    }

    override fun visitActionNodeMember(ctx: SysmlParserParser.ActionNodeMemberContext?): Element? {
        if (ctx == null) return null

        val featureMembership = registry.registerFeatureMembership()

        visitMemberPrefix(ctx.memberPrefix(), featureMembership)
        visitActionNode(ctx.actionNode())?.let { SysmlParseUtil.addRelatedElement(featureMembership, it) }

        return featureMembership
    }

    override fun visitTargetSuccessionMember(ctx: SysmlParserParser.TargetSuccessionMemberContext?): Element? {
        if (ctx == null) return null

        val featureMembership = registry.registerFeatureMembership()

        visitMemberPrefix(ctx.memberPrefix(), featureMembership)
        visitActionTargetSuccession(ctx.actionTargetSuccession())?.let { SysmlParseUtil.addRelatedElement(featureMembership, it) }

        return featureMembership
    }

    override fun visitGuardedSuccessionMember(ctx: SysmlParserParser.GuardedSuccessionMemberContext?): Element? {
        if (ctx == null) return null

        val featureMembership = registry.registerFeatureMembership()

        visitGuardedSuccession(ctx.guardedSuccession())?.let { SysmlParseUtil.addRelatedElement(featureMembership, it) }

        return featureMembership
    }

    override fun visitActionUsageKeyword(ctx: SysmlParserParser.ActionUsageKeywordContext?): Element? {
        return super.visitActionUsageKeyword(ctx)
    }

    override fun visitActionUsage(ctx: SysmlParserParser.ActionUsageContext?): Element? {
        if (ctx == null) return null

        val actionUsage = registry.registerActionUsage()

        visitOccurrenceUsagePrefix(ctx.occurrenceUsagePrefix(), actionUsage)
        visitActionUsageDeclaration(ctx.actionUsageDeclaration(), actionUsage)
        visitActionBody(ctx.actionBody(), actionUsage)

        return actionUsage
    }

    override fun visitPerformActionUsage(ctx: SysmlParserParser.PerformActionUsageContext?): Element? {
        if (ctx == null) return null

        val performActionUsage = registry.registerPerformActionUsage()

        visitOccurrenceUsagePrefix(ctx.occurrenceUsagePrefix(), performActionUsage)
        visitPerformActionUsageDeclaration(ctx.performActionUsageDeclaration(), performActionUsage)
        visitActionBody(ctx.actionBody(), performActionUsage)

        return performActionUsage
    }

    fun visitPerformActionUsageDeclaration(
        ctx: SysmlParserParser.PerformActionUsageDeclarationContext?,
        actionUsage: ActionUsage
    ) {
        if (ctx == null) return

        if (ctx.ownedReferenceSubsetting() != null) {
            visitOwnedReferenceSubsetting(ctx.ownedReferenceSubsetting())?.let { SysmlParseUtil.addRelationship(actionUsage, it as Relationship) }
            visitFeatureSpecializationPart(ctx.featureSpecializationPart(), actionUsage)
        } else if (ctx.actionUsageKeyword() != null) {
            visitUsageDeclaration(ctx.usageDeclaration(), actionUsage)
        }
        visitValuePart(ctx.valuePart(), actionUsage)
    }

    fun visitActionUsageDeclaration(ctx: SysmlParserParser.ActionUsageDeclarationContext?, actionUsage: ActionUsage) {
        if (ctx == null) return

        visitUsageDeclaration(ctx.usageDeclaration(), actionUsage)
        visitValuePart(ctx.valuePart(), actionUsage)
    }

    override fun visitActionNode(ctx: SysmlParserParser.ActionNodeContext?): Element? {
        if (ctx == null) return null

        return when {
            ctx.sendNode() != null -> visitSendNode(ctx.sendNode())
            ctx.acceptNode() != null -> visitAcceptNode(ctx.acceptNode())
            ctx.assignmentNode() != null -> visitAssignmentNode(ctx.assignmentNode())
            ctx.ifNode() != null -> visitIfNode(ctx.ifNode())
            ctx.whileLoopNode() != null -> visitWhileLoopNode(ctx.whileLoopNode())
            ctx.forLoopNode() != null -> visitForLoopNode(ctx.forLoopNode())
            ctx.controlNode() != null -> visitControlNode(ctx.controlNode())
            else -> throw ParsingException("ActionNode")
        }
    }

    fun visitActionNodeUsageDeclaration(
        ctx: SysmlParserParser.ActionNodeUsageDeclarationContext?,
        actionUsage: ActionUsage
    ) {
        if (ctx == null) return
        visitUsageDeclaration(ctx.usageDeclaration(), actionUsage)
    }

    fun visitActionNodePrefix(ctx: SysmlParserParser.ActionNodePrefixContext?, actionUsage: ActionUsage) {
        if (ctx == null) return
        visitOccurrenceUsagePrefix(ctx.occurrenceUsagePrefix(), actionUsage)
        visitActionNodeUsageDeclaration(ctx.actionNodeUsageDeclaration(), actionUsage)
    }

    override fun visitAcceptNode(ctx: SysmlParserParser.AcceptNodeContext?): Element? {
        if (ctx == null) return null

        val acceptActionUsage = registry.registerAcceptActionUsage()

        visitOccurrenceUsagePrefix(ctx.occurrenceUsagePrefix(), acceptActionUsage)
        visitAcceptNodeDeclaration(ctx.acceptNodeDeclaration(), acceptActionUsage)
        visitActionBody(ctx.actionBody(), acceptActionUsage)

        return acceptActionUsage
    }

    fun visitAcceptNodeDeclaration(
        ctx: SysmlParserParser.AcceptNodeDeclarationContext?,
        actionUsage: ActionUsage
    ) {
        if (ctx == null) return
        visitActionNodeUsageDeclaration(ctx.actionNodeUsageDeclaration(), actionUsage)
        visitAcceptParameterPart(ctx.acceptParameterPart(), actionUsage)
    }

    fun visitAcceptParameterPart(ctx: SysmlParserParser.AcceptParameterPartContext?, actionUsage: ActionUsage) {
        if (ctx == null) return

        visitPayloadParameterMember(ctx.payloadParameterMember())?.let { SysmlParseUtil.addRelationship(actionUsage, it as Relationship) }
        if (ctx.VIA() != null) {
            visitNodeParameterMember(ctx.nodeParameterMember())?.let { SysmlParseUtil.addRelationship(actionUsage, it as Relationship) }
        }

    }

    override fun visitPayloadParameterMember(ctx: SysmlParserParser.PayloadParameterMemberContext?): Element? {
        if (ctx == null) return null

        val parameterMembership = registry.registerParameterMembership()

        visitPayloadParameter(ctx.payloadParameter())?.let { SysmlParseUtil.addRelatedElement(parameterMembership, it) }

        return parameterMembership
    }

    override fun visitPayloadParameter(ctx: SysmlParserParser.PayloadParameterContext?): Element? {
        if (ctx == null) return null

        val referenceUsage = registry.registerReferenceUsage()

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

    fun visitTriggerValuePart(ctx: SysmlParserParser.TriggerValuePartContext?, feature: Feature) {
        if (ctx == null) return
        visitTriggerFeatureValue(ctx.triggerFeatureValue())?.let { SysmlParseUtil.addRelationship(feature, it as Relationship) }
    }

    override fun visitTriggerFeatureValue(ctx: SysmlParserParser.TriggerFeatureValueContext?): Element? {
        if (ctx == null) return null

        val featureValue = registry.registerFeatureValue()

        visitTriggerExpression(ctx.triggerExpression())?.let { SysmlParseUtil.addRelatedElement(featureValue, it) }

        return featureValue
    }

    override fun visitTriggerExpression(ctx: SysmlParserParser.TriggerExpressionContext?): Element? {
        if (ctx == null) return null

        val triggerInvocationExpression = registry.registerTriggerInvocationExpression()

        if (ctx.timeTriggerKind() != null) {
            triggerInvocationExpression.kind = SysmlParseUtil.triggerKindFromStr(ctx.timeTriggerKind().text)
            visitArgumentMember(ctx.argumentMember())?.let { SysmlParseUtil.addRelationship(triggerInvocationExpression, it as Relationship) }
        } else {
            triggerInvocationExpression.kind = SysmlParseUtil.triggerKindFromStr(ctx.changeTriggerKind().text)
            visitArgumentExpressionMember(ctx.argumentExpressionMember())?.let {
                triggerInvocationExpression.ownedRelationship.add(
                    it as Relationship
                )
            }
        }

        return triggerInvocationExpression
    }

    override fun visitTimeTriggerKind(ctx: SysmlParserParser.TimeTriggerKindContext?): Element? {
        return super.visitTimeTriggerKind(ctx)
    }

    override fun visitChangeTriggerKind(ctx: SysmlParserParser.ChangeTriggerKindContext?): Element? {
        return super.visitChangeTriggerKind(ctx)
    }

    override fun visitArgumentExpressionMember(ctx: SysmlParserParser.ArgumentExpressionMemberContext?): Element? {
        if (ctx == null) return null

        val parameterMembership = registry.registerParameterMembership()

        visitArgumentExpression(ctx.argumentExpression())?.let { SysmlParseUtil.addRelatedElement(parameterMembership, it) }

        return parameterMembership
    }

    override fun visitArgumentExpression(ctx: SysmlParserParser.ArgumentExpressionContext?): Element? {
        if (ctx == null) return null

        val feature = registry.registerFeature()

        visitArgumentExpressionValue(ctx.argumentExpressionValue())?.let { SysmlParseUtil.addRelationship(feature, it as Relationship) }

        return feature
    }

    override fun visitArgumentExpressionValue(ctx: SysmlParserParser.ArgumentExpressionValueContext?): Element? {
        if (ctx == null) return null

        val featureValue = registry.registerFeatureValue()

        visitOwnedExpressionReference(ctx.ownedExpressionReference())?.let { SysmlParseUtil.addRelatedElement(featureValue, it) }

        return featureValue
    }

    override fun visitSendNode(ctx: SysmlParserParser.SendNodeContext?): Element? {
        if (ctx == null) return null

        val sendActionUsage = registry.registerSendActionUsage()

        visitOccurrenceUsagePrefix(ctx.occurrenceUsagePrefix(), sendActionUsage)
        visitSendNodeDeclaration(ctx.sendNodeDeclaration(), sendActionUsage)
        visitActionBody(ctx.actionBody(), sendActionUsage)

        return sendActionUsage
    }

    fun visitSendNodeDeclaration(
        ctx: SysmlParserParser.SendNodeDeclarationContext?,
        actionUsage: ActionUsage
    ) {
        if (ctx == null) return
        visitActionNodeUsageDeclaration(ctx.actionNodeUsageDeclaration(), actionUsage)
        val iterator = ctx.nodeParameterMember().iterator()
        visitNodeParameterMember(iterator.next())?.let { SysmlParseUtil.addRelationship(actionUsage, it as Relationship) }
        if (ctx.VIA() != null) {
            visitNodeParameterMember(iterator.next())?.let { SysmlParseUtil.addRelationship(actionUsage, it as Relationship) }
        } else {
            visitEmptyParameterMember(ctx.emptyParameterMember()[0])?.let { SysmlParseUtil.addRelationship(actionUsage, it as Relationship) }
        }
        if (ctx.TO() != null) {
            visitNodeParameterMember(iterator.next())?.let { SysmlParseUtil.addRelationship(actionUsage, it as Relationship) }
        } else {
            visitEmptyParameterMember(ctx.emptyParameterMember()[0])?.let { SysmlParseUtil.addRelationship(actionUsage, it as Relationship) }
        }
    }

    override fun visitNodeParameterMember(ctx: SysmlParserParser.NodeParameterMemberContext?): Element? {
        if (ctx == null) return null

        val parameterMembership = registry.registerParameterMembership()

        visitNodeParameter(ctx.nodeParameter())?.let { SysmlParseUtil.addRelatedElement(parameterMembership, it) }

        return parameterMembership
    }

    override fun visitNodeParameter(ctx: SysmlParserParser.NodeParameterContext?): Element? {
        if (ctx == null) return null

        val referenceUsage = registry.registerReferenceUsage()

        visitFeatureBinding(ctx.featureBinding())?.let { SysmlParseUtil.addRelationship(referenceUsage, it as Relationship) }

        return referenceUsage
    }

    override fun visitFeatureBinding(ctx: SysmlParserParser.FeatureBindingContext?): Element? {
        if (ctx == null) return null

        val featureValue = registry.registerFeatureValue()

        visitOwnedExpression(ctx.ownedExpression())?.let { SysmlParseUtil.addRelatedElement(featureValue, it) }

        return featureValue
    }

    override fun visitAssignmentNode(ctx: SysmlParserParser.AssignmentNodeContext?): Element? {
        if (ctx == null) return null

        val assignmentActionUsage = registry.registerAssignmentActionUsage()

        visitOccurrenceUsagePrefix(ctx.occurrenceUsagePrefix(), assignmentActionUsage)
        visitAssignmentNodeDeclaration(ctx.assignmentNodeDeclaration(), assignmentActionUsage)
        visitActionBody(ctx.actionBody(), assignmentActionUsage)

        return assignmentActionUsage
    }

    fun visitAssignmentNodeDeclaration(
        ctx: SysmlParserParser.AssignmentNodeDeclarationContext?,
        actionUsage: ActionUsage
    ) {
        if (ctx == null) return
        visitActionNodeUsageDeclaration(ctx.actionNodeUsageDeclaration(), actionUsage)
        visitAssignmentTargetMember(ctx.assignmentTargetMember())?.let { SysmlParseUtil.addRelationship(actionUsage, it as Relationship) }
        visitFeatureChainMember(ctx.featureChainMember())?.let { SysmlParseUtil.addRelationship(actionUsage, it as Relationship) }
        visitNodeParameterMember(ctx.nodeParameterMember())?.let { SysmlParseUtil.addRelationship(actionUsage, it as Relationship) }
    }

    override fun visitFeatureChainMember(ctx: SysmlParserParser.FeatureChainMemberContext?): Element? {
        if (ctx == null) return null

        val membership = registry.registerMembership()

        if (ctx.qualifiedName() != null) {
            //TODO 依赖前面的元素组成featureChain
/*            registry.addReferenceAssignment(
                ReferenceAssignment(
                    membership,
                    "memberElement",
                    ctx.qualifiedName().text,
                    Element::class
                )
            )*/
        } else {
            return visitOwnedFeatureChainMember(ctx.ownedFeatureChainMember())
        }

        return membership
    }

    override fun visitOwnedFeatureChainMember(ctx: SysmlParserParser.OwnedFeatureChainMemberContext?): Element? {
        if (ctx == null) return null

        val owningMembership = registry.registerOwningMembership()

        visitOwnedFeatureChain(ctx.ownedFeatureChain())?.let { SysmlParseUtil.addRelatedElement(owningMembership, it) }

        return owningMembership
    }

    override fun visitAssignmentTargetMember(ctx: SysmlParserParser.AssignmentTargetMemberContext?): Element? {
        if (ctx == null) return null

        val parameterMembership = registry.registerParameterMembership()

        visitTargetParameter(ctx.targetParameter())?.let { SysmlParseUtil.addRelatedElement(parameterMembership, it) }

        return parameterMembership
    }

    override fun visitTargetParameter(ctx: SysmlParserParser.TargetParameterContext?): Element? {
        if (ctx == null) return null

        val referenceUsage = registry.registerReferenceUsage()

        if (ctx.targetBinding() != null) {
            visitTargetBinding(ctx.targetBinding())?.let { SysmlParseUtil.addRelationship(referenceUsage, it as Relationship) }
        }
        visitTargetFeatureMember(ctx.targetFeatureMember())?.let { SysmlParseUtil.addRelationship(referenceUsage, it as Relationship) }

        return referenceUsage
    }

    override fun visitTargetFeatureMember(ctx: SysmlParserParser.TargetFeatureMemberContext?): Element? {
        if (ctx == null) return null

        val featureMembership = registry.registerFeatureMembership()

        visitTargetFeature(ctx.targetFeature())?.let { SysmlParseUtil.addRelatedElement(featureMembership, it) }

        return featureMembership
    }

    override fun visitTargetFeature(ctx: SysmlParserParser.TargetFeatureContext?): Element? {
        if (ctx == null) return null

        val referenceUsage = registry.registerReferenceUsage()

        visitTargetAccessedFeatureMember(ctx.targetAccessedFeatureMember())?.let {
            referenceUsage.ownedRelationship.add(
                it as Relationship
            )
        }

        return referenceUsage
    }

    override fun visitTargetAccessedFeatureMember(ctx: SysmlParserParser.TargetAccessedFeatureMemberContext?): Element? {
        if (ctx == null) return null

        val featureMembership = registry.registerFeatureMembership()

        visitEmptyUsage(ctx.emptyUsage())?.let { SysmlParseUtil.addRelatedElement(featureMembership, it) }

        return featureMembership
    }

    override fun visitTargetBinding(ctx: SysmlParserParser.TargetBindingContext?): Element? {
        if (ctx == null) return null

        val featureValue = registry.registerFeatureValue()

        visitTargetExpression(ctx.targetExpression())?.let { SysmlParseUtil.addRelatedElement(featureValue, it) }

        return featureValue
    }

    override fun visitTargetExpression(ctx: SysmlParserParser.TargetExpressionContext?): Element? {
        if (ctx == null) return null

        var targetExpression = visitBaseExpression(ctx.baseExpression()) as Expression
        var index = 1
        while (index < ctx.children.size) {
            when (ctx.children[index].text) {
                "." -> {
                    when (val tree = ctx.children[index + 1]) {
                        is FeatureChainMemberContext -> {
                            val newExpression = registry.registerFeatureChainExpression()
                            newExpression.argument.add(targetExpression)
                            newExpression.ownedRelationship.add(visitFeatureChainMember(tree) as Relationship)
                            targetExpression = newExpression
                            index += 2
                        }
                        is ExpressionBodyMemberContext -> {
                            val newExpression = registry.registerCollectExpression()
                            newExpression.argument.add(targetExpression)
                            newExpression.ownedRelationship.add(visitExpressionBodyMember(tree) as Relationship)
                            targetExpression = newExpression
                            index += 2
                        }
                    }
                }
                "[" -> {
                    val newExpression = registry.registerOperatorExpression()
                    newExpression.argument.add(targetExpression)
                    newExpression.operator = "["
                    newExpression.argument.add(visitSequenceExpression(ctx.children[index + 2] as SequenceExpressionContext) as Expression)
                    targetExpression = newExpression
                    index += 4
                }
                "->" -> {
                    val newExpression = registry.registerInvocationExpression()
                    newExpression.argument.add(targetExpression)
                    newExpression.ownedRelationship.add(visitReferenceTyping(ctx.children[index + 1] as ReferenceTypingContext) as Relationship)
                    when (val tree = ctx.children[index + 2]) {
                        is ExpressionBodyMemberContext -> newExpression.ownedRelationship.add(visitExpressionBodyMember(tree) as Relationship)
                        is FunctionReferenceMemberContext -> newExpression.ownedRelationship.add(visitFunctionReferenceMember(tree) as Relationship)
                        is ArgumentListContext -> visitArgumentList(tree, newExpression)
                    }
                    targetExpression = newExpression
                    index += 3
                }
                ".?" -> {
                    val newExpression = registry.registerSelectExpression()
                    newExpression.argument.add(targetExpression)
                    newExpression.ownedRelationship.add(visitExpressionBodyMember(ctx.children[index + 1] as ExpressionBodyMemberContext) as Relationship)
                    targetExpression = newExpression
                    index += 2
                }
            }
        }

        return null
    }

    override fun visitExpressionParameterMember(ctx: SysmlParserParser.ExpressionParameterMemberContext?): Element? {
        if (ctx == null) return null

        val parameterMembership = registry.registerParameterMembership()

        visitOwnedExpression(ctx.ownedExpression())?.let { SysmlParseUtil.addRelatedElement(parameterMembership, it) }

        return parameterMembership
    }

    override fun visitIfNode(ctx: SysmlParserParser.IfNodeContext?): Element? {
        if (ctx == null) return null

        val ifActionUsage = registry.registerIfActionUsage()

        visitActionNodePrefix(ctx.actionNodePrefix(), ifActionUsage)
        visitExpressionParameterMember(ctx.expressionParameterMember())?.let { SysmlParseUtil.addRelationship(ifActionUsage, it as Relationship) }
        visitActionBodyParameterMember(ctx.actionBodyParameterMember()[0])?.let { SysmlParseUtil.addRelationship(ifActionUsage, it as Relationship) }
        if (ctx.ELSE() != null) {
            if (ctx.ifNodeParameterMember() != null) {
                visitIfNodeParameterMember(ctx.ifNodeParameterMember())?.let { SysmlParseUtil.addRelationship(ifActionUsage, it as Relationship) }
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

    override fun visitActionBodyParameterMember(ctx: SysmlParserParser.ActionBodyParameterMemberContext?): Element? {
        if (ctx == null) return null

        val parameterMembership = registry.registerParameterMembership()

        visitActionBodyParameter(ctx.actionBodyParameter())?.let { SysmlParseUtil.addRelatedElement(parameterMembership, it) }

        return parameterMembership
    }

    override fun visitActionBodyParameter(ctx: SysmlParserParser.ActionBodyParameterContext?): Element? {
        if (ctx == null) return null

        val actionUsage = registry.registerActionUsage()

        visitUsageDeclaration(ctx.usageDeclaration(), actionUsage)

        registry.enterNamespace(actionUsage)
        ctx.actionBodyItem().forEach { actionBodyItemContext ->
            visitActionBodyItem(actionBodyItemContext, actionUsage)
        }
        registry.exitNamespace()

        return actionUsage
    }

    override fun visitIfNodeParameterMember(ctx: SysmlParserParser.IfNodeParameterMemberContext?): Element? {
        if (ctx == null) return null

        val parameterMembership = registry.registerParameterMembership()

        visitIfNode(ctx.ifNode())?.let { SysmlParseUtil.addRelatedElement(parameterMembership, it) }

        return parameterMembership
    }

    override fun visitWhileLoopNode(ctx: SysmlParserParser.WhileLoopNodeContext?): Element? {
        if (ctx == null) return null

        val whileLoopActionUsage = registry.registerWhileLoopActionUsage()

        visitActionNodePrefix(ctx.actionNodePrefix(), whileLoopActionUsage)
        val iterator = ctx.expressionParameterMember().iterator()
        if (ctx.WHILE() != null) {
            visitExpressionParameterMember(iterator.next())?.let { SysmlParseUtil.addRelationship(whileLoopActionUsage, it as Relationship) }
        } else if (ctx.LOOP() != null) {
            visitEmptyParameterMember(ctx.emptyParameterMember())?.let { SysmlParseUtil.addRelationship(whileLoopActionUsage, it as Relationship) }
        }
        visitActionBodyParameterMember(ctx.actionBodyParameterMember())?.let {
            whileLoopActionUsage.ownedRelationship.add(
                it as Relationship
            )
        }
        if (ctx.UNTIL() != null) {
            visitExpressionParameterMember(iterator.next())?.let { SysmlParseUtil.addRelationship(whileLoopActionUsage, it as Relationship) }
        }

        return whileLoopActionUsage
    }

    override fun visitForLoopNode(ctx: SysmlParserParser.ForLoopNodeContext?): Element? {
        if (ctx == null) return null

        val forLoopActionUsage = registry.registerForLoopActionUsage()

        visitActionNodePrefix(ctx.actionNodePrefix(), forLoopActionUsage)
        visitForVariableDeclarationMember(ctx.forVariableDeclarationMember())?.let {
            forLoopActionUsage.ownedRelationship.add(
                it as Relationship
            )
        }
        visitNodeParameterMember(ctx.nodeParameterMember())?.let { SysmlParseUtil.addRelationship(forLoopActionUsage, it as Relationship) }
        visitActionBodyParameterMember(ctx.actionBodyParameterMember())?.let {
            forLoopActionUsage.ownedRelationship.add(
                it as Relationship
            )
        }

        return forLoopActionUsage
    }

    override fun visitForVariableDeclarationMember(ctx: SysmlParserParser.ForVariableDeclarationMemberContext?): Element? {
        if (ctx == null) return null

        val featureMembership = registry.registerFeatureMembership()

        visitForVariableDeclaration(ctx.forVariableDeclaration())?.let { SysmlParseUtil.addRelatedElement(featureMembership, it) }

        return featureMembership
    }

    override fun visitForVariableDeclaration(ctx: SysmlParserParser.ForVariableDeclarationContext?): Element? {
        if (ctx == null) return null

        val referenceUsage = registry.registerReferenceUsage()

        visitUsageDeclaration(ctx.usageDeclaration(), referenceUsage)

        return referenceUsage
    }

    override fun visitControlNode(ctx: SysmlParserParser.ControlNodeContext?): Element? {
        if (ctx == null) return null

        return when {
            ctx.mergeNode() != null -> return visitMergeNode(ctx.mergeNode())
            ctx.decisionNode() != null -> return visitDecisionNode(ctx.decisionNode())
            ctx.joinNode() != null -> return visitJoinNode(ctx.joinNode())
            ctx.forkNode() != null -> return visitForkNode(ctx.forkNode())
            else -> throw ParsingException("ControlNode")
        }
    }

    fun visitControlNodePrefix(ctx: SysmlParserParser.ControlNodePrefixContext?, occurrenceUsage: OccurrenceUsage) {
        if (ctx == null) return

        visitRefPrefix(ctx.refPrefix(), occurrenceUsage)
        if (ctx.INDIVIDUAL() != null) occurrenceUsage.isIndividual = true
        if (ctx.portionKind() != null) occurrenceUsage.portionKind =
            SysmlParseUtil.portionKindFromStr(ctx.portionKind().text)
        ctx.usageExtensionKeyword().forEach { usageExtensionKeywordContext ->
            visitUsageExtensionKeyword(usageExtensionKeywordContext, occurrenceUsage)
        }
    }

    override fun visitMergeNode(ctx: SysmlParserParser.MergeNodeContext?): Element? {
        if (ctx == null) return null

        val mergeNode = registry.registerMergeNode()

        visitControlNodePrefix(ctx.controlNodePrefix(), mergeNode)
        visitUsageDeclaration(ctx.usageDeclaration(), mergeNode)
        visitActionNodeBody(ctx.actionNodeBody(), mergeNode)

        return mergeNode
    }

    override fun visitDecisionNode(ctx: SysmlParserParser.DecisionNodeContext?): Element? {
        if (ctx == null) return null

        val decisionNode = registry.registerDecisionNode()

        visitControlNodePrefix(ctx.controlNodePrefix(), decisionNode)
        visitUsageDeclaration(ctx.usageDeclaration(), decisionNode)
        visitActionNodeBody(ctx.actionNodeBody(), decisionNode)

        return decisionNode
    }

    override fun visitJoinNode(ctx: SysmlParserParser.JoinNodeContext?): Element? {
        if (ctx == null) return null

        val joinNode = registry.registerJoinNode()

        visitControlNodePrefix(ctx.controlNodePrefix(), joinNode)
        visitUsageDeclaration(ctx.usageDeclaration(), joinNode)
        visitActionNodeBody(ctx.actionNodeBody(), joinNode)

        return joinNode
    }

    override fun visitForkNode(ctx: SysmlParserParser.ForkNodeContext?): Element? {
        if (ctx == null) return null

        val forkNode = registry.registerForkNode()

        visitControlNodePrefix(ctx.controlNodePrefix(), forkNode)
        visitUsageDeclaration(ctx.usageDeclaration(), forkNode)
        visitActionNodeBody(ctx.actionNodeBody(), forkNode)

        return forkNode
    }

    fun visitActionNodeBody(ctx: SysmlParserParser.ActionNodeBodyContext?, controlNode: ControlNode) {
        if (ctx == null) return

        if (ctx.SEMI() != null) return

        registry.enterNamespace(controlNode)
        ctx.annotatingMember().forEach { annotatingMemberContext ->
            visitAnnotatingMember(annotatingMemberContext)?.let { SysmlParseUtil.addRelationship(controlNode, it as Relationship) }
        }
        registry.exitNamespace()
    }

    override fun visitEmptyParameterMember(ctx: SysmlParserParser.EmptyParameterMemberContext?): Element? {
        if (ctx == null) return null

        val parameterMembership = registry.registerParameterMembership()

        visitEmptyUsage(ctx.emptyUsage())?.let { SysmlParseUtil.addRelatedElement(parameterMembership, it) }

        return parameterMembership
    }

    override fun visitEmptyUsage(ctx: SysmlParserParser.EmptyUsageContext?): Element? {
        if (ctx == null) return null

        val referenceUsage = registry.registerReferenceUsage()

        return referenceUsage
    }

    override fun visitActionTargetSuccession(ctx: SysmlParserParser.ActionTargetSuccessionContext?): Element? {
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

    override fun visitTargetSuccession(ctx: SysmlParserParser.TargetSuccessionContext?): Element? {
        if (ctx == null) return null

        val successionAsUsage = registry.registerSuccessionAsUsage()

        visitMultiplicitySourceEndMember(ctx.multiplicitySourceEndMember())?.let {
            successionAsUsage.ownedRelationship.add(
                it as Relationship
            )
        }
        visitConnectorEndMember(ctx.connectorEndMember())?.let { SysmlParseUtil.addRelationship(successionAsUsage, it as Relationship) }

        return successionAsUsage
    }

    override fun visitGuardedTargetSuccession(ctx: SysmlParserParser.GuardedTargetSuccessionContext?): Element? {
        if (ctx == null) return null

        val transitionUsage = registry.registerTransitionUsage()

        visitEmptyParameterMember(ctx.emptyParameterMember())?.let { SysmlParseUtil.addRelationship(transitionUsage, it as Relationship) }
        visitGuardExpressionMember(ctx.guardExpressionMember())?.let { SysmlParseUtil.addRelationship(transitionUsage, it as Relationship) }
        visitTransitionSuccessionMember(ctx.transitionSuccessionMember())?.let {
            transitionUsage.ownedRelationship.add(
                it as Relationship
            )
        }

        return transitionUsage
    }

    override fun visitDefaultTargetSuccession(ctx: SysmlParserParser.DefaultTargetSuccessionContext?): Element? {
        if (ctx == null) return null

        val transitionUsage = registry.registerTransitionUsage()

        visitEmptyParameterMember(ctx.emptyParameterMember())?.let { SysmlParseUtil.addRelationship(transitionUsage, it as Relationship) }
        visitTransitionSuccessionMember(ctx.transitionSuccessionMember())?.let {
            transitionUsage.ownedRelationship.add(
                it as Relationship
            )
        }

        return transitionUsage
    }

    override fun visitGuardedSuccession(ctx: SysmlParserParser.GuardedSuccessionContext?): Element? {
        if (ctx == null) return null

        val transitionUsage = registry.registerTransitionUsage()

        visitUsageDeclaration(ctx.usageDeclaration(), transitionUsage)
        visitTransitionSourceMember(ctx.transitionSourceMember())?.let { SysmlParseUtil.addRelationship(transitionUsage, it as Relationship) }
        visitEmptyParameterMember(ctx.emptyParameterMember())?.let { SysmlParseUtil.addRelationship(transitionUsage, it as Relationship) }
        visitGuardExpressionMember(ctx.guardExpressionMember())?.let { SysmlParseUtil.addRelationship(transitionUsage, it as Relationship) }
        visitTransitionSuccessionMember(ctx.transitionSuccessionMember())?.let {
            transitionUsage.ownedRelationship.add(
                it as Relationship
            )
        }
        visitUsageBody(ctx.usageBody(), transitionUsage)

        return transitionUsage
    }

    override fun visitStateKeyword(ctx: SysmlParserParser.StateKeywordContext?): Element? {
        return super.visitStateKeyword(ctx)
    }

    override fun visitStateDefKeyword(ctx: SysmlParserParser.StateDefKeywordContext?): Element? {
        return super.visitStateDefKeyword(ctx)
    }

    override fun visitStateDefinition(ctx: SysmlParserParser.StateDefinitionContext?): Element? {
        if (ctx == null) return null

        val stateDefinition = registry.registerStateDefinition()

        visitOccurrenceDefinitionPrefix(ctx.occurrenceDefinitionPrefix(), stateDefinition)
        visitDefinitionDeclaration(ctx.definitionDeclaration(), stateDefinition)
        visitStateDefBody(ctx.stateDefBody(), stateDefinition)
        return stateDefinition
    }

    fun visitStateDefBody(ctx: SysmlParserParser.StateDefBodyContext?, stateDefinition: StateDefinition) {
        if (ctx == null) return

        if (ctx.SEMI() != null) return

        stateDefinition.isParallel = false
        ctx.isParallel?.let { stateDefinition.isParallel = true }

        registry.enterNamespace(stateDefinition)
        visitStateBodyPart(ctx.stateBodyPart(), stateDefinition)
        registry.exitNamespace()
    }

    fun visitStateBodyPart(ctx: SysmlParserParser.StateBodyPartContext?, type: Type) {
        ctx?.stateBodyItem()?.forEach { stateBodyItemCtx ->
            visitStateBodyItem(stateBodyItemCtx, type)
        }
    }

    fun visitStateBodyItem(ctx: SysmlParserParser.StateBodyItemContext?, type: Type) {
        if (ctx == null) return
        when {
            ctx.importRule() != null -> SysmlParseUtil.addRelationship(type, visitImportRule(ctx.importRule()) as Relationship)
            ctx.aliasMember() != null -> SysmlParseUtil.addRelationship(type, visitAliasMember(ctx.aliasMember()) as Relationship)
            ctx.definitionMember() != null -> SysmlParseUtil.addRelationship(type, visitDefinitionMember(ctx.definitionMember()) as Relationship)
            ctx.variantUsageMember() != null -> SysmlParseUtil.addRelationship(type, visitVariantUsageMember(ctx.variantUsageMember()) as Relationship)
            ctx.nonOccurrenceUsageMember() != null -> SysmlParseUtil.addRelationship(type, visitNonOccurrenceUsageMember(ctx.nonOccurrenceUsageMember()) as Relationship)
            ctx.structureUsageMember() != null -> {
                SysmlParseUtil.addRelationship(type, visitStructureUsageMember(ctx.structureUsageMember()) as Relationship)
                ctx.emptySuccessionMember()
                    ?.let { SysmlParseUtil.addRelationship(type, visitEmptySuccessionMember(ctx.emptySuccessionMember()) as Relationship) }
            }

            ctx.behaviorUsageMember() != null -> {
                SysmlParseUtil.addRelationship(type, visitBehaviorUsageMember(ctx.behaviorUsageMember()) as Relationship)
                ctx.emptySuccessionMember()
                    ?.let { SysmlParseUtil.addRelationship(type, visitEmptySuccessionMember(ctx.emptySuccessionMember()) as Relationship) }
                ctx.targetTransitionUsageMember()?.forEach { targetTransitionUsageMemberContext ->
                    SysmlParseUtil.addRelationship(type, visitTargetTransitionUsageMember(targetTransitionUsageMemberContext) as Relationship)
                }
            }

            ctx.transitionUsageMember() != null -> SysmlParseUtil.addRelationship(type, visitTransitionUsageMember(ctx.transitionUsageMember()) as Relationship)
            ctx.entryActionMember() != null -> {
                SysmlParseUtil.addRelationship(type, visitEntryActionMember(ctx.entryActionMember()) as Relationship)
                ctx.entryTransitionMember()?.forEach { entryTransitionMemberContext ->
                    SysmlParseUtil.addRelationship(type, visitEntryTransitionMember(entryTransitionMemberContext) as Relationship)
                }
            }

            ctx.doActionMember() != null -> SysmlParseUtil.addRelationship(type, visitDoActionMember(ctx.doActionMember()) as Relationship)
            ctx.exitActionMember() != null -> SysmlParseUtil.addRelationship(type, visitExitActionMember(ctx.exitActionMember()) as Relationship)
        }
    }

    override fun visitEntryActionMember(ctx: SysmlParserParser.EntryActionMemberContext?): Element? {
        if (ctx == null) return null

        val stateSubactionMembership = registry.registerStateSubactionMembership()

        visitMemberPrefix(ctx.memberPrefix(), stateSubactionMembership)
        stateSubactionMembership.kind = SysmlParseUtil.stateSubactionKindFromStr("entry")
        visitStateActionUsage(ctx.stateActionUsage())?.let { SysmlParseUtil.addRelatedElement(stateSubactionMembership, it) }

        return stateSubactionMembership
    }

    override fun visitEntryActionKind(ctx: SysmlParserParser.EntryActionKindContext?): Element? {
        return super.visitEntryActionKind(ctx)
    }

    override fun visitDoActionMember(ctx: SysmlParserParser.DoActionMemberContext?): Element? {
        if (ctx == null) return null

        val stateSubactionMembership = registry.registerStateSubactionMembership()

        visitMemberPrefix(ctx.memberPrefix(), stateSubactionMembership)
        stateSubactionMembership.kind = SysmlParseUtil.stateSubactionKindFromStr("do")
        visitStateActionUsage(ctx.stateActionUsage())?.let { SysmlParseUtil.addRelatedElement(stateSubactionMembership, it) }

        return stateSubactionMembership
    }

    override fun visitDoActionKind(ctx: SysmlParserParser.DoActionKindContext?): Element? {
        return super.visitDoActionKind(ctx)
    }

    override fun visitExitActionMember(ctx: SysmlParserParser.ExitActionMemberContext?): Element? {
        if (ctx == null) return null

        val stateSubactionMembership = registry.registerStateSubactionMembership()

        visitMemberPrefix(ctx.memberPrefix(), stateSubactionMembership)
        stateSubactionMembership.kind = SysmlParseUtil.stateSubactionKindFromStr("exit")
        visitStateActionUsage(ctx.stateActionUsage())?.let { SysmlParseUtil.addRelatedElement(stateSubactionMembership, it) }

        return stateSubactionMembership
    }

    override fun visitExitActionKind(ctx: SysmlParserParser.ExitActionKindContext?): Element? {
        return super.visitExitActionKind(ctx)
    }

    override fun visitEntryTransitionMember(ctx: SysmlParserParser.EntryTransitionMemberContext?): Element? {
        if (ctx == null) return null

        val featureMembership = registry.registerFeatureMembership()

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
    override fun visitStateActionUsage(ctx: SysmlParserParser.StateActionUsageContext?): Element? {
        if (ctx == null) return null

        if (ctx.SEMI() != null) {
            return null
        } else {
            val actionUsage = visitPerformedActionUsage(ctx.performedActionUsage())
            visitActionBody(ctx.actionBody(), actionUsage as Type)
            return actionUsage
        }
    }

    override fun visitEmptyActionUsage(ctx: SysmlParserParser.EmptyActionUsageContext?): Element? {
        return super.visitEmptyActionUsage(ctx)
    }

    override fun visitPerformedActionUsage(ctx: SysmlParserParser.PerformedActionUsageContext?): Element? {
        if (ctx == null) return null

        return when {
            ctx.performActionUsageDeclaration() != null -> {
                val performActionUsage = registry.registerPerformActionUsage()
                visitPerformActionUsageDeclaration(ctx.performActionUsageDeclaration(), performActionUsage)
                return performActionUsage
            }

            ctx.acceptNodeDeclaration() != null -> {
                val acceptActionUsage = registry.registerAcceptActionUsage()
                visitAcceptNodeDeclaration(ctx.acceptNodeDeclaration(), acceptActionUsage)
                return acceptActionUsage
            }

            ctx.sendNodeDeclaration() != null -> {
                val sendActionUsage = registry.registerSendActionUsage()
                visitSendNodeDeclaration(ctx.sendNodeDeclaration(), sendActionUsage)
                return sendActionUsage
            }

            ctx.assignmentNodeDeclaration() != null -> {
                val assignmentActionUsage = registry.registerAssignmentActionUsage()
                visitAssignmentNodeDeclaration(ctx.assignmentNodeDeclaration(), assignmentActionUsage)
                return assignmentActionUsage
            }

            else -> throw ParsingException("PerformedActionUsage")
        }
    }

    override fun visitTransitionUsageMember(ctx: SysmlParserParser.TransitionUsageMemberContext?): Element? {
        if (ctx == null) return null

        val featureMembership = registry.registerFeatureMembership()

        visitMemberPrefix(ctx.memberPrefix(), featureMembership)
        visitTransitionUsage(ctx.transitionUsage())?.let { SysmlParseUtil.addRelatedElement(featureMembership, it) }

        return featureMembership
    }

    override fun visitTargetTransitionUsageMember(ctx: SysmlParserParser.TargetTransitionUsageMemberContext?): Element? {
        if (ctx == null) return null

        val featureMembership = registry.registerFeatureMembership()

        visitMemberPrefix(ctx.memberPrefix(), featureMembership)
        visitTargetTransitionUsage(ctx.targetTransitionUsage())?.let { SysmlParseUtil.addRelatedElement(featureMembership, it) }

        return featureMembership
    }

    override fun visitStateUsageKeyword(ctx: SysmlParserParser.StateUsageKeywordContext?): Element? {
        return super.visitStateUsageKeyword(ctx)
    }

    override fun visitStateUsage(ctx: SysmlParserParser.StateUsageContext?): Element? {
        if (ctx == null) return null

        val stateUsage = registry.registerStateUsage()

        visitOccurrenceUsagePrefix(ctx.occurrenceUsagePrefix(), stateUsage)
        visitActionUsageDeclaration(ctx.actionUsageDeclaration(), stateUsage)
        visitStateUsageBody(ctx.stateUsageBody(), stateUsage)

        return stateUsage
    }

    fun visitStateUsageBody(ctx: SysmlParserParser.StateUsageBodyContext?, stateUsage: StateUsage) {
        if (ctx == null) return

        when {
            ctx.SEMI() != null -> return
            ctx.stateBodyPart() != null -> {
                stateUsage.isParallel = false
                ctx.PARALLEL()?.let { stateUsage.isParallel = true }

                registry.enterNamespace(stateUsage)
                visitStateBodyPart(ctx.stateBodyPart(), stateUsage)
                registry.exitNamespace()
            }
        }
    }

    override fun visitExhibitStateUsage(ctx: SysmlParserParser.ExhibitStateUsageContext?): Element? {
        if (ctx == null) return null

        val exhibitStateUsage = registry.registerExhibitStateUsage()

        visitOccurrenceUsagePrefix(ctx.occurrenceUsagePrefix(), exhibitStateUsage)
        if (ctx.stateUsageKeyword() != null) {
            visitUsageDeclaration(ctx.usageDeclaration(), exhibitStateUsage)
        } else {
            visitOwnedReferenceSubsetting(ctx.ownedReferenceSubsetting())?.let {
                exhibitStateUsage.ownedRelationship.add(
                    it as Relationship
                )
            }
            visitFeatureSpecializationPart(ctx.featureSpecializationPart(), exhibitStateUsage)
        }
        visitValuePart(ctx.valuePart(), exhibitStateUsage)
        visitStateUsageBody(ctx.stateUsageBody(), exhibitStateUsage)

        return exhibitStateUsage
    }

    override fun visitTransitionUsageKeyword(ctx: SysmlParserParser.TransitionUsageKeywordContext?): Element? {
        return super.visitTransitionUsageKeyword(ctx)
    }

    // Ignore EmptyParameterMember
    override fun visitTransitionUsage(ctx: SysmlParserParser.TransitionUsageContext?): Element? {
        if (ctx == null) return null

        val transitionUsage = registry.registerTransitionUsage()

        if (ctx.FIRST() != null) {
            visitUsageDeclaration(ctx.usageDeclaration(), transitionUsage)
        }
        visitTransitionSourceMember(ctx.transitionSourceMember())?.let { SysmlParseUtil.addRelationship(transitionUsage, it as Relationship) }
        visitTriggerActionMember(ctx.triggerActionMember())?.let { SysmlParseUtil.addRelationship(transitionUsage, it as Relationship) }
        visitGuardExpressionMember(ctx.guardExpressionMember())?.let { SysmlParseUtil.addRelationship(transitionUsage, it as Relationship) }
        visitEffectBehaviorMember(ctx.effectBehaviorMember())?.let { SysmlParseUtil.addRelationship(transitionUsage, it as Relationship) }
        visitTransitionSuccessionMember(ctx.transitionSuccessionMember())?.let {
            transitionUsage.ownedRelationship.add(
                it as Relationship
            )
        }
        visitActionBody(ctx.actionBody(), transitionUsage)

        return transitionUsage
    }

    // Ignore EmptyParameterMember
    override fun visitTargetTransitionUsage(ctx: SysmlParserParser.TargetTransitionUsageContext?): Element? {
        if (ctx == null) return null

        val transitionUsage = registry.registerTransitionUsage()

        visitTriggerActionMember(ctx.triggerActionMember())?.let { SysmlParseUtil.addRelationship(transitionUsage, it as Relationship) }
        visitGuardExpressionMember(ctx.guardExpressionMember())?.let { SysmlParseUtil.addRelationship(transitionUsage, it as Relationship) }
        visitEffectBehaviorMember(ctx.effectBehaviorMember())?.let { SysmlParseUtil.addRelationship(transitionUsage, it as Relationship) }
        visitTransitionSuccessionMember(ctx.transitionSuccessionMember())?.let {
            transitionUsage.ownedRelationship.add(
                it as Relationship
            )
        }
        visitActionBody(ctx.actionBody(), transitionUsage)

        return transitionUsage
    }

    override fun visitTransitionSourceMember(ctx: SysmlParserParser.TransitionSourceMemberContext?): Element? {
        if (ctx == null) return null

        val membership = registry.registerMembership()

        when {
            ctx.qualifiedName() != null -> {
                registry.addReferenceAssignment(
                    ReferenceAssignment(
                        membership,
                        "memberElement",
                        ctx.qualifiedName().text,
                        Element::class
                    )
                )
            }

            ctx.ownedFeatureChain() != null -> {
                val owningMembership = registry.registerOwningMembership()
                SysmlParseUtil.addRelatedElement(owningMembership, visitOwnedFeatureChain(ctx.ownedFeatureChain()) as Element)
                return owningMembership
            }
        }

        return membership
    }

    override fun visitTriggerActionMember(ctx: SysmlParserParser.TriggerActionMemberContext?): Element? {
        if (ctx == null) return null

        val transitionFeatureMembership = registry.registerTransitionFeatureMembership()

        transitionFeatureMembership.kind = SysmlParseUtil.transitionFeatureKindFromStr(ctx.ACCEPT().text)
        visitTriggerAction(ctx.triggerAction())?.let { SysmlParseUtil.addRelatedElement(transitionFeatureMembership, it) }

        return transitionFeatureMembership
    }

    override fun visitTriggerAction(ctx: SysmlParserParser.TriggerActionContext?): Element? {
        if (ctx == null) return null

        val acceptActionUsage = registry.registerAcceptActionUsage()

        visitAcceptParameterPart(ctx.acceptParameterPart(), acceptActionUsage)

        return acceptActionUsage
    }

    override fun visitGuardExpressionMember(ctx: SysmlParserParser.GuardExpressionMemberContext?): Element? {
        if (ctx == null) return null

        val transitionFeatureMembership = registry.registerTransitionFeatureMembership()

        transitionFeatureMembership.kind = SysmlParseUtil.transitionFeatureKindFromStr(ctx.IF().text)
        visitOwnedExpression(ctx.ownedExpression())?.let { SysmlParseUtil.addRelatedElement(transitionFeatureMembership, it) }

        return transitionFeatureMembership
    }

    override fun visitEffectBehaviorMember(ctx: SysmlParserParser.EffectBehaviorMemberContext?): Element? {
        if (ctx == null) return null

        val transitionFeatureMembership = registry.registerTransitionFeatureMembership()

        transitionFeatureMembership.kind = SysmlParseUtil.transitionFeatureKindFromStr(ctx.DO().text)
        visitEffectBehaviorUsage(ctx.effectBehaviorUsage())?.let {
            transitionFeatureMembership.ownedRelatedElement.add(
                it
            )
        }

        return transitionFeatureMembership
    }

    override fun visitEffectBehaviorUsage(ctx: SysmlParserParser.EffectBehaviorUsageContext?): Element? {
        if (ctx == null) return null

        var actionUsage = registry.registerActionUsage()

        if (ctx.performedActionUsage() != null) {
            actionUsage = visitPerformedActionUsage(ctx.performedActionUsage()) as ActionUsage
            registry.enterNamespace(actionUsage)
            ctx.actionBodyItem().forEach { actionBodyItemContext ->
                visitActionBodyItem(actionBodyItemContext, actionUsage)
            }
            registry.exitNamespace()
        }

        return actionUsage
    }

    override fun visitTransitionSuccessionMember(ctx: SysmlParserParser.TransitionSuccessionMemberContext?): Element? {
        if (ctx == null) return null

        val owningMembership = registry.registerOwningMembership()

        visitTransitionSuccession(ctx.transitionSuccession())?.let { SysmlParseUtil.addRelatedElement(owningMembership, it) }

        return owningMembership
    }

    override fun visitTransitionSuccession(ctx: SysmlParserParser.TransitionSuccessionContext?): Element? {
        if (ctx == null) return null

        val successionAsUsage = registry.registerSuccessionAsUsage()

        visitEmptySourceEndMember(ctx.emptySourceEndMember())?.let { SysmlParseUtil.addRelationship(successionAsUsage, it as Relationship) }
        visitConnectorEndMember(ctx.connectorEndMember())?.let { SysmlParseUtil.addRelationship(successionAsUsage, it as Relationship) }

        return successionAsUsage
    }

    override fun visitCalculationKeyword(ctx: SysmlParserParser.CalculationKeywordContext?): Element? {
        return super.visitCalculationKeyword(ctx)
    }

    override fun visitCalculationDefKeyword(ctx: SysmlParserParser.CalculationDefKeywordContext?): Element? {
        return super.visitCalculationDefKeyword(ctx)
    }

    override fun visitCalculationDefinition(ctx: SysmlParserParser.CalculationDefinitionContext?): Element? {
        if (ctx == null) return null

        val calculationDefinition = registry.registerCalculationDefinition()
        visitOccurrenceDefinitionPrefix(ctx.occurrenceDefinitionPrefix(), calculationDefinition)
        visitDefinitionDeclaration(ctx.definitionDeclaration(), calculationDefinition)
        visitCalculationBody(ctx.calculationBody(), calculationDefinition)
        return calculationDefinition
    }

    fun visitCalculationBody(
        ctx: SysmlParserParser.CalculationBodyContext?,
        type: Type
    ) {
        if (ctx == null) return
        registry.enterNamespace(type)
        visitCalculationBodyPart(ctx.calculationBodyPart(), type)
        registry.exitNamespace()
    }

    fun visitCalculationBodyPart(ctx: SysmlParserParser.CalculationBodyPartContext?, type: Type) {
        if (ctx == null) return
        ctx.calculationBodyItem().forEach { calculationBodyItemContext ->
            visitCalculationBodyItem(calculationBodyItemContext, type)
        }
        if (ctx.resultExpressionMember() != null)
            visitResultExpressionMember(ctx.resultExpressionMember())?.let { SysmlParseUtil.addRelationship(type, it as Relationship) }
    }

    fun visitCalculationBodyItem(ctx: SysmlParserParser.CalculationBodyItemContext?, type: Type) {
        if (ctx == null) return
        visitActionBodyItem(ctx.actionBodyItem(), type)
        visitReturnParameterMember(ctx.returnParameterMember())?.let { SysmlParseUtil.addRelationship(type, it as Relationship) }
    }

    override fun visitReturnParameterMember(ctx: SysmlParserParser.ReturnParameterMemberContext?): Element? {
        if (ctx == null) return null
        val returnParameterMember = registry.registerReturnParameterMembership()
        visitMemberPrefix(ctx.memberPrefix(), returnParameterMember)
        visitUsageElement(ctx.usageElement())?.let { SysmlParseUtil.addRelatedElement(returnParameterMember, it) }
        return returnParameterMember
    }

    override fun visitResultExpressionMember(ctx: SysmlParserParser.ResultExpressionMemberContext?): Element? {
        if (ctx == null) return null
        val resultExpressionMembership = registry.registerResultExpressionMembership()
        visitMemberPrefix(ctx.memberPrefix(), resultExpressionMembership)
        visitOwnedExpression(ctx.ownedExpression())?.let { SysmlParseUtil.addRelatedElement(resultExpressionMembership, it) }
        return resultExpressionMembership
    }

    override fun visitCalculationUsageKeyword(ctx: SysmlParserParser.CalculationUsageKeywordContext?): Element? {
        return super.visitCalculationUsageKeyword(ctx)
    }

    override fun visitCalculationUsage(ctx: SysmlParserParser.CalculationUsageContext?): Element? {
        if (ctx == null) return null
        val calculationUsage = registry.registerCalculationUsage()
        visitOccurrenceUsagePrefix(ctx.occurrenceUsagePrefix(), calculationUsage)
        visitActionUsageDeclaration(ctx.actionUsageDeclaration(), calculationUsage)
        visitCalculationBody(ctx.calculationBody(), calculationUsage)
        return calculationUsage
    }

    override fun visitConstraintKeyword(ctx: SysmlParserParser.ConstraintKeywordContext?): Element? {
        return super.visitConstraintKeyword(ctx)
    }

    override fun visitConstraintDefKeyword(ctx: SysmlParserParser.ConstraintDefKeywordContext?): Element? {
        return super.visitConstraintDefKeyword(ctx)
    }

    override fun visitConstraintDefinition(ctx: SysmlParserParser.ConstraintDefinitionContext?): Element? {
        if (ctx == null) return null
        val constraintDefinition = registry.registerConstraintDefinition()
        visitOccurrenceDefinitionPrefix(ctx.occurrenceDefinitionPrefix(), constraintDefinition)
        visitDefinitionDeclaration(ctx.definitionDeclaration(), constraintDefinition)
        visitCalculationBody(ctx.calculationBody(), constraintDefinition)
        return constraintDefinition
    }

    override fun visitConstraintUsageKeyword(ctx: SysmlParserParser.ConstraintUsageKeywordContext?): Element? {
        return super.visitConstraintUsageKeyword(ctx)
    }

    override fun visitConstraintUsage(ctx: SysmlParserParser.ConstraintUsageContext?): Element? {
        if (ctx == null) return null
        val constraintUsage = registry.registerConstraintUsage()
        visitOccurrenceUsagePrefix(ctx.occurrenceUsagePrefix(), constraintUsage)
        visitConstraintUsageDeclaration(ctx.constraintUsageDeclaration(), constraintUsage)
        visitCalculationBody(ctx.calculationBody(), constraintUsage)
        return constraintUsage
    }

    override fun visitAssertConstraintUsage(ctx: SysmlParserParser.AssertConstraintUsageContext?): Element? {
        if (ctx == null) return null
        val assertConstraintUsage = registry.registerAssertConstraintUsage()
        visitOccurrenceUsagePrefix(ctx.occurrenceUsagePrefix(), assertConstraintUsage)
        assertConstraintUsage.isNegated = (ctx.isNegated != null)
        if (ctx.ownedReferenceSubsetting() != null) {
            SysmlParseUtil.addRelationship(assertConstraintUsage, visitOwnedReferenceSubsetting(ctx.ownedReferenceSubsetting()) as Relationship)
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

    fun visitConstraintUsageDeclaration(
        ctx: SysmlParserParser.ConstraintUsageDeclarationContext?,
        constraintUsage: ConstraintUsage
    ) {
        if (ctx == null) return

        if (ctx.usageDeclaration() != null) visitUsageDeclaration(ctx.usageDeclaration(), constraintUsage)
        if (ctx.valuePart() != null) visitValuePart(ctx.valuePart(), constraintUsage)
    }

    override fun visitRequirementKeyword(ctx: SysmlParserParser.RequirementKeywordContext?): Element? {
        return super.visitRequirementKeyword(ctx)
    }

    override fun visitRequirementDefKeyword(ctx: SysmlParserParser.RequirementDefKeywordContext?): Element? {
        return super.visitRequirementDefKeyword(ctx)
    }

    override fun visitRequirementDefinition(ctx: SysmlParserParser.RequirementDefinitionContext?): Element? {
        if (ctx == null) return null
        val requirementDefinition: RequirementDefinition = registry.registerRequirementDefinition()

        visitOccurrenceDefinitionPrefix(ctx.occurrenceDefinitionPrefix(), requirementDefinition)
        visitDefinitionDeclaration(ctx.definitionDeclaration(), requirementDefinition)
        visitRequirementBody(ctx.requirementBody(), requirementDefinition)

        return requirementDefinition
    }

    fun visitRequirementBody(
        ctx: SysmlParserParser.RequirementBodyContext?,
        type: Type
    ) {
        if (ctx == null) return
        registry.enterNamespace(type)
        ctx.requirementBodyItem().forEach { requirementBodyItemContext ->
            SysmlParseUtil.addRelationship(type, visitRequirementBodyItem(requirementBodyItemContext) as Relationship)
        }
        registry.exitNamespace()
    }

    fun visitRequirementBodyItem(
        ctx: SysmlParserParser.RequirementBodyItemContext?,
        type: Type
    ) {
        if (ctx == null) return

        when {
            ctx.subjectMember() != null -> SysmlParseUtil.addRelationship(type, visitSubjectMember(ctx.subjectMember()) as Relationship)
            ctx.requirementConstraintMember() != null ->
                SysmlParseUtil.addRelationship(type, visitRequirementConstraintMember(ctx.requirementConstraintMember()) as Relationship)

            ctx.framedConcernMember() != null -> SysmlParseUtil.addRelationship(type, visitFramedConcernMember(ctx.framedConcernMember()) as Relationship)
            ctx.requirementVerificationMember() != null ->
                SysmlParseUtil.addRelationship(type, visitRequirementVerificationMember(ctx.requirementVerificationMember()) as Relationship)

            ctx.actorMember() != null -> SysmlParseUtil.addRelationship(type, visitActorMember(ctx.actorMember()) as Relationship)
            ctx.stakeholderMember() != null -> SysmlParseUtil.addRelationship(type, visitStakeholderMember(ctx.stakeholderMember()) as Relationship)
        }
    }

    override fun visitSubjectMember(ctx: SysmlParserParser.SubjectMemberContext?): Element? {
        if (ctx == null) return null

        val subjectMemberShip: SubjectMembership = registry.registerSubjectMembership()
        visitMemberPrefix(ctx.memberPrefix(), subjectMemberShip)
        SysmlParseUtil.addRelatedElement(subjectMemberShip, visitSubjectUsage(ctx.subjectUsage()) as Element)

        return subjectMemberShip
    }

    override fun visitSubjectUsage(ctx: SysmlParserParser.SubjectUsageContext?): Element? {
        if (ctx == null) return null

        val referenceUsage: ReferenceUsage = registry.registerReferenceUsage()
        ctx.usageExtensionKeyword().forEach { usageExtensionKeywordContext ->
            visitUsageExtensionKeyword(usageExtensionKeywordContext, referenceUsage)
        }
        visitUsage(ctx.usage(), referenceUsage)

        return referenceUsage
    }

    override fun visitRequirementConstraintMember(ctx: SysmlParserParser.RequirementConstraintMemberContext?): Element? {
        if (ctx == null) return null

        val requirementConstraintMembership: RequirementConstraintMembership =
            registry.registerRequirementConstraintMembership()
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

    override fun visitRequirementConstraintUsage(ctx: SysmlParserParser.RequirementConstraintUsageContext?): Element? {
        if (ctx == null) return null

        val constraintUsage: ConstraintUsage = registry.registerConstraintUsage()
        if (ctx.ownedReferenceSubsetting() != null) {
            SysmlParseUtil.addRelationship(constraintUsage, visitOwnedReferenceSubsetting(ctx.ownedReferenceSubsetting()) as Relationship)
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

    override fun visitFramedConcernMember(ctx: SysmlParserParser.FramedConcernMemberContext?): Element? {
        if (ctx == null) return null

        val framedConcernMembership: FramedConcernMembership =
            registry.registerFramedConcernMembership()
        visitMemberPrefix(ctx.memberPrefix(), framedConcernMembership)
        framedConcernMembership.kind = RequirementConstraintKind.REQUIREMENT
        SysmlParseUtil.addRelatedElement(framedConcernMembership, visitFramedConcernUsage(ctx.framedConcernUsage()) as Element)

        return framedConcernMembership
    }

    override fun visitFramedConcernUsage(ctx: SysmlParserParser.FramedConcernUsageContext?): Element? {
        if (ctx == null) return null

        val concernUsage: ConcernUsage = registry.registerConcernUsage()
        if (ctx.ownedReferenceSubsetting() != null) {
            SysmlParseUtil.addRelationship(concernUsage, visitOwnedReferenceSubsetting(ctx.ownedReferenceSubsetting()) as Relationship)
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

    override fun visitActorMember(ctx: SysmlParserParser.ActorMemberContext?): Element? {
        if (ctx == null) return null

        val actorMembership: ActorMembership = registry.registerActorMembership()
        visitMemberPrefix(ctx.memberPrefix(), actorMembership)
        SysmlParseUtil.addRelatedElement(actorMembership, visitActorUsage(ctx.actorUsage()) as Element)

        return actorMembership
    }

    override fun visitActorUsage(ctx: SysmlParserParser.ActorUsageContext?): Element? {
        if (ctx == null) return null

        val partUsage: PartUsage = registry.registerPartUsage()
        ctx.usageExtensionKeyword().forEach { usageExtensionKeywordContext ->
            visitUsageExtensionKeyword(usageExtensionKeywordContext, partUsage)
        }
        visitUsage(ctx.usage(), partUsage)

        return partUsage
    }

    override fun visitStakeholderMember(ctx: SysmlParserParser.StakeholderMemberContext?): Element? {
        if (ctx == null) return null

        val stakeholderMembership: StakeholderMembership = registry.registerStakeholderMembership()
        visitMemberPrefix(ctx.memberPrefix(), stakeholderMembership)
        SysmlParseUtil.addRelatedElement(stakeholderMembership, visitStakeholderUsage(ctx.stakeholderUsage()) as Element)

        return stakeholderMembership
    }

    override fun visitStakeholderUsage(ctx: SysmlParserParser.StakeholderUsageContext?): Element? {
        if (ctx == null) return null

        val partUsage: PartUsage = registry.registerPartUsage()
        ctx.usageExtensionKeyword().forEach { usageExtensionKeywordContext ->
            visitUsageExtensionKeyword(usageExtensionKeywordContext, partUsage)
        }
        visitUsage(ctx.usage(), partUsage)

        return partUsage
    }

    override fun visitRequirementUsageKeyword(ctx: SysmlParserParser.RequirementUsageKeywordContext?): Element? {
        return super.visitRequirementUsageKeyword(ctx)
    }

    override fun visitRequirementUsage(ctx: SysmlParserParser.RequirementUsageContext?): Element? {
        if (ctx == null) return null

        val requirementUsage: RequirementUsage = registry.registerRequirementUsage()
        visitOccurrenceUsagePrefix(ctx.occurrenceUsagePrefix(), requirementUsage)
        visitConstraintUsageDeclaration(ctx.constraintUsageDeclaration(), requirementUsage)
        visitRequirementBody(ctx.requirementBody(), requirementUsage)

        return requirementUsage
    }

    override fun visitSatisfyRequirementUsage(ctx: SysmlParserParser.SatisfyRequirementUsageContext?): Element? {
        if (ctx == null) return null

        val satisfyRequirementUsage: SatisfyRequirementUsage = registry.registerSatisfyRequirementUsage()
        visitOccurrenceUsagePrefix(ctx.occurrenceUsagePrefix(), satisfyRequirementUsage)
        satisfyRequirementUsage.isNegated = (ctx.isNegated != null)
        if (ctx.ownedReferenceSubsetting() != null) {
            SysmlParseUtil.addRelationship(satisfyRequirementUsage, visitOwnedReferenceSubsetting(ctx.ownedReferenceSubsetting()) as Relationship)
            visitFeatureSpecializationPart(ctx.featureSpecializationPart(), satisfyRequirementUsage)
        } else {
            visitUsageDeclaration(ctx.usageDeclaration(), satisfyRequirementUsage)
        }
        visitValuePart(ctx.valuePart(), satisfyRequirementUsage)
        if (ctx.satisfactionSubjectMember() != null) {
            SysmlParseUtil.addRelationship(satisfyRequirementUsage, visitSatisfactionSubjectMember(ctx.satisfactionSubjectMember()) as Relationship)
        }
        visitRequirementBody(ctx.requirementBody(), satisfyRequirementUsage)

        return satisfyRequirementUsage
    }

    override fun visitSatisfactionSubjectMember(ctx: SysmlParserParser.SatisfactionSubjectMemberContext?): Element? {
        if (ctx == null) return null

        val subjectMembership: SubjectMembership = registry.registerSubjectMembership()
        SysmlParseUtil.addRelatedElement(subjectMembership, visitSatisfactionParameter(ctx.satisfactionParameter()) as Element)

        return subjectMembership
    }

    override fun visitSatisfactionParameter(ctx: SysmlParserParser.SatisfactionParameterContext?): Element? {
        if (ctx == null) return null

        val referenceUsage: ReferenceUsage = registry.registerReferenceUsage()
        SysmlParseUtil.addRelationship(referenceUsage, visitSatisfactionFeatureValue(ctx.satisfactionFeatureValue()) as Relationship)

        return referenceUsage
    }

    override fun visitSatisfactionFeatureValue(ctx: SysmlParserParser.SatisfactionFeatureValueContext?): Element? {
        if (ctx == null) return null

        val featureValue: FeatureValue = registry.registerFeatureValue()
        SysmlParseUtil.addRelatedElement(featureValue, visitSatisfactionReferenceExpression(ctx.satisfactionReferenceExpression()) as Element)

        return featureValue
    }

    override fun visitSatisfactionReferenceExpression(ctx: SysmlParserParser.SatisfactionReferenceExpressionContext?): Element? {
        if (ctx == null) return null

        val featureReferenceExpression: FeatureReferenceExpression = registry.registerFeatureReferenceExpression()
        SysmlParseUtil.addRelationship(featureReferenceExpression, visitFeatureChainMember(ctx.featureChainMember()) as Relationship)

        return featureReferenceExpression
    }

    override fun visitConcernKeyword(ctx: SysmlParserParser.ConcernKeywordContext?): Element? {
        return super.visitConcernKeyword(ctx)
    }

    override fun visitConcernDefKeyword(ctx: SysmlParserParser.ConcernDefKeywordContext?): Element? {
        return super.visitConcernDefKeyword(ctx)
    }

    override fun visitConcernDefinition(ctx: SysmlParserParser.ConcernDefinitionContext?): Element? {
        if (ctx == null) return null
        val concernDefinition = registry.registerConcernDefinition()
        visitOccurrenceDefinitionPrefix(ctx.occurrenceDefinitionPrefix(), concernDefinition)
        visitDefinitionDeclaration(ctx.definitionDeclaration(), concernDefinition)
        visitRequirementBody(ctx.requirementBody(), concernDefinition)
        return concernDefinition
    }

    override fun visitConcernUsageKeyword(ctx: SysmlParserParser.ConcernUsageKeywordContext?): Element? {
        return super.visitConcernUsageKeyword(ctx)
    }

    override fun visitConcernUsage(ctx: SysmlParserParser.ConcernUsageContext?): Element? {
        if (ctx == null) return null
        val concernUsage = registry.registerConcernUsage()
        visitOccurrenceUsagePrefix(ctx.occurrenceUsagePrefix(), concernUsage)
        visitConstraintUsageDeclaration(ctx.constraintUsageDeclaration(), concernUsage)
        visitRequirementBody(ctx.requirementBody(), concernUsage)
        return concernUsage
    }

    override fun visitCaseDefinition(ctx: SysmlParserParser.CaseDefinitionContext?): Element? {
        if (ctx == null) return null
        val caseDefinition = registry.registerCaseDefinition()

        visitOccurrenceDefinitionPrefix(ctx.occurrenceDefinitionPrefix(), caseDefinition)
        visitDefinitionDeclaration(ctx.definitionDeclaration(), caseDefinition)
        visitCaseBody(ctx.caseBody(), caseDefinition)

        return caseDefinition
    }

    fun visitCaseBody(ctx: SysmlParserParser.CaseBodyContext?, type: Type) {
        registry.enterNamespace(type)
        ctx?.caseBodyItem()?.forEach { caseBodyItemCtx ->
            visitCaseBodyItem(caseBodyItemCtx, type)
        }
        if (ctx?.resultExpressionMember() != null) {
            SysmlParseUtil.addRelationship(type, visitResultExpressionMember(ctx.resultExpressionMember()) as Relationship)
        }
        registry.exitNamespace()
    }

    fun visitCaseBodyItem(ctx: SysmlParserParser.CaseBodyItemContext?, type: Type) {
        if (ctx == null) return
        when {
            ctx.calculationBodyItem() != null -> visitCalculationBodyItem(ctx.calculationBodyItem(), type)
            ctx.subjectMember() != null -> SysmlParseUtil.addRelationship(type, visitSubjectMember(ctx.subjectMember()) as Relationship)
            ctx.actorMember() != null -> SysmlParseUtil.addRelationship(type, visitActorMember(ctx.actorMember()) as Relationship)
            ctx.objectiveMember() != null -> SysmlParseUtil.addRelationship(type, visitObjectiveMember(ctx.objectiveMember()) as Relationship)
            else -> throw ParsingException("CaseBodyItem")
        }
    }

    override fun visitObjectiveMember(ctx: SysmlParserParser.ObjectiveMemberContext?): Element? {
        if (ctx == null) return null
        val objectiveMembership = registry.registerObjectiveMembership()

        visitMemberPrefix(ctx.memberPrefix(), objectiveMembership)
        SysmlParseUtil.addRelatedElement(objectiveMembership, visitObjectiveRequirementUsage(ctx.objectiveRequirementUsage())!!)

        return objectiveMembership
    }

    override fun visitObjectiveRequirementUsage(ctx: SysmlParserParser.ObjectiveRequirementUsageContext?): Element? {
        val objectiveRequirementUsage = registry.registerRequirementUsage()

        ctx!!.usageExtensionKeyword().forEach { usageExtensionKeywordCtx ->
            visitUsageExtensionKeyword(usageExtensionKeywordCtx, objectiveRequirementUsage)
        }
        visitConstraintUsageDeclaration(ctx.constraintUsageDeclaration(), objectiveRequirementUsage)
        visitRequirementBody(ctx.requirementBody(), objectiveRequirementUsage)

        return objectiveRequirementUsage
    }

    override fun visitCaseUsage(ctx: SysmlParserParser.CaseUsageContext?): Element? {
        if (ctx == null) return null
        val caseUsage = registry.registerCaseUsage()
        visitOccurrenceUsagePrefix(ctx.occurrenceUsagePrefix(), caseUsage)
        visitActionUsageDeclaration(ctx.actionUsageDeclaration(), caseUsage)
        visitCaseBody(ctx.caseBody(), caseUsage)
        return caseUsage
    }

    override fun visitAnalysisCaseDefinition(ctx: SysmlParserParser.AnalysisCaseDefinitionContext?): Element? {
        if (ctx == null) return null
        val analysisCaseDefinition = registry.registerAnalysisCaseDefinition()
        visitOccurrenceDefinitionPrefix(ctx.occurrenceDefinitionPrefix(), analysisCaseDefinition)
        visitDefinitionDeclaration(ctx.definitionDeclaration(), analysisCaseDefinition)
        visitCaseBody(ctx.caseBody(), analysisCaseDefinition)
        return analysisCaseDefinition
    }

    override fun visitAnalysisCaseUsage(ctx: SysmlParserParser.AnalysisCaseUsageContext?): Element? {
        if (ctx == null) return null
        val analysisCaseUsage = registry.registerAnalysisCaseUsage()
        visitOccurrenceUsagePrefix(ctx.occurrenceUsagePrefix(), analysisCaseUsage)
        visitActionUsageDeclaration(ctx.actionUsageDeclaration(), analysisCaseUsage)
        visitCaseBody(ctx.caseBody(), analysisCaseUsage)
        return analysisCaseUsage
    }

    override fun visitVerificationCaseDefinition(ctx: SysmlParserParser.VerificationCaseDefinitionContext?): Element? {
        if (ctx == null) return null
        val verificationCaseDefinition = registry.registerVerificationCaseDefinition()
        visitOccurrenceDefinitionPrefix(ctx.occurrenceDefinitionPrefix(), verificationCaseDefinition)
        visitDefinitionDeclaration(ctx.definitionDeclaration(), verificationCaseDefinition)
        visitCaseBody(ctx.caseBody(), verificationCaseDefinition)
        return verificationCaseDefinition
    }

    override fun visitVerificationCaseUsage(ctx: SysmlParserParser.VerificationCaseUsageContext?): Element? {
        if (ctx == null) return null
        val verificationCaseUsage = registry.registerVerificationCaseUsage()
        visitOccurrenceUsagePrefix(ctx.occurrenceUsagePrefix(), verificationCaseUsage)
        visitActionUsageDeclaration(ctx.actionUsageDeclaration(), verificationCaseUsage)
        visitCaseBody(ctx.caseBody(), verificationCaseUsage)
        return verificationCaseUsage
    }

    override fun visitRequirementVerificationMember(ctx: SysmlParserParser.RequirementVerificationMemberContext?): Element? {
        if (ctx == null) return null
        val requirementVerificationMemberShip = registry.registerRequirementVerificationMembership()
        visitMemberPrefix(ctx.memberPrefix(), requirementVerificationMemberShip)
        requirementVerificationMemberShip.kind = RequirementConstraintKind.REQUIREMENT//need check
        visitRequirementVerificationUsage(ctx.requirementVerificationUsage())?.let {
            requirementVerificationMemberShip.ownedRelatedElement.add(
                it
            )
        }
        return requirementVerificationMemberShip
    }

    override fun visitRequirementVerificationUsage(ctx: SysmlParserParser.RequirementVerificationUsageContext?): Element? {
        if (ctx == null) return null
        val requirementUsage = registry.registerRequirementUsage()
        SysmlParseUtil.addRelationship(requirementUsage, visitOwnedReferenceSubsetting(ctx.ownedReferenceSubsetting()) as Relationship)
        ctx.featureSpecialization().forEach { featureSpecializationContext ->
            visitFeatureSpecialization(featureSpecializationContext, requirementUsage)
        }
        if (ctx.requirementBody() != null) {
            visitRequirementBody(ctx.requirementBody(), requirementUsage)
        } else if (ctx.usageExtensionKeyword() != null) {
            ctx.usageExtensionKeyword().forEach { usageExtensionKeywordContext ->
                visitUsageExtensionKeyword(usageExtensionKeywordContext, requirementUsage)
            }
        }
        visitConstraintUsageDeclaration(ctx.constraintUsageDeclaration(), requirementUsage)
        visitRequirementBody(ctx.requirementBody(), requirementUsage)
        return requirementUsage
    }

    override fun visitUseCaseDefinition(ctx: SysmlParserParser.UseCaseDefinitionContext?): Element? {
        if (ctx == null) return null
        val useCaseDefinition = registry.registerUseCaseDefinition()
        visitOccurrenceDefinitionPrefix(ctx.occurrenceDefinitionPrefix(), useCaseDefinition)
        visitDefinitionDeclaration(ctx.definitionDeclaration(), useCaseDefinition)
        visitCaseBody(ctx.caseBody(), useCaseDefinition)
        return useCaseDefinition
    }

    override fun visitUseCaseUsage(ctx: SysmlParserParser.UseCaseUsageContext?): Element? {
        if (ctx == null) return null
        val useCaseUsage = registry.registerUseCaseUsage()
        visitOccurrenceUsagePrefix(ctx.occurrenceUsagePrefix(), useCaseUsage)
        // ActionUsageDeclaration?ConstraintUsageDeclaration
        visitActionUsageDeclaration(ctx.actionUsageDeclaration(), useCaseUsage)
        visitCaseBody(ctx.caseBody(), useCaseUsage)
        return useCaseUsage
    }

    override fun visitIncludeUseCaseUsage(ctx: SysmlParserParser.IncludeUseCaseUsageContext?): Element? {
        if (ctx == null) return null
        val includeUseCaseUsage = registry.registerIncludeUseCaseUsage()
        visitOccurrenceUsagePrefix(ctx.occurrenceUsagePrefix(), includeUseCaseUsage)
        if (ctx.ownedReferenceSubsetting() != null) {
            SysmlParseUtil.addRelationship(includeUseCaseUsage, visitOwnedReferenceSubsetting(ctx.ownedReferenceSubsetting()) as Relationship)
            if (ctx.featureSpecializationPart() != null) visitFeatureSpecializationPart(
                ctx.featureSpecializationPart(),
                includeUseCaseUsage
            )
        } else if (ctx.usageDeclaration() != null) visitUsageDeclaration(ctx.usageDeclaration(), includeUseCaseUsage)
        if (ctx.valuePart() != null) visitValuePart(ctx.valuePart(), includeUseCaseUsage)
        visitCaseBody(ctx.caseBody(), includeUseCaseUsage)
        return includeUseCaseUsage
    }

    override fun visitViewKeyword(ctx: SysmlParserParser.ViewKeywordContext?): Element? {
        return super.visitViewKeyword(ctx)
    }

    override fun visitViewDefKeyword(ctx: SysmlParserParser.ViewDefKeywordContext?): Element? {
        return super.visitViewDefKeyword(ctx)
    }

    override fun visitViewDefinition(ctx: SysmlParserParser.ViewDefinitionContext?): Element? {
        if (ctx == null) return null
        val viewDefinition = registry.registerViewDefinition()
        visitOccurrenceDefinitionPrefix(ctx.occurrenceDefinitionPrefix(), viewDefinition)
        visitDefinitionDeclaration(ctx.definitionDeclaration(), viewDefinition)
        visitViewDefinitionBody(ctx.viewDefinitionBody(), viewDefinition)
        return viewDefinition
    }

    fun visitViewDefinitionBody(ctx: SysmlParserParser.ViewDefinitionBodyContext?, viewDefinition: ViewDefinition) {
        if (ctx == null) return
        registry.enterNamespace(viewDefinition)
        ctx.viewDefinitionBodyItem().forEach { viewDefinitionBodyItemCtx ->
            visitViewDefinitionBodyItem(viewDefinitionBodyItemCtx, viewDefinition)
        }
        registry.exitNamespace()
    }

    fun visitViewDefinitionBodyItem(
        ctx: SysmlParserParser.ViewDefinitionBodyItemContext?,
        viewDefinition: ViewDefinition
    ) {
        if (ctx == null) return
        when {
            ctx.definitionBodyItem() != null -> visitDefinitionBodyItem(ctx.definitionBodyItem(), viewDefinition)
            ctx.elementFilterMember() != null -> SysmlParseUtil.addRelationship(viewDefinition, visitElementFilterMember(ctx.elementFilterMember()) as Relationship)
            ctx.viewRenderingMember() != null -> SysmlParseUtil.addRelationship(viewDefinition, visitViewRenderingMember(ctx.viewRenderingMember()) as Relationship)
        }
    }

    override fun visitViewRenderingMember(ctx: SysmlParserParser.ViewRenderingMemberContext?): Element? {
        if (ctx == null) return null
        val viewRenderingMembership = registry.registerViewRenderingMembership()
        visitViewRenderingUsage(ctx.viewRenderingUsage())?.let { SysmlParseUtil.addRelatedElement(viewRenderingMembership, it) }
        return viewRenderingMembership
    }

    override fun visitViewRenderingUsage(ctx: SysmlParserParser.ViewRenderingUsageContext?): Element? {
        if (ctx == null) return null
        val renderingUsage = registry.registerRenderingUsage()
        visitOwnedReferenceSubsetting(ctx.ownedReferenceSubsetting())?.let { SysmlParseUtil.addRelationship(renderingUsage, it as Relationship) }
        ctx.featureSpecialization().forEach { featureSpecializationCtx ->
            visitFeatureSpecialization(featureSpecializationCtx, renderingUsage)
        }
        //( UsageExtensionKeyword* 'rendering' | UsageExtensionKeyword+ )?
        when {
            ctx.usageExtensionKeyword() != null -> ctx.usageExtensionKeyword().forEach { usageExtensionKetwordCtx ->
                visitUsageExtensionKeyword(usageExtensionKetwordCtx, renderingUsage)
            }

            ctx.usageBody() != null -> visitUsageBody(ctx.usageBody(), renderingUsage)
        }
        visitUsage(ctx.usage(), renderingUsage)
        return renderingUsage
    }

    override fun visitViewUsageKeyword(ctx: SysmlParserParser.ViewUsageKeywordContext?): Element? {
        return super.visitViewUsageKeyword(ctx)
    }

    override fun visitViewUsage(ctx: SysmlParserParser.ViewUsageContext?): Element? {
        if (ctx == null) return null
        val viewUsage = registry.registerViewUsage()
        visitOccurrenceUsagePrefix(ctx.occurrenceUsagePrefix(), viewUsage)
        if (ctx.usageDeclaration() != null) visitUsageDeclaration(ctx.usageDeclaration(), viewUsage)
        if (ctx.valuePart() != null) visitValuePart(ctx.valuePart())
        visitViewBody(ctx.viewBody(), viewUsage)
        return viewUsage
    }

    fun visitViewBody(ctx: SysmlParserParser.ViewBodyContext?, viewUsage: ViewUsage) {
        if (ctx == null) return
        registry.enterNamespace(viewUsage)
        ctx.viewBodyItem().forEach { viewBodyItemCtx ->
            visitViewBodyItem(viewBodyItemCtx, viewUsage)
        }
        registry.exitNamespace()
    }

    fun visitViewBodyItem(ctx: SysmlParserParser.ViewBodyItemContext?, viewUsage: ViewUsage) {
        if (ctx == null) return
        when {
            ctx.definitionBodyItem() != null -> visitDefinitionBodyItem(ctx.definitionBodyItem(), viewUsage)
            ctx.elementFilterMember() != null -> SysmlParseUtil.addRelationship(viewUsage, visitElementFilterMember(ctx.elementFilterMember()) as Relationship)
            ctx.expose() != null -> SysmlParseUtil.addRelationship(viewUsage, visitExpose(ctx.expose()) as Relationship)
            ctx.viewRenderingMember() != null -> SysmlParseUtil.addRelationship(viewUsage, visitViewRenderingMember(ctx.viewRenderingMember()) as Relationship)
        }
    }

    fun visitExposePrefix(ctx: SysmlParserParser.ExposePrefixContext?, expose: Expose) {
        if (ctx == null) return
        if (ctx.visibilityIndicator() != null) {
            expose.visibility = SysmlParseUtil.visibilityFromStr(ctx.visibilityIndicator().text)
        } else {
            expose.visibility = VisibilityKind.PUBLIC
        }
    }

    override fun visitExpose(ctx: SysmlParserParser.ExposeContext?): Element? {
        //Todo
        if (ctx == null) return null
        when {
            ctx.membershipExpose() != null -> {
                val membershipExpose = registry.registerMembershipExpose()
                visitMembershipExpose(ctx.membershipExpose(), membershipExpose)
                visitRelationshipBody(ctx.relationshipBody(), membershipExpose)
                return membershipExpose
            }

            ctx.namespaceExpose() != null -> {
                val namespaceExpose = registry.registerNamespaceExpose()
                visitNamespaceExpose(ctx.namespaceExpose(),namespaceExpose)
                visitRelationshipBody(ctx.relationshipBody(),namespaceExpose)
                return namespaceExpose
            }
        }
        return null
    }

    fun visitMembershipExpose(ctx: SysmlParserParser.MembershipExposeContext?,membershipExpose: MembershipExpose) {
        if (ctx == null) return
        visitExposePrefix(ctx.exposePrefix(), membershipExpose)
        visitImportedMembership(ctx.importedMembership(), membershipExpose)
    }

    fun visitNamespaceExpose(ctx: SysmlParserParser.NamespaceExposeContext?,namespaceExpose: NamespaceExpose) {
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

    override fun visitViewpointKeyword(ctx: SysmlParserParser.ViewpointKeywordContext?): Element? {
        return super.visitViewpointKeyword(ctx)
    }

    override fun visitViewpointDefKeyword(ctx: SysmlParserParser.ViewpointDefKeywordContext?): Element? {
        return super.visitViewpointDefKeyword(ctx)
    }

    override fun visitViewpointUsageKeyword(ctx: SysmlParserParser.ViewpointUsageKeywordContext?): Element? {
        return super.visitViewpointUsageKeyword(ctx)
    }

    override fun visitViewpointDefinition(ctx: SysmlParserParser.ViewpointDefinitionContext?): Element? {
        if (ctx == null) return null
        val viewpointDefinition = registry.registerViewpointDefinition()
        visitOccurrenceDefinitionPrefix(ctx.occurrenceDefinitionPrefix(), viewpointDefinition)
        visitDefinitionDeclaration(ctx.definitionDeclaration(), viewpointDefinition)
        visitRequirementBody(ctx.requirementBody(), viewpointDefinition)
        return viewpointDefinition
    }

    override fun visitViewpointUsage(ctx: SysmlParserParser.ViewpointUsageContext?): Element? {
        if (ctx == null) return null
        val viewpointUsage = registry.registerViewpointUsage()
        visitOccurrenceUsagePrefix(ctx.occurrenceUsagePrefix(), viewpointUsage)
        visitConstraintUsageDeclaration(ctx.constraintUsageDeclaration(), viewpointUsage)
        visitRequirementBody(ctx.requirementBody(), viewpointUsage)
        return viewpointUsage
    }

    override fun visitRenderingKeyword(ctx: SysmlParserParser.RenderingKeywordContext?): Element? {
        return super.visitRenderingKeyword(ctx)
    }

    override fun visitRenderingDefKeyword(ctx: SysmlParserParser.RenderingDefKeywordContext?): Element? {
        return super.visitRenderingDefKeyword(ctx)
    }

    override fun visitRenderingDefinition(ctx: SysmlParserParser.RenderingDefinitionContext?): Element? {
        if (ctx == null) return null
        val renderingDefinition = registry.registerRenderingDefinition()
        visitOccurrenceDefinitionPrefix(ctx.occurrenceDefinitionPrefix(), renderingDefinition)
        visitDefinition(ctx.definition(), renderingDefinition)
        return renderingDefinition
    }

    override fun visitRenderingUsageKeyword(ctx: SysmlParserParser.RenderingUsageKeywordContext?): Element? {
        return super.visitRenderingUsageKeyword(ctx)
    }

    override fun visitRenderingUsage(ctx: SysmlParserParser.RenderingUsageContext?): Element? {
        if (ctx == null) return null
        val renderingUsage = registry.registerRenderingUsage()
        visitOccurrenceUsagePrefix(ctx.occurrenceUsagePrefix(), renderingUsage)
        visitUsage(ctx.usage(), renderingUsage)
        return renderingUsage
    }

    override fun visitExpressionBody(ctx: SysmlParserParser.ExpressionBodyContext?): Element? {
        if (ctx == null) return null

        return visitCalculationBody(ctx.calculationBody())
    }

    override fun visitOwnedExpressionMember(ctx: SysmlParserParser.OwnedExpressionMemberContext?): Element? {
        if (ctx == null) return null

        val featureMembership = registry.registerFeatureMembership()
        featureMembership.ownedRelatedElement.add(visitOwnedExpression(ctx.ownedExpression()) as Element)

        return featureMembership
    }

    override fun visitOwnedExpression(ctx: SysmlParserParser.OwnedExpressionContext?): Element? {
        if (ctx == null) return null

        return visitConditionalExpression(ctx.conditionalExpression())
    }

    override fun visitOwnedExpressionReference(ctx: SysmlParserParser.OwnedExpressionReferenceContext?): Element? {
        if (ctx == null) return null

        val featureReferenceExpression = registry.registerFeatureReferenceExpression()
        featureReferenceExpression.ownedRelationship.add(visitOwnedExpressionMember(ctx.ownedExpressionMember()) as Relationship)

        return featureReferenceExpression
    }

    override fun visitConditionalExpression(ctx: SysmlParserParser.ConditionalExpressionContext?): Element? {
        if (ctx == null) return null

        ctx.nullCoalescingExpression()?.let {
            return visitNullCoalescingExpression(ctx.nullCoalescingExpression())
        }

        val operatorExpression = registry.registerOperatorExpression()
        operatorExpression.operator = "if"
        operatorExpression.argument.add(visitNullCoalescingExpression(ctx.nullCoalescingExpression()) as Expression)
        operatorExpression.argument.add(visitOwnedExpressionReference(ctx.ownedExpressionReference()[0]) as Expression)
        operatorExpression.argument.add(visitOwnedExpressionReference(ctx.ownedExpressionReference()[1]) as Expression)

        return operatorExpression
    }

    override fun visitConditionalOperator(ctx: SysmlParserParser.ConditionalOperatorContext?): Element? {
        return super.visitConditionalOperator(ctx)
    }

    private fun addBinaryExpression(baseExpression: Expression, operator: String, operands: MutableList<Expression>): Expression {
        var currentExpression = baseExpression
        for (operand in operands) {
            val newExpression = registry.registerOperatorExpression()
            newExpression.argument.add(currentExpression)
            newExpression.operator = operator
            newExpression.argument.add(operand)
            currentExpression = newExpression
        }

        return currentExpression
    }

    override fun visitNullCoalescingExpression(ctx: SysmlParserParser.NullCoalescingExpressionContext?): Element? {
        if (ctx == null) return null

        var nullCoalescingExpression = visitImpliesExpression(ctx.impliesExpression())
        val operands: MutableList<Expression> = mutableListOf()
        for (reference in ctx.impliesExpressionReference()) {
            operands.add(visitImpliesExpressionReference(reference) as Expression)
        }

        nullCoalescingExpression = addBinaryExpression(nullCoalescingExpression as Expression, "??", operands)

        return nullCoalescingExpression
    }

    override fun visitNullCoalescingOperator(ctx: SysmlParserParser.NullCoalescingOperatorContext?): Element? {
        return super.visitNullCoalescingOperator(ctx)
    }

    override fun visitImpliesExpressionReference(ctx: SysmlParserParser.ImpliesExpressionReferenceContext?): Element? {
        if (ctx == null) return null

        val featureReferenceExpression = registry.registerFeatureReferenceExpression()
        featureReferenceExpression.ownedRelationship.add(visitImpliesExpressionMember(ctx.impliesExpressionMember()) as Relationship)

        return featureReferenceExpression
    }

    override fun visitImpliesExpressionMember(ctx: SysmlParserParser.ImpliesExpressionMemberContext?): Element? {
        if (ctx == null) return null

        val featureMembership = registry.registerFeatureMembership()
        featureMembership.ownedRelatedElement.add(visitImpliesExpression(ctx.impliesExpression()) as Element)

        return featureMembership
    }

    override fun visitImpliesExpression(ctx: SysmlParserParser.ImpliesExpressionContext?): Element? {
        if (ctx == null) return null

        var impliesExpression = visitOrExpression(ctx.orExpression())
        val operands: MutableList<Expression> = mutableListOf()
        for (reference in ctx.orExpressionReference()) {
            operands.add(visitOrExpressionReference(reference) as Expression)
        }

        impliesExpression = addBinaryExpression(impliesExpression as Expression, "implies", operands)

        return impliesExpression
    }

    override fun visitImpliesOperator(ctx: SysmlParserParser.ImpliesOperatorContext?): Element? {
        return super.visitImpliesOperator(ctx)
    }

    override fun visitOrExpressionReference(ctx: SysmlParserParser.OrExpressionReferenceContext?): Element? {
        if (ctx == null) return null

        val featureReferenceExpression = registry.registerFeatureReferenceExpression()
        featureReferenceExpression.ownedRelationship.add(visitOrExpressionMember(ctx.orExpressionMember()) as Relationship)

        return featureReferenceExpression
    }

    override fun visitOrExpressionMember(ctx: SysmlParserParser.OrExpressionMemberContext?): Element? {
        if (ctx == null) return null

        val featureMembership = registry.registerFeatureMembership()
        featureMembership.ownedRelatedElement.add(visitOrExpression(ctx.orExpression()) as Element)

        return featureMembership
    }

    override fun visitOrExpression(ctx: SysmlParserParser.OrExpressionContext?): Element? {
        if (ctx == null) return null

        var orExpression = visitXorExpression(ctx.xorExpression()[0])
        val operands: MutableList<Expression> = mutableListOf()
        for (i in 0 until ctx.orOperator().size) {
            operands.add(visitXorExpression(ctx.xorExpression()[i + 1]) as Expression)
        }
        orExpression = addBinaryExpression(orExpression as Expression, "|", operands)
        operands.clear()
        for (reference in ctx.xorExpressionReference()) {
            operands.add(visitXorExpressionReference(reference) as Expression)
        }
        orExpression = addBinaryExpression(orExpression, "or", operands)

        return orExpression
    }

    override fun visitOrOperator(ctx: SysmlParserParser.OrOperatorContext?): Element? {
        return super.visitOrOperator(ctx)
    }

    override fun visitConditionalOrOperator(ctx: SysmlParserParser.ConditionalOrOperatorContext?): Element? {
        return super.visitConditionalOrOperator(ctx)
    }

    override fun visitXorExpressionReference(ctx: SysmlParserParser.XorExpressionReferenceContext?): Element? {
        if (ctx == null) return null

        val featureReferenceExpression = registry.registerFeatureReferenceExpression()
        featureReferenceExpression.ownedRelationship.add(visitXorExpressionMember(ctx.xorExpressionMember()) as Relationship)

        return featureReferenceExpression
    }

    override fun visitXorExpressionMember(ctx: SysmlParserParser.XorExpressionMemberContext?): Element? {
        if (ctx == null) return null

        val featureMembership = registry.registerFeatureMembership()
        featureMembership.ownedRelatedElement.add(visitXorExpression(ctx.xorExpression()) as Element)

        return featureMembership
    }

    override fun visitXorExpression(ctx: SysmlParserParser.XorExpressionContext?): Element? {
        if (ctx == null) return null

        var xorExpression = visitAndExpression(ctx.andExpression()[0])
        val operands: MutableList<Expression> = mutableListOf()
        for (i in 0 until ctx.xorOperator().size) {
            operands.add(visitAndExpression(ctx.andExpression()[i + 1]) as Expression)
        }
        xorExpression = addBinaryExpression(xorExpression as Expression, "xor", operands)

        return xorExpression
    }

    override fun visitXorOperator(ctx: SysmlParserParser.XorOperatorContext?): Element? {
        return super.visitXorOperator(ctx)
    }

    override fun visitAndExpression(ctx: SysmlParserParser.AndExpressionContext?): Element? {
        if (ctx == null) return null

        var andExpression = visitEqualityExpression(ctx.equalityExpression()[0])
        val operands: MutableList<Expression> = mutableListOf()
        for (i in 0 until ctx.andOperator().size) {
            operands.add(visitEqualityExpression(ctx.equalityExpression()[i + 1]) as Expression)
        }
        andExpression = addBinaryExpression(andExpression as Expression, "&", operands)
        operands.clear()
        for (reference in ctx.equalityExpressionReference()) {
            operands.add(visitEqualityExpressionReference(reference) as Expression)
        }
        andExpression = addBinaryExpression(andExpression, "and", operands)

        return andExpression
    }

    override fun visitAndOperator(ctx: SysmlParserParser.AndOperatorContext?): Element? {
        return super.visitAndOperator(ctx)
    }

    override fun visitConditionalAndOperator(ctx: SysmlParserParser.ConditionalAndOperatorContext?): Element? {
        return super.visitConditionalAndOperator(ctx)
    }

    override fun visitEqualityExpressionReference(ctx: SysmlParserParser.EqualityExpressionReferenceContext?): Element? {
        if (ctx == null) return null

        val featureReferenceExpression = registry.registerFeatureReferenceExpression()
        featureReferenceExpression.ownedRelationship.add(ctx.equalityExpressionMember() as Relationship)

        return featureReferenceExpression
    }

    override fun visitEqualityExpressionMember(ctx: SysmlParserParser.EqualityExpressionMemberContext?): Element? {
        if (ctx == null) return null

        val featureMembership = registry.registerFeatureMembership()
        featureMembership.ownedRelatedElement.add(ctx.equalityExpression() as Element)

        return featureMembership
    }

    override fun visitEqualityExpression(ctx: SysmlParserParser.EqualityExpressionContext?): Element? {
        if (ctx == null) return null

        var equalityExpression = visitClassificationExpression(ctx.classificationExpression()[0])
        for (i in 0 until ctx.equalityOperator().size) {
            val newExpression = registry.registerOperatorExpression()
            newExpression.argument.add(equalityExpression as Expression)
            newExpression.operator = ctx.equalityOperator()[i].text
            newExpression.argument.add(visitClassificationExpression(ctx.classificationExpression()[i + 1]) as Expression)
            equalityExpression = newExpression
        }

        return equalityExpression
    }

    override fun visitEqualityOperator(ctx: SysmlParserParser.EqualityOperatorContext?): Element? {
        return super.visitEqualityOperator(ctx)
    }

    override fun visitClassificationExpression(ctx: SysmlParserParser.ClassificationExpressionContext?): Element? {
        if (ctx == null) return null

        ctx.relationalExpression()?.let {
            var classificationExpression = visitRelationalExpression(ctx.relationalExpression())
            ctx.classificationTestOperator()?.let {
                val newExpression = registry.registerOperatorExpression()
                newExpression.argument.add(classificationExpression as Expression)
                newExpression.operator = ctx.classificationTestOperator().text
                newExpression.ownedRelationship.add(visitTypeReferenceMember(ctx.typeReferenceMember()) as Relationship)
                classificationExpression = newExpression
            }
            ctx.castOperator()?.let {
                val newExpression = registry.registerOperatorExpression()
                newExpression.argument.add(classificationExpression as Expression)
                newExpression.operator = "as"
                newExpression.ownedRelationship.add(visitTypeResultMember(ctx.typeResultMember()) as Relationship)
                classificationExpression = newExpression
            }
            return classificationExpression
        }

        ctx.classificationTestOperator()?.let {
            val classificationExpression = registry.registerOperatorExpression()
            classificationExpression.argument.add(visitSelfReferenceExpression(ctx.selfReferenceExpression()) as Expression)
            classificationExpression.operator = ctx.classificationTestOperator().text
            classificationExpression.ownedRelationship.add(visitTypeReferenceMember(ctx.typeReferenceMember()) as Relationship)
            return classificationExpression
        }

        ctx.metaClassificationTestOperator()?.let {
            val classificationExpression = registry.registerOperatorExpression()
            classificationExpression.argument.add(visitMetadataReference(ctx.metadataReference()) as Expression)
            classificationExpression.operator = "@@"
            classificationExpression.ownedRelationship.add(visitTypeReferenceMember(ctx.typeReferenceMember()) as Relationship)
            return classificationExpression
        }

        ctx.castOperator()?.let {
            val classificationExpression = registry.registerOperatorExpression()
            classificationExpression.argument.add(visitSelfReferenceExpression(ctx.selfReferenceExpression()) as Expression)
            classificationExpression.operator = "as"
            classificationExpression.ownedRelationship.add(visitTypeResultMember(ctx.typeResultMember()) as Relationship)
            return classificationExpression
        }

        ctx.metaCastOperator()?.let {
            val classificationExpression = registry.registerOperatorExpression()
            classificationExpression.argument.add(visitMetadataReference(ctx.metadataReference()) as Expression)
            classificationExpression.operator = "meta"
            classificationExpression.ownedRelationship.add(visitTypeResultMember(ctx.typeResultMember()) as Relationship)
            return classificationExpression
        }

        return null
    }

    override fun visitClassificationTestOperator(ctx: SysmlParserParser.ClassificationTestOperatorContext?): Element? {
        return super.visitClassificationTestOperator(ctx)
    }

    override fun visitMetaClassificationTestOperator(ctx: SysmlParserParser.MetaClassificationTestOperatorContext?): Element? {
        return super.visitMetaClassificationTestOperator(ctx)
    }

    override fun visitCastOperator(ctx: SysmlParserParser.CastOperatorContext?): Element? {
        return super.visitCastOperator(ctx)
    }

    override fun visitMetaCastOperator(ctx: SysmlParserParser.MetaCastOperatorContext?): Element? {
        return super.visitMetaCastOperator(ctx)
    }

    override fun visitMetadataReference(ctx: SysmlParserParser.MetadataReferenceContext?): Element? {
        if (ctx == null) return null

        val metadataAccessExpression = registry.registerMetadataAccessExpression()
        registry.addReferenceAssignment(
            ReferenceAssignment(
                metadataAccessExpression,
                "referencedElement",
                ctx.qualifiedName().text,
                Element::class
            )
        )

        return metadataAccessExpression
    }

    override fun visitTypeReferenceMember(ctx: SysmlParserParser.TypeReferenceMemberContext?): Element? {
        if (ctx == null) return null

        val featureMembership = registry.registerFeatureMembership()
        featureMembership.ownedRelatedElement.add(visitTypeReference(ctx.typeReference()) as Element)

        return featureMembership
    }

    override fun visitTypeResultMember(ctx: SysmlParserParser.TypeResultMemberContext?): Element? {
        if (ctx == null) return null

        val returnParameterMemberShip = registry.registerReturnParameterMembership()
        returnParameterMemberShip.ownedRelatedElement.add(visitTypeReference(ctx.typeReference()) as Element)

        return returnParameterMemberShip
    }

    override fun visitTypeReference(ctx: SysmlParserParser.TypeReferenceContext?): Element? {
        if (ctx == null) return null

        val feature = registry.registerFeature()
        feature.ownedRelationship.add(visitReferenceTyping(ctx.referenceTyping()) as Relationship)

        return feature
    }

    override fun visitReferenceTyping(ctx: SysmlParserParser.ReferenceTypingContext?): Element? {
        if (ctx == null) return null

        val featureTyping = registry.registerFeatureTyping()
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

    override fun visitSelfReferenceExpression(ctx: SysmlParserParser.SelfReferenceExpressionContext?): Element? {
        if (ctx == null) return null

        val featureReferenceExpression = registry.registerFeatureReferenceExpression()
        featureReferenceExpression.ownedRelationship.add(visitSelfReferenceMember(ctx.selfReferenceMember()) as Relationship)

        return featureReferenceExpression
    }

    override fun visitSelfReferenceMember(ctx: SysmlParserParser.SelfReferenceMemberContext?): Element? {
        if (ctx == null) return null

        val returnParameterMembership = registry.registerReturnParameterMembership()
        returnParameterMembership.ownedRelatedElement.add(visitEmptyFeature(ctx.emptyFeature()) as Element)

        return returnParameterMembership
    }

    override fun visitEmptyFeature(ctx: SysmlParserParser.EmptyFeatureContext?): Element? {
        return registry.registerFeature()
    }

    override fun visitRelationalExpression(ctx: SysmlParserParser.RelationalExpressionContext?): Element? {
        if (ctx == null) return null

        var relationalExpression = visitRangeExpression(ctx.rangeExpression()[0])
        for (i in 0 until ctx.relationalOperator().size) {
            val newExpression = registry.registerOperatorExpression()
            newExpression.argument.add(relationalExpression as Expression)
            newExpression.operator = ctx.relationalOperator()[i].text
            newExpression.argument.add(visitRangeExpression(ctx.rangeExpression()[i + 1]) as Expression)
            relationalExpression = newExpression
        }

        return relationalExpression
    }

    override fun visitRelationalOperator(ctx: SysmlParserParser.RelationalOperatorContext?): Element? {
        return super.visitRelationalOperator(ctx)
    }

    override fun visitRangeExpression(ctx: SysmlParserParser.RangeExpressionContext?): Element? {
        if (ctx == null) return null

        var rangeExpression = visitAdditiveExpression(ctx.additiveExpression()[0])
        val operands: MutableList<Expression> = mutableListOf()
        for (i in 1 until ctx.additiveExpression().size) {
            operands.add(visitAdditiveExpression(ctx.additiveExpression()[i]) as Expression)
        }
        rangeExpression = addBinaryExpression(rangeExpression as Expression, "..", operands)

        return rangeExpression
    }

    override fun visitAdditiveExpression(ctx: SysmlParserParser.AdditiveExpressionContext?): Element? {
        if (ctx == null) return null

        var additiveExpression = visitMultiplicativeExpression(ctx.multiplicativeExpression()[0])
        for (i in 0 until ctx.additiveOperator().size) {
            val newExpression = registry.registerOperatorExpression()
            newExpression.argument.add(additiveExpression as Expression)
            newExpression.operator = ctx.additiveOperator()[i].text
            newExpression.argument.add(visitMultiplicativeExpression(ctx.multiplicativeExpression()[i + 1]) as Expression)
            additiveExpression = newExpression
        }

        return additiveExpression
    }

    override fun visitAdditiveOperator(ctx: SysmlParserParser.AdditiveOperatorContext?): Element? {
        return super.visitAdditiveOperator(ctx)
    }

    override fun visitMultiplicativeExpression(ctx: SysmlParserParser.MultiplicativeExpressionContext?): Element? {
        if (ctx == null) return null

        var multiplicativeExpression = visitExponentiationExpression(ctx.exponentiationExpression()[0])
        for (i in 0 until ctx.multiplicativeOperator().size) {
            val newExpression = registry.registerOperatorExpression()
            newExpression.argument.add(multiplicativeExpression as Expression)
            newExpression.operator = ctx.multiplicativeOperator()[i].text
            newExpression.argument.add(visitExponentiationExpression(ctx.exponentiationExpression()[i + 1]) as Expression)
            multiplicativeExpression = newExpression
        }

        return multiplicativeExpression
    }

    override fun visitMultiplicativeOperator(ctx: SysmlParserParser.MultiplicativeOperatorContext?): Element? {
        return super.visitMultiplicativeOperator(ctx)
    }

    override fun visitExponentiationExpression(ctx: SysmlParserParser.ExponentiationExpressionContext?): Element? {
        if (ctx == null) return null

        var exponentiationExpression = visitUnaryExpression(ctx.unaryExpression())
        ctx.exponentiationOperator()?.let {
            val newExpression = registry.registerOperatorExpression()
            newExpression.argument.add(exponentiationExpression as Expression)
            newExpression.operator = ctx.exponentiationOperator().text
            newExpression.argument.add(visitExponentiationExpression(ctx.exponentiationExpression) as Expression)
            exponentiationExpression = newExpression
        }

        return exponentiationExpression
    }

    override fun visitExponentiationOperator(ctx: SysmlParserParser.ExponentiationOperatorContext?): Element? {
        return super.visitExponentiationOperator(ctx)
    }

    override fun visitUnaryExpression(ctx: SysmlParserParser.UnaryExpressionContext?): Element? {
        if (ctx == null) return null

        var unaryExpression = visitExtentExpression(ctx.extentExpression())
        ctx.unaryOperator()?.let {
            val newExpression = registry.registerOperatorExpression()
            newExpression.operator = ctx.unaryOperator().text
            newExpression.argument.add(unaryExpression as Expression)
            unaryExpression = newExpression
        }

        return unaryExpression
    }

    override fun visitUnaryOperator(ctx: SysmlParserParser.UnaryOperatorContext?): Element? {
        return super.visitUnaryOperator(ctx)
    }

    override fun visitExtentExpression(ctx: SysmlParserParser.ExtentExpressionContext?): Element? {
        if (ctx == null) return null

        ctx.typeResultMember()?.let {
            val extentExpression = registry.registerOperatorExpression()
            extentExpression.operator = "all"
            extentExpression.ownedRelationship.add(visitTypeResultMember(ctx.typeResultMember) as Relationship)
            return extentExpression
        }

        return visitPrimaryExpression(ctx.primaryExpression())
    }

    override fun visitPrimaryExpression(ctx: SysmlParserParser.PrimaryExpressionContext?): Element? {
        if (ctx == null) return null

        var primaryExpression = visitBaseExpression(ctx.baseExpression()) as Expression
        var index = 1
        while (index < ctx.children.size) {
            when (ctx.children[index].text) {
                "." -> {
                    when (val tree = ctx.children[index + 1]) {
                        is FeatureChainMemberContext -> {
                            val newExpression = registry.registerFeatureChainExpression()
                            newExpression.argument.add(primaryExpression)
                            newExpression.ownedRelationship.add(visitFeatureChainMember(tree) as Relationship)
                            primaryExpression = newExpression
                            index += 2
                        }
                        is BodyExpressionContext -> {
                            val newExpression = registry.registerCollectExpression()
                            newExpression.argument.add(primaryExpression)
                            newExpression.argument.add(visitBodyExpression(tree) as Expression)
                            primaryExpression = newExpression
                            index += 2
                        }
                    }
                }
                "#" -> {
                    val newExpression = registry.registerOperatorExpression()
                    newExpression.argument.add(primaryExpression)
                    newExpression.operator = "#"
                    newExpression.argument.add(visitSequenceExpression(ctx.children[index + 2] as SequenceExpressionContext) as Expression)
                    primaryExpression = newExpression
                    index += 4
                }
                "[" -> {
                    val newExpression = registry.registerOperatorExpression()
                    newExpression.argument.add(primaryExpression)
                    newExpression.operator = "["
                    newExpression.argument.add(visitSequenceExpression(ctx.children[index + 2] as SequenceExpressionContext) as Expression)
                    primaryExpression = newExpression
                    index += 4
                }
                "->" -> {
                    val newExpression = registry.registerInvocationExpression()
                    newExpression.argument.add(primaryExpression)
                    newExpression.ownedRelationship.add(visitReferenceTyping(ctx.children[index + 1] as ReferenceTypingContext) as Relationship)
                    when (val tree = ctx.children[index + 2]) {
                        is BodyExpressionContext -> newExpression.argument.add(visitBodyExpression(tree) as Expression)
                        is FunctionReferenceExpressionContext -> newExpression.argument.add(visitFunctionReferenceExpression(tree) as Expression)
                        is ArgumentListContext -> visitArgumentList(tree, newExpression)
                    }
                    primaryExpression = newExpression
                    index += 3
                }
                ".?" -> {
                    val newExpression = registry.registerSelectExpression()
                    newExpression.argument.add(primaryExpression)
                    newExpression.argument.add(visitBodyExpression(ctx.children[index + 1] as BodyExpressionContext) as Expression)
                    primaryExpression = newExpression
                    index += 2
                }
            }
        }

        return primaryExpression
    }

    override fun visitFunctionReferenceExpression(ctx: SysmlParserParser.FunctionReferenceExpressionContext?): Element? {
        if (ctx == null) return null

        val featureReferenceExpression = registry.registerFeatureReferenceExpression()
        featureReferenceExpression.ownedRelationship.add(visitFunctionReferenceMember(ctx.functionReferenceMember()) as Relationship)

        return featureReferenceExpression
    }

    override fun visitFunctionReferenceMember(ctx: SysmlParserParser.FunctionReferenceMemberContext?): Element? {
        if (ctx == null) return null

        val featureMembership = registry.registerFeatureMembership()
        featureMembership.ownedRelatedElement.add(visitFunctionReference(ctx.functionReference()) as Element)

        return featureMembership
    }

    override fun visitFunctionReference(ctx: SysmlParserParser.FunctionReferenceContext?): Element? {
        if (ctx == null) return null

        val expression = registry.registerExpression()
        expression.ownedRelationship.add(visitReferenceTyping(ctx.referenceTyping()) as Relationship)

        return expression
    }

    override fun visitBaseExpression(ctx: SysmlParserParser.BaseExpressionContext?): Element? {
        if (ctx == null) return null
        return when {
            ctx.nullExpression() != null -> visitNullExpression(ctx.nullExpression())
            ctx.literalExpression() != null -> visitLiteralExpression(ctx.literalExpression())
            ctx.featureReferenceExpression() != null -> visitFeatureReferenceExpression(ctx.featureReferenceExpression())
            ctx.metadataAccessExpression() != null -> visitMetadataAccessExpression(ctx.metadataAccessExpression())
            ctx.invocationExpression() != null -> visitInvocationExpression(ctx.invocationExpression())
            ctx.bodyExpression() != null -> visitBodyExpression(ctx.bodyExpression())
            ctx.sequenceExpression() != null -> visitSequenceExpression(ctx.sequenceExpression())
            else -> throw ParsingException("visitBaseExpression")
        }
    }

    override fun visitBodyExpression(ctx: SysmlParserParser.BodyExpressionContext?): Element? {
        if (ctx == null) return null

        val featureReferenceExpression = registry.registerFeatureReferenceExpression()
        featureReferenceExpression.ownedRelationship.add(visitExpressionBodyMember(ctx.expressionBodyMember()) as Relationship)

        return featureReferenceExpression
    }

    override fun visitExpressionBodyMember(ctx: SysmlParserParser.ExpressionBodyMemberContext?): Element? {
        if (ctx == null) return null

        val featureMembership = registry.registerFeatureMembership()
        featureMembership.ownedRelatedElement.add(visitExpressionBody(ctx.expressionBody()) as Element)

        return featureMembership
    }

    override fun visitBodyParameterMember(ctx: SysmlParserParser.BodyParameterMemberContext?): Element? {
        return super.visitBodyParameterMember(ctx)
    }

    override fun visitBodyParameter(ctx: SysmlParserParser.BodyParameterContext?): Element? {
        return super.visitBodyParameter(ctx)
    }

    override fun visitSequenceExpression(ctx: SysmlParserParser.SequenceExpressionContext?): Element? {
        if (ctx == null) return null

        var sequenceExpression = visitOwnedExpression(ctx.ownedExpression())
        ctx.sequenceExpression?.let {
            val newExpression = registry.registerOperatorExpression()
            newExpression.argument.add(sequenceExpression as Expression)
            newExpression.operator = ","
            newExpression.argument.add(visitSequenceExpression(ctx.sequenceExpression) as Expression)
            sequenceExpression = newExpression
        }

        return sequenceExpression
    }

    override fun visitFeatureReferenceExpression(ctx: SysmlParserParser.FeatureReferenceExpressionContext?): Element? {
        if (ctx == null) return null

        val featureReferenceExpression = registry.registerFeatureReferenceExpression()
        featureReferenceExpression.ownedRelationship.add(visitFeatureReferenceMember(ctx.featureReferenceMember()) as Relationship)

        return featureReferenceExpression
    }

    override fun visitFeatureReferenceMember(ctx: SysmlParserParser.FeatureReferenceMemberContext?): Element? {
        if (ctx == null) return null

        val featureMembership = registry.registerFeatureMembership()
        registry.addReferenceAssignment(
            ReferenceAssignment(
                featureMembership,
                "memberElement",
                ctx.qualifiedName().text,
                Feature::class
            )
        )

        return featureMembership
    }

    override fun visitMetadataAccessExpression(ctx: SysmlParserParser.MetadataAccessExpressionContext?): Element? {
        if (ctx == null) return null

        val metadataAccessExpression = registry.registerMetadataAccessExpression()
        registry.addReferenceAssignment(
            ReferenceAssignment(
                metadataAccessExpression,
                "referencedElement",
                ctx.qualifiedName().text,
                Element::class
            )
        )

        return metadataAccessExpression
    }

    override fun visitInvocationExpression(ctx: SysmlParserParser.InvocationExpressionContext?): Element? {
        if (ctx == null) return null

        val invocationExpression = registry.registerInvocationExpression()
        invocationExpression.ownedRelationship.add(visitOwnedFeatureTyping(ctx.ownedFeatureTyping) as Relationship)
        visitArgumentList(ctx.argumentList(), invocationExpression)

        return invocationExpression
    }

    override fun visitOwnedFeatureTyping(ctx: SysmlParserParser.OwnedFeatureTypingContext?): Element? {
        if (ctx == null) return null

        val featureTyping = registry.registerFeatureTyping(ctx)

        if (ctx.qualifiedName() != null) {
            registry.addReferenceAssignment(
                ReferenceAssignment(
                    featureTyping,
                    "type",
                    ctx.qualifiedName().text,
                    Type::class
                )
            )
        } else {
            SysmlParseUtil.addRelatedElement(featureTyping, visitOwnedFeatureChain(ctx.ownedFeatureChain())!!)
        }

        return featureTyping
    }

    override fun visitOwnedFeatureChain(ctx: SysmlParserParser.OwnedFeatureChainContext?): Element? {
        val feature = registry.registerFeature(ctx)
        registry.addReferenceAssignment(FeatureChainAssignment(feature))
        visitFeatureChain(ctx!!.featureChain(), feature)
        return feature
    }

    fun visitFeatureChain(ctx: SysmlParserParser.FeatureChainContext?, feature: Feature) {
        ctx!!.ownedRelationship.forEach {
            SysmlParseUtil.addRelationship(feature, visitOwnedFeatureChaining(it) as Relationship)
        }
    }

    override fun visitOwnedFeatureChaining(ctx: SysmlParserParser.OwnedFeatureChainingContext?): Element? {
        val featureChaining = registry.registerFeatureChaining()
        featureChaining.chainingFeature.declaredName = ctx!!.qualifiedName().text //FIXME
        return featureChaining
    }

    fun visitArgumentList(ctx: SysmlParserParser.ArgumentListContext?, expression: Expression) {
        if (ctx == null) return

        visitPositionalArgumentList(ctx.positionalArgumentList(), expression)
        visitNamedArgumentList(ctx.namedArgumentList(), expression)
    }

    fun visitPositionalArgumentList(ctx: SysmlParserParser.PositionalArgumentListContext?, expression: Expression) {
        if (ctx == null) return

        ctx.argumentMember().forEach { argumentMemberContext ->
            expression.ownedRelationship.add(visitArgumentMember(argumentMemberContext) as Relationship)
        }
    }

    override fun visitArgumentMember(ctx: SysmlParserParser.ArgumentMemberContext?): Element? {
        if (ctx == null) return null

        val parameterMembership = registry.registerParameterMembership()
        parameterMembership.ownedRelatedElement.add(visitArgument(ctx.argument()) as Element)

        return parameterMembership
    }

    override fun visitArgument(ctx: SysmlParserParser.ArgumentContext?): Element? {
        if (ctx == null) return null

        val feature = registry.registerFeature()
        feature.ownedRelationship.add(visitArgumentValue(ctx.argumentValue()) as Relationship)

        return feature
    }

    fun visitNamedArgumentList(ctx: SysmlParserParser.NamedArgumentListContext?, expression: Expression) {
        if (ctx == null) return

        ctx.namedArgumentMember().forEach { namedArgumentMemberContext ->
            expression.ownedRelationship.add(visitNamedArgumentMember(namedArgumentMemberContext) as Relationship)
        }
    }

    override fun visitNamedArgumentMember(ctx: SysmlParserParser.NamedArgumentMemberContext?): Element? {
        if (ctx == null) return null

        val parameterMembership = registry.registerParameterMembership()
        parameterMembership.ownedRelatedElement.add(visitNamedArgument(ctx.namedArgument()) as Element)

        return parameterMembership
    }

    override fun visitNamedArgument(ctx: SysmlParserParser.NamedArgumentContext?): Element? {
        if (ctx == null) return null

        val feature = registry.registerFeature()
        feature.ownedRelationship.add(visitParameterRedefinition(ctx.parameterRedefinition()) as Relationship)
        feature.ownedRelationship.add(visitArgumentValue(ctx.argumentValue()) as Relationship)

        return feature
    }

    override fun visitParameterRedefinition(ctx: SysmlParserParser.ParameterRedefinitionContext?): Element? {
        if (ctx == null) return null

        val redefinition = registry.registerRedefinition()
        registry.addReferenceAssignment(
            ReferenceAssignment(
                redefinition,
                "redefinedFeature",
                ctx.qualifiedName().text,
                Feature::class
            )
        )

        return redefinition
    }

    override fun visitArgumentValue(ctx: SysmlParserParser.ArgumentValueContext?): Element? {
        if (ctx == null) return null

        val featureValue = registry.registerFeatureValue()
        featureValue.ownedRelatedElement.add(visitOwnedExpression(ctx.ownedExpression()) as Element)

        return featureValue
    }

    override fun visitNullExpression(ctx: SysmlParserParser.NullExpressionContext?): Element? {
        return registry.registerNullExpression()
    }

    override fun visitLiteralExpression(ctx: SysmlParserParser.LiteralExpressionContext?): Element? {
        if (ctx == null) return null
        return when {
            ctx.literalBoolean() != null -> visitLiteralBoolean(ctx.literalBoolean())
            ctx.literalString() != null -> visitLiteralString(ctx.literalString())
            ctx.literalInteger() != null -> visitLiteralInteger(ctx.literalInteger())
            ctx.literalReal() != null -> visitLiteralReal(ctx.literalReal())
            ctx.literalInfinity() != null -> visitLiteralInfinity(ctx.literalInfinity())
            else -> throw ParsingException("visitLiteralExpression")
        }
    }

    override fun visitLiteralBoolean(ctx: SysmlParserParser.LiteralBooleanContext?): Element? {
        val literalBoolean = registry.registerLiteralBoolean()
        if (ctx!!.booleanValue().TRUE() != null)
            literalBoolean.value = true
        else
            literalBoolean.value = false
        return literalBoolean
    }

    override fun visitLiteralString(ctx: SysmlParserParser.LiteralStringContext?): Element? {
        val literalString = registry.registerLiteralString()
        literalString.value = ctx!!.STRING_VALUE().text
        return literalString
    }

    override fun visitLiteralInteger(ctx: SysmlParserParser.LiteralIntegerContext?): Element? {
        val literalInteger = registry.registerLiteralInteger()
        literalInteger.value = ctx!!.DECIMAL_VALUE().text.toInt()
        return literalInteger
    }

    override fun visitLiteralReal(ctx: SysmlParserParser.LiteralRealContext?): Element? {
        val literalRational = registry.registerLiteralRational()
        literalRational.value = ctx!!.realValue().text.toDouble()
        return literalRational
    }

    override fun visitLiteralInfinity(ctx: SysmlParserParser.LiteralInfinityContext?): Element? {
        val literalInfinity = registry.registerLiteralInfinity()
        return literalInfinity
    }

    fun getReferenceAssignments(): List<ReferenceAssignment<*>>{
        return registry.getReferenceAssignments()
    }

    fun getImportList(): List<Import> {
        return registry.importList
    }

    fun findQualified(qualifiedName: String): Decl? {
        return registry.rootScope.lookupQualified(qualifiedName)
    }

    fun getRootScope() = registry.rootScope

}