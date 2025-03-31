package org.wse.modelcopilot.util.text2modelparser.sysmlv2

import org.wse.modelcopilot.metamodel.generated.kerml.elements.AnnotatingElement
import org.wse.modelcopilot.metamodel.generated.kerml.elements.Element
import org.wse.modelcopilot.text2modelparser.SysmlParserParser.*
import org.wse.modelcopilot.util.text2modelparser.base.ParseUtil
import org.wse.modelcopilot.util.text2modelparser.base.finder.ReferenceAssignment
import org.wse.modelcopilot.util.text2modelparser.exceptions.ParsingException

/**
 * Annotation相关文法的visitor
 */


internal fun SysMLV2Visitor.Companion.visitAnnotation(ctx: AnnotationContext): org.wse.modelcopilot.metamodel.generated.kerml.elements.Annotation {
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

internal fun SysMLV2Visitor.Companion.visitOwnedAnnotation(ctx: OwnedAnnotationContext?): Element? {
    if (ctx == null) return null
    val annotation = registry.registerAnnotation(ctx)
    annotation.annotatingElement = visitAnnotatingElement(ctx.annotatingElement()) as AnnotatingElement
    ParseUtil.addRelatedElement(annotation, annotation.annotatingElement)
    return annotation
}

internal fun SysMLV2Visitor.Companion.visitAnnotatingMember(ctx: AnnotatingMemberContext?): Element? {
    if (ctx == null) return null
    val owningMembership = registry.registerOwningMembership(ctx)
    ParseUtil.addRelatedElement(owningMembership, visitAnnotatingElement(ctx.annotatingElement())!!)
    return owningMembership
}

internal fun SysMLV2Visitor.Companion.visitAnnotatingElement(ctx: AnnotatingElementContext?): Element? {
    if (ctx == null) return null
    return when {
        ctx.comment() != null -> visitComment(ctx.comment())
        ctx.documentation() != null -> visitDocumentation(ctx.documentation())
        ctx.textualRepresentation() != null -> visitTextualRepresentation(ctx.textualRepresentation())
        ctx.metadataUsage() != null -> visitMetadataUsage(ctx.metadataUsage())
        else -> throw ParsingException("AnnotatingElement", ctx, registry.file.name)
    }
}

internal fun SysMLV2Visitor.Companion.visitComment(ctx: CommentContext?): Element? {
    if (ctx == null) return null
    val comment = registry.registerComment(ctx)

    ctx.identification()?.let { visitIdentification(it, comment) }
    ctx.annotation().forEach { annotationCtx ->
        val annotation = visitAnnotation(annotationCtx)
        comment.annotation.add(annotation)
        ParseUtil.addRelationship(comment, annotation)
    }

    ctx.locale?.let { comment.locale = it.text }
    comment.body = ctx.body.text

    return comment
}

internal fun SysMLV2Visitor.Companion.visitDocumentation(ctx: DocumentationContext?): Element? {
    if (ctx == null) return null
    val documentation = registry.registerDocumentation(ctx)

    ctx.identification()?.let { visitIdentification(it, documentation) }
    ctx.locale?.let { documentation.locale = it.text }
    documentation.body = ctx.body.text
    return documentation
}

internal fun SysMLV2Visitor.Companion.visitTextualRepresentation(ctx: TextualRepresentationContext?): Element? {
    if (ctx == null) return null
    val textualRepresentation = registry.registerTextualRepresentation(ctx)

    ctx.identification()?.let { visitIdentification(it, textualRepresentation) }
    textualRepresentation.language = ctx.language.text
    textualRepresentation.body = ctx.body.text
    return textualRepresentation
}