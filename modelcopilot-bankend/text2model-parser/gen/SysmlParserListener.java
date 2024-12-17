// Generated from D:/Code/WSE-ModelCopilot/modelcopilot-bankend/text2model-parser/src/main/antlr4/org/wse/modelcopilot/text2modelparser/SysmlParser.g4 by ANTLR 4.13.1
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
}