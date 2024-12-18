// Generated from D:/Code/WSE-ModelCopilot/modelcopilot-bankend/text2model-parser/src/main/antlr4/org/wse/modelcopilot/text2modelparser/SysmlParser.g4 by ANTLR 4.13.2
import org.antlr.v4.runtime.tree.ParseTreeVisitor;

/**
 * This interface defines a complete generic visitor for a parse tree produced
 * by {@link SysmlParserParser}.
 *
 * @param <T> The return type of the visit operation. Use {@link Void} for
 * operations with no return type.
 */
public interface SysmlParserVisitor<T> extends ParseTreeVisitor<T> {
	/**
	 * Visit a parse tree produced by {@link SysmlParserParser#root}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitRoot(SysmlParserParser.RootContext ctx);
	/**
	 * Visit a parse tree produced by {@link SysmlParserParser#rootNamespace}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitRootNamespace(SysmlParserParser.RootNamespaceContext ctx);
	/**
	 * Visit a parse tree produced by {@link SysmlParserParser#annotation}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitAnnotation(SysmlParserParser.AnnotationContext ctx);
	/**
	 * Visit a parse tree produced by {@link SysmlParserParser#ownedAnnotation}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitOwnedAnnotation(SysmlParserParser.OwnedAnnotationContext ctx);
	/**
	 * Visit a parse tree produced by {@link SysmlParserParser#annotatingMember}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitAnnotatingMember(SysmlParserParser.AnnotatingMemberContext ctx);
	/**
	 * Visit a parse tree produced by {@link SysmlParserParser#annotatingElement}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitAnnotatingElement(SysmlParserParser.AnnotatingElementContext ctx);
	/**
	 * Visit a parse tree produced by {@link SysmlParserParser#comment}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitComment(SysmlParserParser.CommentContext ctx);
	/**
	 * Visit a parse tree produced by {@link SysmlParserParser#documentation}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitDocumentation(SysmlParserParser.DocumentationContext ctx);
	/**
	 * Visit a parse tree produced by {@link SysmlParserParser#textualRepresentation}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitTextualRepresentation(SysmlParserParser.TextualRepresentationContext ctx);
	/**
	 * Visit a parse tree produced by {@link SysmlParserParser#metadataKeyword}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitMetadataKeyword(SysmlParserParser.MetadataKeywordContext ctx);
	/**
	 * Visit a parse tree produced by {@link SysmlParserParser#metadataUsageKeyword}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitMetadataUsageKeyword(SysmlParserParser.MetadataUsageKeywordContext ctx);
	/**
	 * Visit a parse tree produced by {@link SysmlParserParser#metadataTyping}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitMetadataTyping(SysmlParserParser.MetadataTypingContext ctx);
	/**
	 * Visit a parse tree produced by {@link SysmlParserParser#metadataUsage}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitMetadataUsage(SysmlParserParser.MetadataUsageContext ctx);
	/**
	 * Visit a parse tree produced by {@link SysmlParserParser#metadataUsageDeclaration}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitMetadataUsageDeclaration(SysmlParserParser.MetadataUsageDeclarationContext ctx);
	/**
	 * Visit a parse tree produced by {@link SysmlParserParser#metadataBody}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitMetadataBody(SysmlParserParser.MetadataBodyContext ctx);
	/**
	 * Visit a parse tree produced by {@link SysmlParserParser#metadataBodyUsage}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitMetadataBodyUsage(SysmlParserParser.MetadataBodyUsageContext ctx);
	/**
	 * Visit a parse tree produced by {@link SysmlParserParser#metadataBodyUsageMember}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitMetadataBodyUsageMember(SysmlParserParser.MetadataBodyUsageMemberContext ctx);
	/**
	 * Visit a parse tree produced by {@link SysmlParserParser#prefixMetadataMember}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitPrefixMetadataMember(SysmlParserParser.PrefixMetadataMemberContext ctx);
	/**
	 * Visit a parse tree produced by {@link SysmlParserParser#prefixMetadataUsage}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitPrefixMetadataUsage(SysmlParserParser.PrefixMetadataUsageContext ctx);
	/**
	 * Visit a parse tree produced by {@link SysmlParserParser#usageExtensionKeyword}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitUsageExtensionKeyword(SysmlParserParser.UsageExtensionKeywordContext ctx);
	/**
	 * Visit a parse tree produced by {@link SysmlParserParser#packageBodyElement}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitPackageBodyElement(SysmlParserParser.PackageBodyElementContext ctx);
	/**
	 * Visit a parse tree produced by {@link SysmlParserParser#packageMember}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitPackageMember(SysmlParserParser.PackageMemberContext ctx);
	/**
	 * Visit a parse tree produced by {@link SysmlParserParser#package}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitPackage(SysmlParserParser.PackageContext ctx);
	/**
	 * Visit a parse tree produced by {@link SysmlParserParser#packageDeclaration}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitPackageDeclaration(SysmlParserParser.PackageDeclarationContext ctx);
	/**
	 * Visit a parse tree produced by {@link SysmlParserParser#packageBody}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitPackageBody(SysmlParserParser.PackageBodyContext ctx);
	/**
	 * Visit a parse tree produced by {@link SysmlParserParser#definitionElement}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitDefinitionElement(SysmlParserParser.DefinitionElementContext ctx);
	/**
	 * Visit a parse tree produced by {@link SysmlParserParser#usageElement}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitUsageElement(SysmlParserParser.UsageElementContext ctx);
	/**
	 * Visit a parse tree produced by {@link SysmlParserParser#partDefinition}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitPartDefinition(SysmlParserParser.PartDefinitionContext ctx);
	/**
	 * Visit a parse tree produced by {@link SysmlParserParser#partUsage}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitPartUsage(SysmlParserParser.PartUsageContext ctx);
	/**
	 * Visit a parse tree produced by {@link SysmlParserParser#partUsageKeyword}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitPartUsageKeyword(SysmlParserParser.PartUsageKeywordContext ctx);
	/**
	 * Visit a parse tree produced by {@link SysmlParserParser#basicDefinitionPrefix}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitBasicDefinitionPrefix(SysmlParserParser.BasicDefinitionPrefixContext ctx);
	/**
	 * Visit a parse tree produced by {@link SysmlParserParser#definitionExtensionKeyword}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitDefinitionExtensionKeyword(SysmlParserParser.DefinitionExtensionKeywordContext ctx);
	/**
	 * Visit a parse tree produced by {@link SysmlParserParser#definitionPrefix}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitDefinitionPrefix(SysmlParserParser.DefinitionPrefixContext ctx);
	/**
	 * Visit a parse tree produced by {@link SysmlParserParser#definition}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitDefinition(SysmlParserParser.DefinitionContext ctx);
	/**
	 * Visit a parse tree produced by {@link SysmlParserParser#definitionDeclaration}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitDefinitionDeclaration(SysmlParserParser.DefinitionDeclarationContext ctx);
	/**
	 * Visit a parse tree produced by {@link SysmlParserParser#definitionBody}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitDefinitionBody(SysmlParserParser.DefinitionBodyContext ctx);
	/**
	 * Visit a parse tree produced by {@link SysmlParserParser#definitionMember}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitDefinitionMember(SysmlParserParser.DefinitionMemberContext ctx);
	/**
	 * Visit a parse tree produced by {@link SysmlParserParser#usage}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitUsage(SysmlParserParser.UsageContext ctx);
	/**
	 * Visit a parse tree produced by {@link SysmlParserParser#usageDeclaration}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitUsageDeclaration(SysmlParserParser.UsageDeclarationContext ctx);
	/**
	 * Visit a parse tree produced by {@link SysmlParserParser#usageCompletion}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitUsageCompletion(SysmlParserParser.UsageCompletionContext ctx);
	/**
	 * Visit a parse tree produced by {@link SysmlParserParser#usageBody}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitUsageBody(SysmlParserParser.UsageBodyContext ctx);
	/**
	 * Visit a parse tree produced by {@link SysmlParserParser#valuePart}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitValuePart(SysmlParserParser.ValuePartContext ctx);
	/**
	 * Visit a parse tree produced by {@link SysmlParserParser#featureValue}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitFeatureValue(SysmlParserParser.FeatureValueContext ctx);
	/**
	 * Visit a parse tree produced by {@link SysmlParserParser#portDefKeyword}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitPortDefKeyword(SysmlParserParser.PortDefKeywordContext ctx);
	/**
	 * Visit a parse tree produced by {@link SysmlParserParser#portDefinition}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitPortDefinition(SysmlParserParser.PortDefinitionContext ctx);
	/**
	 * Visit a parse tree produced by {@link SysmlParserParser#conjugatedPortDefinitionMember}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitConjugatedPortDefinitionMember(SysmlParserParser.ConjugatedPortDefinitionMemberContext ctx);
	/**
	 * Visit a parse tree produced by {@link SysmlParserParser#conjugatedPortDefinition}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitConjugatedPortDefinition(SysmlParserParser.ConjugatedPortDefinitionContext ctx);
	/**
	 * Visit a parse tree produced by {@link SysmlParserParser#portConjugation}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitPortConjugation(SysmlParserParser.PortConjugationContext ctx);
	/**
	 * Visit a parse tree produced by {@link SysmlParserParser#conjugatedPortTyping}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitConjugatedPortTyping(SysmlParserParser.ConjugatedPortTypingContext ctx);
	/**
	 * Visit a parse tree produced by {@link SysmlParserParser#conjugatedQualifiedName}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitConjugatedQualifiedName(SysmlParserParser.ConjugatedQualifiedNameContext ctx);
	/**
	 * Visit a parse tree produced by {@link SysmlParserParser#portUsageKeyword}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitPortUsageKeyword(SysmlParserParser.PortUsageKeywordContext ctx);
	/**
	 * Visit a parse tree produced by {@link SysmlParserParser#portUsage}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitPortUsage(SysmlParserParser.PortUsageContext ctx);
	/**
	 * Visit a parse tree produced by {@link SysmlParserParser#nonOccurrenceUsageElement}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitNonOccurrenceUsageElement(SysmlParserParser.NonOccurrenceUsageElementContext ctx);
	/**
	 * Visit a parse tree produced by {@link SysmlParserParser#occurrenceUsageElement}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitOccurrenceUsageElement(SysmlParserParser.OccurrenceUsageElementContext ctx);
	/**
	 * Visit a parse tree produced by {@link SysmlParserParser#structureUsageElement}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitStructureUsageElement(SysmlParserParser.StructureUsageElementContext ctx);
	/**
	 * Visit a parse tree produced by {@link SysmlParserParser#enumerationDefKeyword}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitEnumerationDefKeyword(SysmlParserParser.EnumerationDefKeywordContext ctx);
	/**
	 * Visit a parse tree produced by {@link SysmlParserParser#enumerationUsageKeyword}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitEnumerationUsageKeyword(SysmlParserParser.EnumerationUsageKeywordContext ctx);
	/**
	 * Visit a parse tree produced by {@link SysmlParserParser#enumerationDefinition}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitEnumerationDefinition(SysmlParserParser.EnumerationDefinitionContext ctx);
	/**
	 * Visit a parse tree produced by {@link SysmlParserParser#enumerationBody}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitEnumerationBody(SysmlParserParser.EnumerationBodyContext ctx);
	/**
	 * Visit a parse tree produced by {@link SysmlParserParser#enumerationUsageMember}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitEnumerationUsageMember(SysmlParserParser.EnumerationUsageMemberContext ctx);
	/**
	 * Visit a parse tree produced by {@link SysmlParserParser#enumeratedValue}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitEnumeratedValue(SysmlParserParser.EnumeratedValueContext ctx);
	/**
	 * Visit a parse tree produced by {@link SysmlParserParser#enumerationUsage}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitEnumerationUsage(SysmlParserParser.EnumerationUsageContext ctx);
	/**
	 * Visit a parse tree produced by {@link SysmlParserParser#occurrenceDefinitionPrefix}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitOccurrenceDefinitionPrefix(SysmlParserParser.OccurrenceDefinitionPrefixContext ctx);
	/**
	 * Visit a parse tree produced by {@link SysmlParserParser#occurrenceUsagePrefix}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitOccurrenceUsagePrefix(SysmlParserParser.OccurrenceUsagePrefixContext ctx);
	/**
	 * Visit a parse tree produced by {@link SysmlParserParser#featureDeclaration}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitFeatureDeclaration(SysmlParserParser.FeatureDeclarationContext ctx);
	/**
	 * Visit a parse tree produced by {@link SysmlParserParser#memberPrefix}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitMemberPrefix(SysmlParserParser.MemberPrefixContext ctx);
	/**
	 * Visit a parse tree produced by {@link SysmlParserParser#visibilityIndicator}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitVisibilityIndicator(SysmlParserParser.VisibilityIndicatorContext ctx);
	/**
	 * Visit a parse tree produced by {@link SysmlParserParser#identification}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitIdentification(SysmlParserParser.IdentificationContext ctx);
	/**
	 * Visit a parse tree produced by {@link SysmlParserParser#name}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitName(SysmlParserParser.NameContext ctx);
	/**
	 * Visit a parse tree produced by {@link SysmlParserParser#relationshipBody}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitRelationshipBody(SysmlParserParser.RelationshipBodyContext ctx);
	/**
	 * Visit a parse tree produced by {@link SysmlParserParser#qualifiedName}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitQualifiedName(SysmlParserParser.QualifiedNameContext ctx);
	/**
	 * Visit a parse tree produced by {@link SysmlParserParser#qualification}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitQualification(SysmlParserParser.QualificationContext ctx);
	/**
	 * Visit a parse tree produced by {@link SysmlParserParser#ownedExpression}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitOwnedExpression(SysmlParserParser.OwnedExpressionContext ctx);
}