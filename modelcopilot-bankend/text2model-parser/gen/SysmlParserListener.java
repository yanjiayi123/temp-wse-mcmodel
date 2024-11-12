// Generated from D:/Code/WSE-ModelCopilot/modelcopilot-bankend/text2model-parser/src/main/antlr4/org/wse/modelcopilot/text2modelparser/SysmlParser.g4 by ANTLR 4.13.2
import org.antlr.v4.runtime.tree.ParseTreeListener;

/**
 * This interface defines a complete listener for a parse tree produced by
 * {@link SysmlParserParser}.
 */
public interface SysmlParserListener extends ParseTreeListener {
	/**
	 * Enter a parse tree produced by {@link SysmlParserParser#root}.
	 * @param ctx the parse tree
	 */
	void enterRoot(SysmlParserParser.RootContext ctx);
	/**
	 * Exit a parse tree produced by {@link SysmlParserParser#root}.
	 * @param ctx the parse tree
	 */
	void exitRoot(SysmlParserParser.RootContext ctx);
	/**
	 * Enter a parse tree produced by {@link SysmlParserParser#rootNamespace}.
	 * @param ctx the parse tree
	 */
	void enterRootNamespace(SysmlParserParser.RootNamespaceContext ctx);
	/**
	 * Exit a parse tree produced by {@link SysmlParserParser#rootNamespace}.
	 * @param ctx the parse tree
	 */
	void exitRootNamespace(SysmlParserParser.RootNamespaceContext ctx);
	/**
	 * Enter a parse tree produced by {@link SysmlParserParser#annotation}.
	 * @param ctx the parse tree
	 */
	void enterAnnotation(SysmlParserParser.AnnotationContext ctx);
	/**
	 * Exit a parse tree produced by {@link SysmlParserParser#annotation}.
	 * @param ctx the parse tree
	 */
	void exitAnnotation(SysmlParserParser.AnnotationContext ctx);
	/**
	 * Enter a parse tree produced by {@link SysmlParserParser#ownedAnnotation}.
	 * @param ctx the parse tree
	 */
	void enterOwnedAnnotation(SysmlParserParser.OwnedAnnotationContext ctx);
	/**
	 * Exit a parse tree produced by {@link SysmlParserParser#ownedAnnotation}.
	 * @param ctx the parse tree
	 */
	void exitOwnedAnnotation(SysmlParserParser.OwnedAnnotationContext ctx);
	/**
	 * Enter a parse tree produced by {@link SysmlParserParser#annotatingMember}.
	 * @param ctx the parse tree
	 */
	void enterAnnotatingMember(SysmlParserParser.AnnotatingMemberContext ctx);
	/**
	 * Exit a parse tree produced by {@link SysmlParserParser#annotatingMember}.
	 * @param ctx the parse tree
	 */
	void exitAnnotatingMember(SysmlParserParser.AnnotatingMemberContext ctx);
	/**
	 * Enter a parse tree produced by {@link SysmlParserParser#annotatingElement}.
	 * @param ctx the parse tree
	 */
	void enterAnnotatingElement(SysmlParserParser.AnnotatingElementContext ctx);
	/**
	 * Exit a parse tree produced by {@link SysmlParserParser#annotatingElement}.
	 * @param ctx the parse tree
	 */
	void exitAnnotatingElement(SysmlParserParser.AnnotatingElementContext ctx);
	/**
	 * Enter a parse tree produced by {@link SysmlParserParser#comment}.
	 * @param ctx the parse tree
	 */
	void enterComment(SysmlParserParser.CommentContext ctx);
	/**
	 * Exit a parse tree produced by {@link SysmlParserParser#comment}.
	 * @param ctx the parse tree
	 */
	void exitComment(SysmlParserParser.CommentContext ctx);
	/**
	 * Enter a parse tree produced by {@link SysmlParserParser#documentation}.
	 * @param ctx the parse tree
	 */
	void enterDocumentation(SysmlParserParser.DocumentationContext ctx);
	/**
	 * Exit a parse tree produced by {@link SysmlParserParser#documentation}.
	 * @param ctx the parse tree
	 */
	void exitDocumentation(SysmlParserParser.DocumentationContext ctx);
	/**
	 * Enter a parse tree produced by {@link SysmlParserParser#textualRepresentation}.
	 * @param ctx the parse tree
	 */
	void enterTextualRepresentation(SysmlParserParser.TextualRepresentationContext ctx);
	/**
	 * Exit a parse tree produced by {@link SysmlParserParser#textualRepresentation}.
	 * @param ctx the parse tree
	 */
	void exitTextualRepresentation(SysmlParserParser.TextualRepresentationContext ctx);
	/**
	 * Enter a parse tree produced by {@link SysmlParserParser#metadataKeyword}.
	 * @param ctx the parse tree
	 */
	void enterMetadataKeyword(SysmlParserParser.MetadataKeywordContext ctx);
	/**
	 * Exit a parse tree produced by {@link SysmlParserParser#metadataKeyword}.
	 * @param ctx the parse tree
	 */
	void exitMetadataKeyword(SysmlParserParser.MetadataKeywordContext ctx);
	/**
	 * Enter a parse tree produced by {@link SysmlParserParser#metadataUsageKeyword}.
	 * @param ctx the parse tree
	 */
	void enterMetadataUsageKeyword(SysmlParserParser.MetadataUsageKeywordContext ctx);
	/**
	 * Exit a parse tree produced by {@link SysmlParserParser#metadataUsageKeyword}.
	 * @param ctx the parse tree
	 */
	void exitMetadataUsageKeyword(SysmlParserParser.MetadataUsageKeywordContext ctx);
	/**
	 * Enter a parse tree produced by {@link SysmlParserParser#metadataTyping}.
	 * @param ctx the parse tree
	 */
	void enterMetadataTyping(SysmlParserParser.MetadataTypingContext ctx);
	/**
	 * Exit a parse tree produced by {@link SysmlParserParser#metadataTyping}.
	 * @param ctx the parse tree
	 */
	void exitMetadataTyping(SysmlParserParser.MetadataTypingContext ctx);
	/**
	 * Enter a parse tree produced by {@link SysmlParserParser#metadataUsage}.
	 * @param ctx the parse tree
	 */
	void enterMetadataUsage(SysmlParserParser.MetadataUsageContext ctx);
	/**
	 * Exit a parse tree produced by {@link SysmlParserParser#metadataUsage}.
	 * @param ctx the parse tree
	 */
	void exitMetadataUsage(SysmlParserParser.MetadataUsageContext ctx);
	/**
	 * Enter a parse tree produced by {@link SysmlParserParser#metadataUsageDeclaration}.
	 * @param ctx the parse tree
	 */
	void enterMetadataUsageDeclaration(SysmlParserParser.MetadataUsageDeclarationContext ctx);
	/**
	 * Exit a parse tree produced by {@link SysmlParserParser#metadataUsageDeclaration}.
	 * @param ctx the parse tree
	 */
	void exitMetadataUsageDeclaration(SysmlParserParser.MetadataUsageDeclarationContext ctx);
	/**
	 * Enter a parse tree produced by {@link SysmlParserParser#metadataBody}.
	 * @param ctx the parse tree
	 */
	void enterMetadataBody(SysmlParserParser.MetadataBodyContext ctx);
	/**
	 * Exit a parse tree produced by {@link SysmlParserParser#metadataBody}.
	 * @param ctx the parse tree
	 */
	void exitMetadataBody(SysmlParserParser.MetadataBodyContext ctx);
	/**
	 * Enter a parse tree produced by {@link SysmlParserParser#metadataBodyUsage}.
	 * @param ctx the parse tree
	 */
	void enterMetadataBodyUsage(SysmlParserParser.MetadataBodyUsageContext ctx);
	/**
	 * Exit a parse tree produced by {@link SysmlParserParser#metadataBodyUsage}.
	 * @param ctx the parse tree
	 */
	void exitMetadataBodyUsage(SysmlParserParser.MetadataBodyUsageContext ctx);
	/**
	 * Enter a parse tree produced by {@link SysmlParserParser#metadataBodyUsageMember}.
	 * @param ctx the parse tree
	 */
	void enterMetadataBodyUsageMember(SysmlParserParser.MetadataBodyUsageMemberContext ctx);
	/**
	 * Exit a parse tree produced by {@link SysmlParserParser#metadataBodyUsageMember}.
	 * @param ctx the parse tree
	 */
	void exitMetadataBodyUsageMember(SysmlParserParser.MetadataBodyUsageMemberContext ctx);
	/**
	 * Enter a parse tree produced by {@link SysmlParserParser#prefixMetadataMember}.
	 * @param ctx the parse tree
	 */
	void enterPrefixMetadataMember(SysmlParserParser.PrefixMetadataMemberContext ctx);
	/**
	 * Exit a parse tree produced by {@link SysmlParserParser#prefixMetadataMember}.
	 * @param ctx the parse tree
	 */
	void exitPrefixMetadataMember(SysmlParserParser.PrefixMetadataMemberContext ctx);
	/**
	 * Enter a parse tree produced by {@link SysmlParserParser#prefixMetadataUsage}.
	 * @param ctx the parse tree
	 */
	void enterPrefixMetadataUsage(SysmlParserParser.PrefixMetadataUsageContext ctx);
	/**
	 * Exit a parse tree produced by {@link SysmlParserParser#prefixMetadataUsage}.
	 * @param ctx the parse tree
	 */
	void exitPrefixMetadataUsage(SysmlParserParser.PrefixMetadataUsageContext ctx);
	/**
	 * Enter a parse tree produced by {@link SysmlParserParser#usageExtensionKeyword}.
	 * @param ctx the parse tree
	 */
	void enterUsageExtensionKeyword(SysmlParserParser.UsageExtensionKeywordContext ctx);
	/**
	 * Exit a parse tree produced by {@link SysmlParserParser#usageExtensionKeyword}.
	 * @param ctx the parse tree
	 */
	void exitUsageExtensionKeyword(SysmlParserParser.UsageExtensionKeywordContext ctx);
	/**
	 * Enter a parse tree produced by {@link SysmlParserParser#packageBodyElement}.
	 * @param ctx the parse tree
	 */
	void enterPackageBodyElement(SysmlParserParser.PackageBodyElementContext ctx);
	/**
	 * Exit a parse tree produced by {@link SysmlParserParser#packageBodyElement}.
	 * @param ctx the parse tree
	 */
	void exitPackageBodyElement(SysmlParserParser.PackageBodyElementContext ctx);
	/**
	 * Enter a parse tree produced by {@link SysmlParserParser#packageMember}.
	 * @param ctx the parse tree
	 */
	void enterPackageMember(SysmlParserParser.PackageMemberContext ctx);
	/**
	 * Exit a parse tree produced by {@link SysmlParserParser#packageMember}.
	 * @param ctx the parse tree
	 */
	void exitPackageMember(SysmlParserParser.PackageMemberContext ctx);
	/**
	 * Enter a parse tree produced by {@link SysmlParserParser#package}.
	 * @param ctx the parse tree
	 */
	void enterPackage(SysmlParserParser.PackageContext ctx);
	/**
	 * Exit a parse tree produced by {@link SysmlParserParser#package}.
	 * @param ctx the parse tree
	 */
	void exitPackage(SysmlParserParser.PackageContext ctx);
	/**
	 * Enter a parse tree produced by {@link SysmlParserParser#packageDeclaration}.
	 * @param ctx the parse tree
	 */
	void enterPackageDeclaration(SysmlParserParser.PackageDeclarationContext ctx);
	/**
	 * Exit a parse tree produced by {@link SysmlParserParser#packageDeclaration}.
	 * @param ctx the parse tree
	 */
	void exitPackageDeclaration(SysmlParserParser.PackageDeclarationContext ctx);
	/**
	 * Enter a parse tree produced by {@link SysmlParserParser#packageBody}.
	 * @param ctx the parse tree
	 */
	void enterPackageBody(SysmlParserParser.PackageBodyContext ctx);
	/**
	 * Exit a parse tree produced by {@link SysmlParserParser#packageBody}.
	 * @param ctx the parse tree
	 */
	void exitPackageBody(SysmlParserParser.PackageBodyContext ctx);
	/**
	 * Enter a parse tree produced by {@link SysmlParserParser#definitionElement}.
	 * @param ctx the parse tree
	 */
	void enterDefinitionElement(SysmlParserParser.DefinitionElementContext ctx);
	/**
	 * Exit a parse tree produced by {@link SysmlParserParser#definitionElement}.
	 * @param ctx the parse tree
	 */
	void exitDefinitionElement(SysmlParserParser.DefinitionElementContext ctx);
	/**
	 * Enter a parse tree produced by {@link SysmlParserParser#usageElement}.
	 * @param ctx the parse tree
	 */
	void enterUsageElement(SysmlParserParser.UsageElementContext ctx);
	/**
	 * Exit a parse tree produced by {@link SysmlParserParser#usageElement}.
	 * @param ctx the parse tree
	 */
	void exitUsageElement(SysmlParserParser.UsageElementContext ctx);
	/**
	 * Enter a parse tree produced by {@link SysmlParserParser#partDefinition}.
	 * @param ctx the parse tree
	 */
	void enterPartDefinition(SysmlParserParser.PartDefinitionContext ctx);
	/**
	 * Exit a parse tree produced by {@link SysmlParserParser#partDefinition}.
	 * @param ctx the parse tree
	 */
	void exitPartDefinition(SysmlParserParser.PartDefinitionContext ctx);
	/**
	 * Enter a parse tree produced by {@link SysmlParserParser#partUsage}.
	 * @param ctx the parse tree
	 */
	void enterPartUsage(SysmlParserParser.PartUsageContext ctx);
	/**
	 * Exit a parse tree produced by {@link SysmlParserParser#partUsage}.
	 * @param ctx the parse tree
	 */
	void exitPartUsage(SysmlParserParser.PartUsageContext ctx);
	/**
	 * Enter a parse tree produced by {@link SysmlParserParser#partUsageKeyword}.
	 * @param ctx the parse tree
	 */
	void enterPartUsageKeyword(SysmlParserParser.PartUsageKeywordContext ctx);
	/**
	 * Exit a parse tree produced by {@link SysmlParserParser#partUsageKeyword}.
	 * @param ctx the parse tree
	 */
	void exitPartUsageKeyword(SysmlParserParser.PartUsageKeywordContext ctx);
	/**
	 * Enter a parse tree produced by {@link SysmlParserParser#basicDefinitionPrefix}.
	 * @param ctx the parse tree
	 */
	void enterBasicDefinitionPrefix(SysmlParserParser.BasicDefinitionPrefixContext ctx);
	/**
	 * Exit a parse tree produced by {@link SysmlParserParser#basicDefinitionPrefix}.
	 * @param ctx the parse tree
	 */
	void exitBasicDefinitionPrefix(SysmlParserParser.BasicDefinitionPrefixContext ctx);
	/**
	 * Enter a parse tree produced by {@link SysmlParserParser#definitionExtensionKeyword}.
	 * @param ctx the parse tree
	 */
	void enterDefinitionExtensionKeyword(SysmlParserParser.DefinitionExtensionKeywordContext ctx);
	/**
	 * Exit a parse tree produced by {@link SysmlParserParser#definitionExtensionKeyword}.
	 * @param ctx the parse tree
	 */
	void exitDefinitionExtensionKeyword(SysmlParserParser.DefinitionExtensionKeywordContext ctx);
	/**
	 * Enter a parse tree produced by {@link SysmlParserParser#definitionPrefix}.
	 * @param ctx the parse tree
	 */
	void enterDefinitionPrefix(SysmlParserParser.DefinitionPrefixContext ctx);
	/**
	 * Exit a parse tree produced by {@link SysmlParserParser#definitionPrefix}.
	 * @param ctx the parse tree
	 */
	void exitDefinitionPrefix(SysmlParserParser.DefinitionPrefixContext ctx);
	/**
	 * Enter a parse tree produced by {@link SysmlParserParser#definition}.
	 * @param ctx the parse tree
	 */
	void enterDefinition(SysmlParserParser.DefinitionContext ctx);
	/**
	 * Exit a parse tree produced by {@link SysmlParserParser#definition}.
	 * @param ctx the parse tree
	 */
	void exitDefinition(SysmlParserParser.DefinitionContext ctx);
	/**
	 * Enter a parse tree produced by {@link SysmlParserParser#definitionDeclaration}.
	 * @param ctx the parse tree
	 */
	void enterDefinitionDeclaration(SysmlParserParser.DefinitionDeclarationContext ctx);
	/**
	 * Exit a parse tree produced by {@link SysmlParserParser#definitionDeclaration}.
	 * @param ctx the parse tree
	 */
	void exitDefinitionDeclaration(SysmlParserParser.DefinitionDeclarationContext ctx);
	/**
	 * Enter a parse tree produced by {@link SysmlParserParser#definitionBody}.
	 * @param ctx the parse tree
	 */
	void enterDefinitionBody(SysmlParserParser.DefinitionBodyContext ctx);
	/**
	 * Exit a parse tree produced by {@link SysmlParserParser#definitionBody}.
	 * @param ctx the parse tree
	 */
	void exitDefinitionBody(SysmlParserParser.DefinitionBodyContext ctx);
	/**
	 * Enter a parse tree produced by {@link SysmlParserParser#definitionMember}.
	 * @param ctx the parse tree
	 */
	void enterDefinitionMember(SysmlParserParser.DefinitionMemberContext ctx);
	/**
	 * Exit a parse tree produced by {@link SysmlParserParser#definitionMember}.
	 * @param ctx the parse tree
	 */
	void exitDefinitionMember(SysmlParserParser.DefinitionMemberContext ctx);
	/**
	 * Enter a parse tree produced by {@link SysmlParserParser#usage}.
	 * @param ctx the parse tree
	 */
	void enterUsage(SysmlParserParser.UsageContext ctx);
	/**
	 * Exit a parse tree produced by {@link SysmlParserParser#usage}.
	 * @param ctx the parse tree
	 */
	void exitUsage(SysmlParserParser.UsageContext ctx);
	/**
	 * Enter a parse tree produced by {@link SysmlParserParser#usageDeclaration}.
	 * @param ctx the parse tree
	 */
	void enterUsageDeclaration(SysmlParserParser.UsageDeclarationContext ctx);
	/**
	 * Exit a parse tree produced by {@link SysmlParserParser#usageDeclaration}.
	 * @param ctx the parse tree
	 */
	void exitUsageDeclaration(SysmlParserParser.UsageDeclarationContext ctx);
	/**
	 * Enter a parse tree produced by {@link SysmlParserParser#usageCompletion}.
	 * @param ctx the parse tree
	 */
	void enterUsageCompletion(SysmlParserParser.UsageCompletionContext ctx);
	/**
	 * Exit a parse tree produced by {@link SysmlParserParser#usageCompletion}.
	 * @param ctx the parse tree
	 */
	void exitUsageCompletion(SysmlParserParser.UsageCompletionContext ctx);
	/**
	 * Enter a parse tree produced by {@link SysmlParserParser#usageBody}.
	 * @param ctx the parse tree
	 */
	void enterUsageBody(SysmlParserParser.UsageBodyContext ctx);
	/**
	 * Exit a parse tree produced by {@link SysmlParserParser#usageBody}.
	 * @param ctx the parse tree
	 */
	void exitUsageBody(SysmlParserParser.UsageBodyContext ctx);
	/**
	 * Enter a parse tree produced by {@link SysmlParserParser#valuePart}.
	 * @param ctx the parse tree
	 */
	void enterValuePart(SysmlParserParser.ValuePartContext ctx);
	/**
	 * Exit a parse tree produced by {@link SysmlParserParser#valuePart}.
	 * @param ctx the parse tree
	 */
	void exitValuePart(SysmlParserParser.ValuePartContext ctx);
	/**
	 * Enter a parse tree produced by {@link SysmlParserParser#featureValue}.
	 * @param ctx the parse tree
	 */
	void enterFeatureValue(SysmlParserParser.FeatureValueContext ctx);
	/**
	 * Exit a parse tree produced by {@link SysmlParserParser#featureValue}.
	 * @param ctx the parse tree
	 */
	void exitFeatureValue(SysmlParserParser.FeatureValueContext ctx);
	/**
	 * Enter a parse tree produced by {@link SysmlParserParser#portDefKeyword}.
	 * @param ctx the parse tree
	 */
	void enterPortDefKeyword(SysmlParserParser.PortDefKeywordContext ctx);
	/**
	 * Exit a parse tree produced by {@link SysmlParserParser#portDefKeyword}.
	 * @param ctx the parse tree
	 */
	void exitPortDefKeyword(SysmlParserParser.PortDefKeywordContext ctx);
	/**
	 * Enter a parse tree produced by {@link SysmlParserParser#portDefinition}.
	 * @param ctx the parse tree
	 */
	void enterPortDefinition(SysmlParserParser.PortDefinitionContext ctx);
	/**
	 * Exit a parse tree produced by {@link SysmlParserParser#portDefinition}.
	 * @param ctx the parse tree
	 */
	void exitPortDefinition(SysmlParserParser.PortDefinitionContext ctx);
	/**
	 * Enter a parse tree produced by {@link SysmlParserParser#conjugatedPortDefinitionMember}.
	 * @param ctx the parse tree
	 */
	void enterConjugatedPortDefinitionMember(SysmlParserParser.ConjugatedPortDefinitionMemberContext ctx);
	/**
	 * Exit a parse tree produced by {@link SysmlParserParser#conjugatedPortDefinitionMember}.
	 * @param ctx the parse tree
	 */
	void exitConjugatedPortDefinitionMember(SysmlParserParser.ConjugatedPortDefinitionMemberContext ctx);
	/**
	 * Enter a parse tree produced by {@link SysmlParserParser#conjugatedPortDefinition}.
	 * @param ctx the parse tree
	 */
	void enterConjugatedPortDefinition(SysmlParserParser.ConjugatedPortDefinitionContext ctx);
	/**
	 * Exit a parse tree produced by {@link SysmlParserParser#conjugatedPortDefinition}.
	 * @param ctx the parse tree
	 */
	void exitConjugatedPortDefinition(SysmlParserParser.ConjugatedPortDefinitionContext ctx);
	/**
	 * Enter a parse tree produced by {@link SysmlParserParser#portConjugation}.
	 * @param ctx the parse tree
	 */
	void enterPortConjugation(SysmlParserParser.PortConjugationContext ctx);
	/**
	 * Exit a parse tree produced by {@link SysmlParserParser#portConjugation}.
	 * @param ctx the parse tree
	 */
	void exitPortConjugation(SysmlParserParser.PortConjugationContext ctx);
	/**
	 * Enter a parse tree produced by {@link SysmlParserParser#conjugatedPortTyping}.
	 * @param ctx the parse tree
	 */
	void enterConjugatedPortTyping(SysmlParserParser.ConjugatedPortTypingContext ctx);
	/**
	 * Exit a parse tree produced by {@link SysmlParserParser#conjugatedPortTyping}.
	 * @param ctx the parse tree
	 */
	void exitConjugatedPortTyping(SysmlParserParser.ConjugatedPortTypingContext ctx);
	/**
	 * Enter a parse tree produced by {@link SysmlParserParser#conjugatedQualifiedName}.
	 * @param ctx the parse tree
	 */
	void enterConjugatedQualifiedName(SysmlParserParser.ConjugatedQualifiedNameContext ctx);
	/**
	 * Exit a parse tree produced by {@link SysmlParserParser#conjugatedQualifiedName}.
	 * @param ctx the parse tree
	 */
	void exitConjugatedQualifiedName(SysmlParserParser.ConjugatedQualifiedNameContext ctx);
	/**
	 * Enter a parse tree produced by {@link SysmlParserParser#portUsageKeyword}.
	 * @param ctx the parse tree
	 */
	void enterPortUsageKeyword(SysmlParserParser.PortUsageKeywordContext ctx);
	/**
	 * Exit a parse tree produced by {@link SysmlParserParser#portUsageKeyword}.
	 * @param ctx the parse tree
	 */
	void exitPortUsageKeyword(SysmlParserParser.PortUsageKeywordContext ctx);
	/**
	 * Enter a parse tree produced by {@link SysmlParserParser#portUsage}.
	 * @param ctx the parse tree
	 */
	void enterPortUsage(SysmlParserParser.PortUsageContext ctx);
	/**
	 * Exit a parse tree produced by {@link SysmlParserParser#portUsage}.
	 * @param ctx the parse tree
	 */
	void exitPortUsage(SysmlParserParser.PortUsageContext ctx);
	/**
	 * Enter a parse tree produced by {@link SysmlParserParser#nonOccurrenceUsageElement}.
	 * @param ctx the parse tree
	 */
	void enterNonOccurrenceUsageElement(SysmlParserParser.NonOccurrenceUsageElementContext ctx);
	/**
	 * Exit a parse tree produced by {@link SysmlParserParser#nonOccurrenceUsageElement}.
	 * @param ctx the parse tree
	 */
	void exitNonOccurrenceUsageElement(SysmlParserParser.NonOccurrenceUsageElementContext ctx);
	/**
	 * Enter a parse tree produced by {@link SysmlParserParser#occurrenceUsageElement}.
	 * @param ctx the parse tree
	 */
	void enterOccurrenceUsageElement(SysmlParserParser.OccurrenceUsageElementContext ctx);
	/**
	 * Exit a parse tree produced by {@link SysmlParserParser#occurrenceUsageElement}.
	 * @param ctx the parse tree
	 */
	void exitOccurrenceUsageElement(SysmlParserParser.OccurrenceUsageElementContext ctx);
	/**
	 * Enter a parse tree produced by {@link SysmlParserParser#structureUsageElement}.
	 * @param ctx the parse tree
	 */
	void enterStructureUsageElement(SysmlParserParser.StructureUsageElementContext ctx);
	/**
	 * Exit a parse tree produced by {@link SysmlParserParser#structureUsageElement}.
	 * @param ctx the parse tree
	 */
	void exitStructureUsageElement(SysmlParserParser.StructureUsageElementContext ctx);
	/**
	 * Enter a parse tree produced by {@link SysmlParserParser#enumerationDefKeyword}.
	 * @param ctx the parse tree
	 */
	void enterEnumerationDefKeyword(SysmlParserParser.EnumerationDefKeywordContext ctx);
	/**
	 * Exit a parse tree produced by {@link SysmlParserParser#enumerationDefKeyword}.
	 * @param ctx the parse tree
	 */
	void exitEnumerationDefKeyword(SysmlParserParser.EnumerationDefKeywordContext ctx);
	/**
	 * Enter a parse tree produced by {@link SysmlParserParser#enumerationUsageKeyword}.
	 * @param ctx the parse tree
	 */
	void enterEnumerationUsageKeyword(SysmlParserParser.EnumerationUsageKeywordContext ctx);
	/**
	 * Exit a parse tree produced by {@link SysmlParserParser#enumerationUsageKeyword}.
	 * @param ctx the parse tree
	 */
	void exitEnumerationUsageKeyword(SysmlParserParser.EnumerationUsageKeywordContext ctx);
	/**
	 * Enter a parse tree produced by {@link SysmlParserParser#enumerationDefinition}.
	 * @param ctx the parse tree
	 */
	void enterEnumerationDefinition(SysmlParserParser.EnumerationDefinitionContext ctx);
	/**
	 * Exit a parse tree produced by {@link SysmlParserParser#enumerationDefinition}.
	 * @param ctx the parse tree
	 */
	void exitEnumerationDefinition(SysmlParserParser.EnumerationDefinitionContext ctx);
	/**
	 * Enter a parse tree produced by {@link SysmlParserParser#enumerationBody}.
	 * @param ctx the parse tree
	 */
	void enterEnumerationBody(SysmlParserParser.EnumerationBodyContext ctx);
	/**
	 * Exit a parse tree produced by {@link SysmlParserParser#enumerationBody}.
	 * @param ctx the parse tree
	 */
	void exitEnumerationBody(SysmlParserParser.EnumerationBodyContext ctx);
	/**
	 * Enter a parse tree produced by {@link SysmlParserParser#enumerationUsageMember}.
	 * @param ctx the parse tree
	 */
	void enterEnumerationUsageMember(SysmlParserParser.EnumerationUsageMemberContext ctx);
	/**
	 * Exit a parse tree produced by {@link SysmlParserParser#enumerationUsageMember}.
	 * @param ctx the parse tree
	 */
	void exitEnumerationUsageMember(SysmlParserParser.EnumerationUsageMemberContext ctx);
	/**
	 * Enter a parse tree produced by {@link SysmlParserParser#enumeratedValue}.
	 * @param ctx the parse tree
	 */
	void enterEnumeratedValue(SysmlParserParser.EnumeratedValueContext ctx);
	/**
	 * Exit a parse tree produced by {@link SysmlParserParser#enumeratedValue}.
	 * @param ctx the parse tree
	 */
	void exitEnumeratedValue(SysmlParserParser.EnumeratedValueContext ctx);
	/**
	 * Enter a parse tree produced by {@link SysmlParserParser#enumerationUsage}.
	 * @param ctx the parse tree
	 */
	void enterEnumerationUsage(SysmlParserParser.EnumerationUsageContext ctx);
	/**
	 * Exit a parse tree produced by {@link SysmlParserParser#enumerationUsage}.
	 * @param ctx the parse tree
	 */
	void exitEnumerationUsage(SysmlParserParser.EnumerationUsageContext ctx);
	/**
	 * Enter a parse tree produced by {@link SysmlParserParser#occurrenceDefinitionPrefix}.
	 * @param ctx the parse tree
	 */
	void enterOccurrenceDefinitionPrefix(SysmlParserParser.OccurrenceDefinitionPrefixContext ctx);
	/**
	 * Exit a parse tree produced by {@link SysmlParserParser#occurrenceDefinitionPrefix}.
	 * @param ctx the parse tree
	 */
	void exitOccurrenceDefinitionPrefix(SysmlParserParser.OccurrenceDefinitionPrefixContext ctx);
	/**
	 * Enter a parse tree produced by {@link SysmlParserParser#occurrenceUsagePrefix}.
	 * @param ctx the parse tree
	 */
	void enterOccurrenceUsagePrefix(SysmlParserParser.OccurrenceUsagePrefixContext ctx);
	/**
	 * Exit a parse tree produced by {@link SysmlParserParser#occurrenceUsagePrefix}.
	 * @param ctx the parse tree
	 */
	void exitOccurrenceUsagePrefix(SysmlParserParser.OccurrenceUsagePrefixContext ctx);
	/**
	 * Enter a parse tree produced by {@link SysmlParserParser#featureDeclaration}.
	 * @param ctx the parse tree
	 */
	void enterFeatureDeclaration(SysmlParserParser.FeatureDeclarationContext ctx);
	/**
	 * Exit a parse tree produced by {@link SysmlParserParser#featureDeclaration}.
	 * @param ctx the parse tree
	 */
	void exitFeatureDeclaration(SysmlParserParser.FeatureDeclarationContext ctx);
	/**
	 * Enter a parse tree produced by {@link SysmlParserParser#memberPrefix}.
	 * @param ctx the parse tree
	 */
	void enterMemberPrefix(SysmlParserParser.MemberPrefixContext ctx);
	/**
	 * Exit a parse tree produced by {@link SysmlParserParser#memberPrefix}.
	 * @param ctx the parse tree
	 */
	void exitMemberPrefix(SysmlParserParser.MemberPrefixContext ctx);
	/**
	 * Enter a parse tree produced by {@link SysmlParserParser#visibilityIndicator}.
	 * @param ctx the parse tree
	 */
	void enterVisibilityIndicator(SysmlParserParser.VisibilityIndicatorContext ctx);
	/**
	 * Exit a parse tree produced by {@link SysmlParserParser#visibilityIndicator}.
	 * @param ctx the parse tree
	 */
	void exitVisibilityIndicator(SysmlParserParser.VisibilityIndicatorContext ctx);
	/**
	 * Enter a parse tree produced by {@link SysmlParserParser#identification}.
	 * @param ctx the parse tree
	 */
	void enterIdentification(SysmlParserParser.IdentificationContext ctx);
	/**
	 * Exit a parse tree produced by {@link SysmlParserParser#identification}.
	 * @param ctx the parse tree
	 */
	void exitIdentification(SysmlParserParser.IdentificationContext ctx);
	/**
	 * Enter a parse tree produced by {@link SysmlParserParser#name}.
	 * @param ctx the parse tree
	 */
	void enterName(SysmlParserParser.NameContext ctx);
	/**
	 * Exit a parse tree produced by {@link SysmlParserParser#name}.
	 * @param ctx the parse tree
	 */
	void exitName(SysmlParserParser.NameContext ctx);
	/**
	 * Enter a parse tree produced by {@link SysmlParserParser#relationshipBody}.
	 * @param ctx the parse tree
	 */
	void enterRelationshipBody(SysmlParserParser.RelationshipBodyContext ctx);
	/**
	 * Exit a parse tree produced by {@link SysmlParserParser#relationshipBody}.
	 * @param ctx the parse tree
	 */
	void exitRelationshipBody(SysmlParserParser.RelationshipBodyContext ctx);
	/**
	 * Enter a parse tree produced by {@link SysmlParserParser#qualifiedName}.
	 * @param ctx the parse tree
	 */
	void enterQualifiedName(SysmlParserParser.QualifiedNameContext ctx);
	/**
	 * Exit a parse tree produced by {@link SysmlParserParser#qualifiedName}.
	 * @param ctx the parse tree
	 */
	void exitQualifiedName(SysmlParserParser.QualifiedNameContext ctx);
	/**
	 * Enter a parse tree produced by {@link SysmlParserParser#qualification}.
	 * @param ctx the parse tree
	 */
	void enterQualification(SysmlParserParser.QualificationContext ctx);
	/**
	 * Exit a parse tree produced by {@link SysmlParserParser#qualification}.
	 * @param ctx the parse tree
	 */
	void exitQualification(SysmlParserParser.QualificationContext ctx);
	/**
	 * Enter a parse tree produced by {@link SysmlParserParser#ownedExpression}.
	 * @param ctx the parse tree
	 */
	void enterOwnedExpression(SysmlParserParser.OwnedExpressionContext ctx);
	/**
	 * Exit a parse tree produced by {@link SysmlParserParser#ownedExpression}.
	 * @param ctx the parse tree
	 */
	void exitOwnedExpression(SysmlParserParser.OwnedExpressionContext ctx);
}