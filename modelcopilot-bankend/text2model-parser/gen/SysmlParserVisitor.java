// Generated from D:/Code/WSE-ModelCopilot/modelcopilot-bankend/text2model-parser/src/main/antlr4/org/wse/modelcopilot/text2modelparser/SysmlParser.g4 by ANTLR 4.13.1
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
}