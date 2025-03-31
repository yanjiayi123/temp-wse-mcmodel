package org.wse.modelcopilot.util.text2modelparser.sysmlv2

import org.wse.modelcopilot.metamodel.generated.kerml.elements.*
import org.wse.modelcopilot.text2modelparser.SysmlParserParser.*
import org.wse.modelcopilot.util.text2modelparser.base.ParseUtil
import org.wse.modelcopilot.util.text2modelparser.base.finder.ImportAssignment
import org.wse.modelcopilot.util.text2modelparser.base.finder.ReferenceAssignment
import org.wse.modelcopilot.util.text2modelparser.exceptions.ParsingException

/**
 * Namespace相关文法的visitor
 */


internal fun SysMLV2Visitor.Companion.visitRootNamespace(ctx: RootNamespaceContext?): Element? {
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

internal fun SysMLV2Visitor.Companion.visitPackage(ctx: PackageContext?): Element? {
    if (ctx == null) return null
    val packageElement = registry.registerPackage(ctx)
    ctx.prefixMetadataMember().forEach {
        ParseUtil.addRelationship(packageElement, visitPrefixMetadataMember(it) as Relationship)
    }
    visitPackageDeclaration(ctx.packageDeclaration(), packageElement)
    visitPackageBody(ctx.packageBody(), packageElement)

    return packageElement
}

internal fun SysMLV2Visitor.Companion.visitLibraryPackage(ctx: LibraryPackageContext?): Element? {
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

internal fun SysMLV2Visitor.Companion.visitPackageDeclaration(
    ctx: PackageDeclarationContext?,
    packageElement: Package
) {
    if (ctx?.identification() != null) {
        visitIdentification(ctx.identification(), packageElement)
    }
}

internal fun SysMLV2Visitor.Companion.visitPackageBody(ctx: PackageBodyContext?, packageElement: Package) {
    if (ctx == null) return

    registry.enterNamespace(packageElement)

    ctx.packageBodyElement().forEach { packageBodyElementCtx ->
        ParseUtil.addRelationship(packageElement, visitPackageBodyElement(packageBodyElementCtx) as Relationship)
    }

    registry.exitNamespace(ctx)
}

internal fun SysMLV2Visitor.Companion.visitPackageBodyElement(ctx: PackageBodyElementContext?): Element? {
    if (ctx == null) return null

    return when {
        ctx.packageMember() != null -> visitPackageMember(ctx.packageMember())
        ctx.elementFilterMember() != null -> visitElementFilterMember(ctx.elementFilterMember())
        ctx.aliasMember() != null -> visitAliasMember(ctx.aliasMember())
        ctx.importRule() != null -> visitImportRule(ctx.importRule())
        else -> throw ParsingException("PackageBodyElement", ctx, registry.file.name)
    }
}

internal fun SysMLV2Visitor.Companion.visitPackageMember(ctx: PackageMemberContext?): Element? {
    if (ctx == null) return null

    val owningMembership = registry.registerOwningMembership(ctx)

    visitMemberPrefix(ctx.memberPrefix(), owningMembership)
    visitDefinitionElement(ctx.definitionElement())?.let { ParseUtil.addRelatedElement(owningMembership, it) }
    visitUsageElement(ctx.usageElement())?.let { ParseUtil.addRelatedElement(owningMembership, it) }

    return owningMembership
}

internal fun SysMLV2Visitor.Companion.visitElementFilterMember(ctx: ElementFilterMemberContext?): Element? {
    if (ctx == null) return null
    val elementFilterMember = registry.registerElementFilterMembership(ctx)
    visitMemberPrefix(ctx.memberPrefix(), elementFilterMember)
    visitOwnedExpression(ctx.ownedExpression())?.let { ParseUtil.addRelatedElement(elementFilterMember, it) }
    return elementFilterMember
}

internal fun SysMLV2Visitor.Companion.visitAliasMember(ctx: AliasMemberContext?): Element? {
    if (ctx == null) return null
    val membership = registry.registerMembership(ctx)
    visitMemberPrefix(ctx.memberPrefix(), membership)
    if (ctx.memberShortName != null)
        membership.memberShortName = ctx.memberShortName.text
    if (ctx.memberName != null)
        membership.memberName = ctx.memberName.text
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

internal fun SysMLV2Visitor.Companion.visitImportRule(ctx: ImportRuleContext?): Element? {
    if (ctx == null) return null

    val visibility = SysMLV2ParseUtil.visibilityFromStr(ctx.visibility.text)
    val isImportAll: Boolean = (ctx.isImportAll != null)
    val importElement = visitImportDeclaration(ctx.importDeclaration())
    importElement.visibility = visibility
    importElement.isImportAll = isImportAll
    visitRelationshipBody(ctx.relationshipBody(), importElement)

    return importElement
}

internal fun SysMLV2Visitor.Companion.visitImportDeclaration(ctx: ImportDeclarationContext?): Import {
    return if (ctx!!.membershipImport() != null) {
        visitMembershipImport(ctx.membershipImport())
    } else if (ctx.namespaceImport() != null) {
        visitNamespaceImport(ctx.namespaceImport())
    } else {
        throw ParsingException("ImportDeclaration", ctx, registry.file.name)
    }
}

internal fun SysMLV2Visitor.Companion.visitMembershipImport(ctx: MembershipImportContext?): MembershipImport {
    val membershipImport = registry.registerMembershipImport(ctx!!)
    visitImportedMembership(ctx.importedMembership(), membershipImport)
    return membershipImport
}

internal fun SysMLV2Visitor.Companion.visitImportedMembership(
    ctx: ImportedMembershipContext?,
    membershipImport: MembershipImport
) {
    if (ctx == null) return
    if (ctx.isRecursive != null) membershipImport.isRecursive = true
    registry.addReferenceAssignment(
        ImportAssignment(
            registry.getDecl(membershipImport)!!,
            importedName = ctx.qualifiedName().text
        ), ctx
    )
}

internal fun SysMLV2Visitor.Companion.visitNamespaceImport(ctx: NamespaceImportContext?): NamespaceImport {
    val namespaceImport = registry.registerNamespaceImport(ctx!!)
    if (ctx.importedNamespace() != null) {
        visitImportedNamespace(ctx.importedNamespace(), namespaceImport)
    } else {
        ParseUtil.addRelatedElement(namespaceImport, visitFilterPackage(ctx.filterPackage())!!)
    }
    return namespaceImport
}

internal fun SysMLV2Visitor.Companion.visitImportedNamespace(
    ctx: ImportedNamespaceContext?,
    namespaceImport: NamespaceImport
) {
    if (ctx == null) return

    if (ctx.isRecursive != null) namespaceImport.isRecursive = true
    registry.addReferenceAssignment(
        ImportAssignment(
            registry.getDecl(namespaceImport)!!,
            importedName = ctx.qualifiedName().text
        ), ctx
    )
}

internal fun SysMLV2Visitor.Companion.visitFilterPackage(ctx: FilterPackageContext?): Element? {
    if (ctx == null) return null
    val filterPackage = registry.registerPackage(ctx)
    ParseUtil.addRelationship(filterPackage, visitFilterPackageImport(ctx.filterPackageImport()) as Relationship)
    ctx.filterPackageMember().forEach {
        ParseUtil.addRelationship(filterPackage, visitFilterPackageMember(it) as Relationship)
    }
    return filterPackage
}

internal fun SysMLV2Visitor.Companion.visitFilterPackageImport(ctx: FilterPackageImportContext?): Element? {
    val importElement = if (ctx!!.filterPackageMembershipImport() != null) {
        visitFilterPackageMembershipImport(ctx.filterPackageMembershipImport())
    } else {
        visitFilterPackageNamespaceImport(ctx.filterPackageNamespaceImport())
    }
    return importElement
}

internal fun SysMLV2Visitor.Companion.visitFilterPackageMembershipImport(ctx: FilterPackageMembershipImportContext?): Element? {
    if (ctx == null) return null
    val membershipImport = registry.registerMembershipImport(ctx)
    visitImportedMembership(ctx.importedMembership(), membershipImport)
    return membershipImport
}

internal fun SysMLV2Visitor.Companion.visitFilterPackageNamespaceImport(ctx: FilterPackageNamespaceImportContext?): Element? {
    if (ctx == null) return null
    val namespaceImport = registry.registerNamespaceImport(ctx)
    visitImportedNamespace(ctx.importedNamespace(), namespaceImport)
    return namespaceImport
}

internal fun SysMLV2Visitor.Companion.visitFilterPackageMember(ctx: FilterPackageMemberContext?): Element? {
    if (ctx == null) return null
    val elementFilterMembership = registry.registerElementFilterMembership(ctx)
    elementFilterMembership.visibility = VisibilityKind.PRIVATE
    ParseUtil.addRelatedElement(elementFilterMembership, visitOwnedExpression(ctx.ownedExpression())!!)
    return elementFilterMembership
}

internal fun SysMLV2Visitor.Companion.visitDefinitionElement(ctx: DefinitionElementContext?): Element? {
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
        ctx.flowDefinition() != null -> visitFlowDefinition(ctx.flowDefinition())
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

internal fun SysMLV2Visitor.Companion.visitUsageElement(ctx: UsageElementContext?): Element? {
    if (ctx == null) return null
    return when {
        ctx.nonOccurrenceUsageElement() != null -> visitNonOccurrenceUsageElement(ctx.nonOccurrenceUsageElement())
        ctx.occurrenceUsageElement() != null -> visitOccurrenceUsageElement(ctx.occurrenceUsageElement())
        else -> throw ParsingException("UsageElement", ctx, registry.file.name)
    }
}