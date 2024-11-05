// Generated from D:/Code/WSE-ModelCopilot/modelcopilot-bankend/text2model-parser/src/main/antlr4/org/wse/modelcopilot/text2modelparser/SysmlParser.g4 by ANTLR 4.13.1
import org.antlr.v4.runtime.atn.*;
import org.antlr.v4.runtime.dfa.DFA;
import org.antlr.v4.runtime.*;
import org.antlr.v4.runtime.misc.*;
import org.antlr.v4.runtime.tree.*;
import java.util.List;
import java.util.Iterator;
import java.util.ArrayList;

@SuppressWarnings({"all", "warnings", "unchecked", "unused", "cast", "CheckReturnValue"})
public class SysmlParserParser extends Parser {
	static { RuntimeMetaData.checkVersion("4.13.1", RuntimeMetaData.VERSION); }

	protected static final DFA[] _decisionToDFA;
	protected static final PredictionContextCache _sharedContextCache =
		new PredictionContextCache();
	public static final int
		T__0=1, PUBLIC=2, PRIVATE=3, PROTECTED=4, PACKAGE=5, UNRESTRICTED_NAME=6, 
		ID=7, SEMI=8, GT=9, LT=10, WS=11;
	public static final int
		RULE_root = 0, RULE_rootNamespace = 1, RULE_packageBodyElement = 2, RULE_packageMember = 3, 
		RULE_package = 4, RULE_packageDeclaration = 5, RULE_packageBody = 6, RULE_definitionElement = 7, 
		RULE_usageElement = 8, RULE_memberPrefix = 9, RULE_visibilityIndicator = 10, 
		RULE_identification = 11, RULE_name = 12;
	private static String[] makeRuleNames() {
		return new String[] {
			"root", "rootNamespace", "packageBodyElement", "packageMember", "package", 
			"packageDeclaration", "packageBody", "definitionElement", "usageElement", 
			"memberPrefix", "visibilityIndicator", "identification", "name"
		};
	}
	public static final String[] ruleNames = makeRuleNames();

	private static String[] makeLiteralNames() {
		return new String[] {
			null, "'usage'", "'public'", "'private'", "'protected'", "'package'", 
			null, null, "';'", "'>'", "'<'"
		};
	}
	private static final String[] _LITERAL_NAMES = makeLiteralNames();
	private static String[] makeSymbolicNames() {
		return new String[] {
			null, null, "PUBLIC", "PRIVATE", "PROTECTED", "PACKAGE", "UNRESTRICTED_NAME", 
			"ID", "SEMI", "GT", "LT", "WS"
		};
	}
	private static final String[] _SYMBOLIC_NAMES = makeSymbolicNames();
	public static final Vocabulary VOCABULARY = new VocabularyImpl(_LITERAL_NAMES, _SYMBOLIC_NAMES);

	/**
	 * @deprecated Use {@link #VOCABULARY} instead.
	 */
	@Deprecated
	public static final String[] tokenNames;
	static {
		tokenNames = new String[_SYMBOLIC_NAMES.length];
		for (int i = 0; i < tokenNames.length; i++) {
			tokenNames[i] = VOCABULARY.getLiteralName(i);
			if (tokenNames[i] == null) {
				tokenNames[i] = VOCABULARY.getSymbolicName(i);
			}

			if (tokenNames[i] == null) {
				tokenNames[i] = "<INVALID>";
			}
		}
	}

	@Override
	@Deprecated
	public String[] getTokenNames() {
		return tokenNames;
	}

	@Override

	public Vocabulary getVocabulary() {
		return VOCABULARY;
	}

	@Override
	public String getGrammarFileName() { return "SysmlParser.g4"; }

	@Override
	public String[] getRuleNames() { return ruleNames; }

	@Override
	public String getSerializedATN() { return _serializedATN; }

	@Override
	public ATN getATN() { return _ATN; }

	public SysmlParserParser(TokenStream input) {
		super(input);
		_interp = new ParserATNSimulator(this,_ATN,_decisionToDFA,_sharedContextCache);
	}

	@SuppressWarnings("CheckReturnValue")
	public static class RootContext extends ParserRuleContext {
		public RootNamespaceContext rootNamespace() {
			return getRuleContext(RootNamespaceContext.class,0);
		}
		public RootContext(ParserRuleContext parent, int invokingState) {
			super(parent, invokingState);
		}
		@Override public int getRuleIndex() { return RULE_root; }
		@Override
		public void enterRule(ParseTreeListener listener) {
			if ( listener instanceof SysmlParserListener ) ((SysmlParserListener)listener).enterRoot(this);
		}
		@Override
		public void exitRule(ParseTreeListener listener) {
			if ( listener instanceof SysmlParserListener ) ((SysmlParserListener)listener).exitRoot(this);
		}
		@Override
		public <T> T accept(ParseTreeVisitor<? extends T> visitor) {
			if ( visitor instanceof SysmlParserVisitor ) return ((SysmlParserVisitor<? extends T>)visitor).visitRoot(this);
			else return visitor.visitChildren(this);
		}
	}

	public final RootContext root() throws RecognitionException {
		RootContext _localctx = new RootContext(_ctx, getState());
		enterRule(_localctx, 0, RULE_root);
		try {
			enterOuterAlt(_localctx, 1);
			{
			setState(26);
			rootNamespace();
			}
		}
		catch (RecognitionException re) {
			_localctx.exception = re;
			_errHandler.reportError(this, re);
			_errHandler.recover(this, re);
		}
		finally {
			exitRule();
		}
		return _localctx;
	}

	@SuppressWarnings("CheckReturnValue")
	public static class RootNamespaceContext extends ParserRuleContext {
		public List<PackageBodyElementContext> packageBodyElement() {
			return getRuleContexts(PackageBodyElementContext.class);
		}
		public PackageBodyElementContext packageBodyElement(int i) {
			return getRuleContext(PackageBodyElementContext.class,i);
		}
		public RootNamespaceContext(ParserRuleContext parent, int invokingState) {
			super(parent, invokingState);
		}
		@Override public int getRuleIndex() { return RULE_rootNamespace; }
		@Override
		public void enterRule(ParseTreeListener listener) {
			if ( listener instanceof SysmlParserListener ) ((SysmlParserListener)listener).enterRootNamespace(this);
		}
		@Override
		public void exitRule(ParseTreeListener listener) {
			if ( listener instanceof SysmlParserListener ) ((SysmlParserListener)listener).exitRootNamespace(this);
		}
		@Override
		public <T> T accept(ParseTreeVisitor<? extends T> visitor) {
			if ( visitor instanceof SysmlParserVisitor ) return ((SysmlParserVisitor<? extends T>)visitor).visitRootNamespace(this);
			else return visitor.visitChildren(this);
		}
	}

	public final RootNamespaceContext rootNamespace() throws RecognitionException {
		RootNamespaceContext _localctx = new RootNamespaceContext(_ctx, getState());
		enterRule(_localctx, 2, RULE_rootNamespace);
		int _la;
		try {
			enterOuterAlt(_localctx, 1);
			{
			setState(31);
			_errHandler.sync(this);
			_la = _input.LA(1);
			while ((((_la) & ~0x3f) == 0 && ((1L << _la) & 62L) != 0)) {
				{
				{
				setState(28);
				packageBodyElement();
				}
				}
				setState(33);
				_errHandler.sync(this);
				_la = _input.LA(1);
			}
			}
		}
		catch (RecognitionException re) {
			_localctx.exception = re;
			_errHandler.reportError(this, re);
			_errHandler.recover(this, re);
		}
		finally {
			exitRule();
		}
		return _localctx;
	}

	@SuppressWarnings("CheckReturnValue")
	public static class PackageBodyElementContext extends ParserRuleContext {
		public PackageMemberContext packageMember() {
			return getRuleContext(PackageMemberContext.class,0);
		}
		public PackageBodyElementContext(ParserRuleContext parent, int invokingState) {
			super(parent, invokingState);
		}
		@Override public int getRuleIndex() { return RULE_packageBodyElement; }
		@Override
		public void enterRule(ParseTreeListener listener) {
			if ( listener instanceof SysmlParserListener ) ((SysmlParserListener)listener).enterPackageBodyElement(this);
		}
		@Override
		public void exitRule(ParseTreeListener listener) {
			if ( listener instanceof SysmlParserListener ) ((SysmlParserListener)listener).exitPackageBodyElement(this);
		}
		@Override
		public <T> T accept(ParseTreeVisitor<? extends T> visitor) {
			if ( visitor instanceof SysmlParserVisitor ) return ((SysmlParserVisitor<? extends T>)visitor).visitPackageBodyElement(this);
			else return visitor.visitChildren(this);
		}
	}

	public final PackageBodyElementContext packageBodyElement() throws RecognitionException {
		PackageBodyElementContext _localctx = new PackageBodyElementContext(_ctx, getState());
		enterRule(_localctx, 4, RULE_packageBodyElement);
		try {
			enterOuterAlt(_localctx, 1);
			{
			setState(34);
			packageMember();
			}
		}
		catch (RecognitionException re) {
			_localctx.exception = re;
			_errHandler.reportError(this, re);
			_errHandler.recover(this, re);
		}
		finally {
			exitRule();
		}
		return _localctx;
	}

	@SuppressWarnings("CheckReturnValue")
	public static class PackageMemberContext extends ParserRuleContext {
		public MemberPrefixContext memberPrefix() {
			return getRuleContext(MemberPrefixContext.class,0);
		}
		public List<DefinitionElementContext> definitionElement() {
			return getRuleContexts(DefinitionElementContext.class);
		}
		public DefinitionElementContext definitionElement(int i) {
			return getRuleContext(DefinitionElementContext.class,i);
		}
		public List<UsageElementContext> usageElement() {
			return getRuleContexts(UsageElementContext.class);
		}
		public UsageElementContext usageElement(int i) {
			return getRuleContext(UsageElementContext.class,i);
		}
		public PackageMemberContext(ParserRuleContext parent, int invokingState) {
			super(parent, invokingState);
		}
		@Override public int getRuleIndex() { return RULE_packageMember; }
		@Override
		public void enterRule(ParseTreeListener listener) {
			if ( listener instanceof SysmlParserListener ) ((SysmlParserListener)listener).enterPackageMember(this);
		}
		@Override
		public void exitRule(ParseTreeListener listener) {
			if ( listener instanceof SysmlParserListener ) ((SysmlParserListener)listener).exitPackageMember(this);
		}
		@Override
		public <T> T accept(ParseTreeVisitor<? extends T> visitor) {
			if ( visitor instanceof SysmlParserVisitor ) return ((SysmlParserVisitor<? extends T>)visitor).visitPackageMember(this);
			else return visitor.visitChildren(this);
		}
	}

	public final PackageMemberContext packageMember() throws RecognitionException {
		PackageMemberContext _localctx = new PackageMemberContext(_ctx, getState());
		enterRule(_localctx, 6, RULE_packageMember);
		try {
			int _alt;
			enterOuterAlt(_localctx, 1);
			{
			setState(36);
			memberPrefix();
			setState(39); 
			_errHandler.sync(this);
			_alt = 1;
			do {
				switch (_alt) {
				case 1:
					{
					setState(39);
					_errHandler.sync(this);
					switch (_input.LA(1)) {
					case PACKAGE:
						{
						setState(37);
						definitionElement();
						}
						break;
					case T__0:
						{
						setState(38);
						usageElement();
						}
						break;
					default:
						throw new NoViableAltException(this);
					}
					}
					break;
				default:
					throw new NoViableAltException(this);
				}
				setState(41); 
				_errHandler.sync(this);
				_alt = getInterpreter().adaptivePredict(_input,2,_ctx);
			} while ( _alt!=2 && _alt!=org.antlr.v4.runtime.atn.ATN.INVALID_ALT_NUMBER );
			}
		}
		catch (RecognitionException re) {
			_localctx.exception = re;
			_errHandler.reportError(this, re);
			_errHandler.recover(this, re);
		}
		finally {
			exitRule();
		}
		return _localctx;
	}

	@SuppressWarnings("CheckReturnValue")
	public static class PackageContext extends ParserRuleContext {
		public PackageDeclarationContext packageDeclaration() {
			return getRuleContext(PackageDeclarationContext.class,0);
		}
		public PackageBodyContext packageBody() {
			return getRuleContext(PackageBodyContext.class,0);
		}
		public PackageContext(ParserRuleContext parent, int invokingState) {
			super(parent, invokingState);
		}
		@Override public int getRuleIndex() { return RULE_package; }
		@Override
		public void enterRule(ParseTreeListener listener) {
			if ( listener instanceof SysmlParserListener ) ((SysmlParserListener)listener).enterPackage(this);
		}
		@Override
		public void exitRule(ParseTreeListener listener) {
			if ( listener instanceof SysmlParserListener ) ((SysmlParserListener)listener).exitPackage(this);
		}
		@Override
		public <T> T accept(ParseTreeVisitor<? extends T> visitor) {
			if ( visitor instanceof SysmlParserVisitor ) return ((SysmlParserVisitor<? extends T>)visitor).visitPackage(this);
			else return visitor.visitChildren(this);
		}
	}

	public final PackageContext package_() throws RecognitionException {
		PackageContext _localctx = new PackageContext(_ctx, getState());
		enterRule(_localctx, 8, RULE_package);
		try {
			enterOuterAlt(_localctx, 1);
			{
			setState(43);
			packageDeclaration();
			setState(44);
			packageBody();
			}
		}
		catch (RecognitionException re) {
			_localctx.exception = re;
			_errHandler.reportError(this, re);
			_errHandler.recover(this, re);
		}
		finally {
			exitRule();
		}
		return _localctx;
	}

	@SuppressWarnings("CheckReturnValue")
	public static class PackageDeclarationContext extends ParserRuleContext {
		public TerminalNode PACKAGE() { return getToken(SysmlParserParser.PACKAGE, 0); }
		public IdentificationContext identification() {
			return getRuleContext(IdentificationContext.class,0);
		}
		public PackageDeclarationContext(ParserRuleContext parent, int invokingState) {
			super(parent, invokingState);
		}
		@Override public int getRuleIndex() { return RULE_packageDeclaration; }
		@Override
		public void enterRule(ParseTreeListener listener) {
			if ( listener instanceof SysmlParserListener ) ((SysmlParserListener)listener).enterPackageDeclaration(this);
		}
		@Override
		public void exitRule(ParseTreeListener listener) {
			if ( listener instanceof SysmlParserListener ) ((SysmlParserListener)listener).exitPackageDeclaration(this);
		}
		@Override
		public <T> T accept(ParseTreeVisitor<? extends T> visitor) {
			if ( visitor instanceof SysmlParserVisitor ) return ((SysmlParserVisitor<? extends T>)visitor).visitPackageDeclaration(this);
			else return visitor.visitChildren(this);
		}
	}

	public final PackageDeclarationContext packageDeclaration() throws RecognitionException {
		PackageDeclarationContext _localctx = new PackageDeclarationContext(_ctx, getState());
		enterRule(_localctx, 10, RULE_packageDeclaration);
		int _la;
		try {
			enterOuterAlt(_localctx, 1);
			{
			setState(46);
			match(PACKAGE);
			setState(48);
			_errHandler.sync(this);
			_la = _input.LA(1);
			if ((((_la) & ~0x3f) == 0 && ((1L << _la) & 1216L) != 0)) {
				{
				setState(47);
				identification();
				}
			}

			}
		}
		catch (RecognitionException re) {
			_localctx.exception = re;
			_errHandler.reportError(this, re);
			_errHandler.recover(this, re);
		}
		finally {
			exitRule();
		}
		return _localctx;
	}

	@SuppressWarnings("CheckReturnValue")
	public static class PackageBodyContext extends ParserRuleContext {
		public TerminalNode SEMI() { return getToken(SysmlParserParser.SEMI, 0); }
		public PackageBodyContext(ParserRuleContext parent, int invokingState) {
			super(parent, invokingState);
		}
		@Override public int getRuleIndex() { return RULE_packageBody; }
		@Override
		public void enterRule(ParseTreeListener listener) {
			if ( listener instanceof SysmlParserListener ) ((SysmlParserListener)listener).enterPackageBody(this);
		}
		@Override
		public void exitRule(ParseTreeListener listener) {
			if ( listener instanceof SysmlParserListener ) ((SysmlParserListener)listener).exitPackageBody(this);
		}
		@Override
		public <T> T accept(ParseTreeVisitor<? extends T> visitor) {
			if ( visitor instanceof SysmlParserVisitor ) return ((SysmlParserVisitor<? extends T>)visitor).visitPackageBody(this);
			else return visitor.visitChildren(this);
		}
	}

	public final PackageBodyContext packageBody() throws RecognitionException {
		PackageBodyContext _localctx = new PackageBodyContext(_ctx, getState());
		enterRule(_localctx, 12, RULE_packageBody);
		try {
			enterOuterAlt(_localctx, 1);
			{
			setState(50);
			match(SEMI);
			}
		}
		catch (RecognitionException re) {
			_localctx.exception = re;
			_errHandler.reportError(this, re);
			_errHandler.recover(this, re);
		}
		finally {
			exitRule();
		}
		return _localctx;
	}

	@SuppressWarnings("CheckReturnValue")
	public static class DefinitionElementContext extends ParserRuleContext {
		public PackageContext package_() {
			return getRuleContext(PackageContext.class,0);
		}
		public DefinitionElementContext(ParserRuleContext parent, int invokingState) {
			super(parent, invokingState);
		}
		@Override public int getRuleIndex() { return RULE_definitionElement; }
		@Override
		public void enterRule(ParseTreeListener listener) {
			if ( listener instanceof SysmlParserListener ) ((SysmlParserListener)listener).enterDefinitionElement(this);
		}
		@Override
		public void exitRule(ParseTreeListener listener) {
			if ( listener instanceof SysmlParserListener ) ((SysmlParserListener)listener).exitDefinitionElement(this);
		}
		@Override
		public <T> T accept(ParseTreeVisitor<? extends T> visitor) {
			if ( visitor instanceof SysmlParserVisitor ) return ((SysmlParserVisitor<? extends T>)visitor).visitDefinitionElement(this);
			else return visitor.visitChildren(this);
		}
	}

	public final DefinitionElementContext definitionElement() throws RecognitionException {
		DefinitionElementContext _localctx = new DefinitionElementContext(_ctx, getState());
		enterRule(_localctx, 14, RULE_definitionElement);
		try {
			enterOuterAlt(_localctx, 1);
			{
			setState(52);
			package_();
			}
		}
		catch (RecognitionException re) {
			_localctx.exception = re;
			_errHandler.reportError(this, re);
			_errHandler.recover(this, re);
		}
		finally {
			exitRule();
		}
		return _localctx;
	}

	@SuppressWarnings("CheckReturnValue")
	public static class UsageElementContext extends ParserRuleContext {
		public UsageElementContext(ParserRuleContext parent, int invokingState) {
			super(parent, invokingState);
		}
		@Override public int getRuleIndex() { return RULE_usageElement; }
		@Override
		public void enterRule(ParseTreeListener listener) {
			if ( listener instanceof SysmlParserListener ) ((SysmlParserListener)listener).enterUsageElement(this);
		}
		@Override
		public void exitRule(ParseTreeListener listener) {
			if ( listener instanceof SysmlParserListener ) ((SysmlParserListener)listener).exitUsageElement(this);
		}
		@Override
		public <T> T accept(ParseTreeVisitor<? extends T> visitor) {
			if ( visitor instanceof SysmlParserVisitor ) return ((SysmlParserVisitor<? extends T>)visitor).visitUsageElement(this);
			else return visitor.visitChildren(this);
		}
	}

	public final UsageElementContext usageElement() throws RecognitionException {
		UsageElementContext _localctx = new UsageElementContext(_ctx, getState());
		enterRule(_localctx, 16, RULE_usageElement);
		try {
			enterOuterAlt(_localctx, 1);
			{
			setState(54);
			match(T__0);
			}
		}
		catch (RecognitionException re) {
			_localctx.exception = re;
			_errHandler.reportError(this, re);
			_errHandler.recover(this, re);
		}
		finally {
			exitRule();
		}
		return _localctx;
	}

	@SuppressWarnings("CheckReturnValue")
	public static class MemberPrefixContext extends ParserRuleContext {
		public VisibilityIndicatorContext visibilityIndicator() {
			return getRuleContext(VisibilityIndicatorContext.class,0);
		}
		public MemberPrefixContext(ParserRuleContext parent, int invokingState) {
			super(parent, invokingState);
		}
		@Override public int getRuleIndex() { return RULE_memberPrefix; }
		@Override
		public void enterRule(ParseTreeListener listener) {
			if ( listener instanceof SysmlParserListener ) ((SysmlParserListener)listener).enterMemberPrefix(this);
		}
		@Override
		public void exitRule(ParseTreeListener listener) {
			if ( listener instanceof SysmlParserListener ) ((SysmlParserListener)listener).exitMemberPrefix(this);
		}
		@Override
		public <T> T accept(ParseTreeVisitor<? extends T> visitor) {
			if ( visitor instanceof SysmlParserVisitor ) return ((SysmlParserVisitor<? extends T>)visitor).visitMemberPrefix(this);
			else return visitor.visitChildren(this);
		}
	}

	public final MemberPrefixContext memberPrefix() throws RecognitionException {
		MemberPrefixContext _localctx = new MemberPrefixContext(_ctx, getState());
		enterRule(_localctx, 18, RULE_memberPrefix);
		int _la;
		try {
			enterOuterAlt(_localctx, 1);
			{
			setState(57);
			_errHandler.sync(this);
			_la = _input.LA(1);
			if ((((_la) & ~0x3f) == 0 && ((1L << _la) & 28L) != 0)) {
				{
				setState(56);
				visibilityIndicator();
				}
			}

			}
		}
		catch (RecognitionException re) {
			_localctx.exception = re;
			_errHandler.reportError(this, re);
			_errHandler.recover(this, re);
		}
		finally {
			exitRule();
		}
		return _localctx;
	}

	@SuppressWarnings("CheckReturnValue")
	public static class VisibilityIndicatorContext extends ParserRuleContext {
		public TerminalNode PUBLIC() { return getToken(SysmlParserParser.PUBLIC, 0); }
		public TerminalNode PRIVATE() { return getToken(SysmlParserParser.PRIVATE, 0); }
		public TerminalNode PROTECTED() { return getToken(SysmlParserParser.PROTECTED, 0); }
		public VisibilityIndicatorContext(ParserRuleContext parent, int invokingState) {
			super(parent, invokingState);
		}
		@Override public int getRuleIndex() { return RULE_visibilityIndicator; }
		@Override
		public void enterRule(ParseTreeListener listener) {
			if ( listener instanceof SysmlParserListener ) ((SysmlParserListener)listener).enterVisibilityIndicator(this);
		}
		@Override
		public void exitRule(ParseTreeListener listener) {
			if ( listener instanceof SysmlParserListener ) ((SysmlParserListener)listener).exitVisibilityIndicator(this);
		}
		@Override
		public <T> T accept(ParseTreeVisitor<? extends T> visitor) {
			if ( visitor instanceof SysmlParserVisitor ) return ((SysmlParserVisitor<? extends T>)visitor).visitVisibilityIndicator(this);
			else return visitor.visitChildren(this);
		}
	}

	public final VisibilityIndicatorContext visibilityIndicator() throws RecognitionException {
		VisibilityIndicatorContext _localctx = new VisibilityIndicatorContext(_ctx, getState());
		enterRule(_localctx, 20, RULE_visibilityIndicator);
		int _la;
		try {
			enterOuterAlt(_localctx, 1);
			{
			setState(59);
			_la = _input.LA(1);
			if ( !((((_la) & ~0x3f) == 0 && ((1L << _la) & 28L) != 0)) ) {
			_errHandler.recoverInline(this);
			}
			else {
				if ( _input.LA(1)==Token.EOF ) matchedEOF = true;
				_errHandler.reportMatch(this);
				consume();
			}
			}
		}
		catch (RecognitionException re) {
			_localctx.exception = re;
			_errHandler.reportError(this, re);
			_errHandler.recover(this, re);
		}
		finally {
			exitRule();
		}
		return _localctx;
	}

	@SuppressWarnings("CheckReturnValue")
	public static class IdentificationContext extends ParserRuleContext {
		public NameContext declaredShortName;
		public NameContext declaredName;
		public TerminalNode LT() { return getToken(SysmlParserParser.LT, 0); }
		public TerminalNode GT() { return getToken(SysmlParserParser.GT, 0); }
		public List<NameContext> name() {
			return getRuleContexts(NameContext.class);
		}
		public NameContext name(int i) {
			return getRuleContext(NameContext.class,i);
		}
		public IdentificationContext(ParserRuleContext parent, int invokingState) {
			super(parent, invokingState);
		}
		@Override public int getRuleIndex() { return RULE_identification; }
		@Override
		public void enterRule(ParseTreeListener listener) {
			if ( listener instanceof SysmlParserListener ) ((SysmlParserListener)listener).enterIdentification(this);
		}
		@Override
		public void exitRule(ParseTreeListener listener) {
			if ( listener instanceof SysmlParserListener ) ((SysmlParserListener)listener).exitIdentification(this);
		}
		@Override
		public <T> T accept(ParseTreeVisitor<? extends T> visitor) {
			if ( visitor instanceof SysmlParserVisitor ) return ((SysmlParserVisitor<? extends T>)visitor).visitIdentification(this);
			else return visitor.visitChildren(this);
		}
	}

	public final IdentificationContext identification() throws RecognitionException {
		IdentificationContext _localctx = new IdentificationContext(_ctx, getState());
		enterRule(_localctx, 22, RULE_identification);
		int _la;
		try {
			setState(68);
			_errHandler.sync(this);
			switch (_input.LA(1)) {
			case LT:
				enterOuterAlt(_localctx, 1);
				{
				setState(61);
				match(LT);
				setState(62);
				((IdentificationContext)_localctx).declaredShortName = name();
				setState(63);
				match(GT);
				setState(65);
				_errHandler.sync(this);
				_la = _input.LA(1);
				if (_la==UNRESTRICTED_NAME || _la==ID) {
					{
					setState(64);
					((IdentificationContext)_localctx).declaredName = name();
					}
				}

				}
				break;
			case UNRESTRICTED_NAME:
			case ID:
				enterOuterAlt(_localctx, 2);
				{
				setState(67);
				((IdentificationContext)_localctx).declaredName = name();
				}
				break;
			default:
				throw new NoViableAltException(this);
			}
		}
		catch (RecognitionException re) {
			_localctx.exception = re;
			_errHandler.reportError(this, re);
			_errHandler.recover(this, re);
		}
		finally {
			exitRule();
		}
		return _localctx;
	}

	@SuppressWarnings("CheckReturnValue")
	public static class NameContext extends ParserRuleContext {
		public TerminalNode ID() { return getToken(SysmlParserParser.ID, 0); }
		public TerminalNode UNRESTRICTED_NAME() { return getToken(SysmlParserParser.UNRESTRICTED_NAME, 0); }
		public NameContext(ParserRuleContext parent, int invokingState) {
			super(parent, invokingState);
		}
		@Override public int getRuleIndex() { return RULE_name; }
		@Override
		public void enterRule(ParseTreeListener listener) {
			if ( listener instanceof SysmlParserListener ) ((SysmlParserListener)listener).enterName(this);
		}
		@Override
		public void exitRule(ParseTreeListener listener) {
			if ( listener instanceof SysmlParserListener ) ((SysmlParserListener)listener).exitName(this);
		}
		@Override
		public <T> T accept(ParseTreeVisitor<? extends T> visitor) {
			if ( visitor instanceof SysmlParserVisitor ) return ((SysmlParserVisitor<? extends T>)visitor).visitName(this);
			else return visitor.visitChildren(this);
		}
	}

	public final NameContext name() throws RecognitionException {
		NameContext _localctx = new NameContext(_ctx, getState());
		enterRule(_localctx, 24, RULE_name);
		int _la;
		try {
			enterOuterAlt(_localctx, 1);
			{
			setState(70);
			_la = _input.LA(1);
			if ( !(_la==UNRESTRICTED_NAME || _la==ID) ) {
			_errHandler.recoverInline(this);
			}
			else {
				if ( _input.LA(1)==Token.EOF ) matchedEOF = true;
				_errHandler.reportMatch(this);
				consume();
			}
			}
		}
		catch (RecognitionException re) {
			_localctx.exception = re;
			_errHandler.reportError(this, re);
			_errHandler.recover(this, re);
		}
		finally {
			exitRule();
		}
		return _localctx;
	}

	public static final String _serializedATN =
		"\u0004\u0001\u000bI\u0002\u0000\u0007\u0000\u0002\u0001\u0007\u0001\u0002"+
		"\u0002\u0007\u0002\u0002\u0003\u0007\u0003\u0002\u0004\u0007\u0004\u0002"+
		"\u0005\u0007\u0005\u0002\u0006\u0007\u0006\u0002\u0007\u0007\u0007\u0002"+
		"\b\u0007\b\u0002\t\u0007\t\u0002\n\u0007\n\u0002\u000b\u0007\u000b\u0002"+
		"\f\u0007\f\u0001\u0000\u0001\u0000\u0001\u0001\u0005\u0001\u001e\b\u0001"+
		"\n\u0001\f\u0001!\t\u0001\u0001\u0002\u0001\u0002\u0001\u0003\u0001\u0003"+
		"\u0001\u0003\u0004\u0003(\b\u0003\u000b\u0003\f\u0003)\u0001\u0004\u0001"+
		"\u0004\u0001\u0004\u0001\u0005\u0001\u0005\u0003\u00051\b\u0005\u0001"+
		"\u0006\u0001\u0006\u0001\u0007\u0001\u0007\u0001\b\u0001\b\u0001\t\u0003"+
		"\t:\b\t\u0001\n\u0001\n\u0001\u000b\u0001\u000b\u0001\u000b\u0001\u000b"+
		"\u0003\u000bB\b\u000b\u0001\u000b\u0003\u000bE\b\u000b\u0001\f\u0001\f"+
		"\u0001\f\u0000\u0000\r\u0000\u0002\u0004\u0006\b\n\f\u000e\u0010\u0012"+
		"\u0014\u0016\u0018\u0000\u0002\u0001\u0000\u0002\u0004\u0001\u0000\u0006"+
		"\u0007B\u0000\u001a\u0001\u0000\u0000\u0000\u0002\u001f\u0001\u0000\u0000"+
		"\u0000\u0004\"\u0001\u0000\u0000\u0000\u0006$\u0001\u0000\u0000\u0000"+
		"\b+\u0001\u0000\u0000\u0000\n.\u0001\u0000\u0000\u0000\f2\u0001\u0000"+
		"\u0000\u0000\u000e4\u0001\u0000\u0000\u0000\u00106\u0001\u0000\u0000\u0000"+
		"\u00129\u0001\u0000\u0000\u0000\u0014;\u0001\u0000\u0000\u0000\u0016D"+
		"\u0001\u0000\u0000\u0000\u0018F\u0001\u0000\u0000\u0000\u001a\u001b\u0003"+
		"\u0002\u0001\u0000\u001b\u0001\u0001\u0000\u0000\u0000\u001c\u001e\u0003"+
		"\u0004\u0002\u0000\u001d\u001c\u0001\u0000\u0000\u0000\u001e!\u0001\u0000"+
		"\u0000\u0000\u001f\u001d\u0001\u0000\u0000\u0000\u001f \u0001\u0000\u0000"+
		"\u0000 \u0003\u0001\u0000\u0000\u0000!\u001f\u0001\u0000\u0000\u0000\""+
		"#\u0003\u0006\u0003\u0000#\u0005\u0001\u0000\u0000\u0000$\'\u0003\u0012"+
		"\t\u0000%(\u0003\u000e\u0007\u0000&(\u0003\u0010\b\u0000\'%\u0001\u0000"+
		"\u0000\u0000\'&\u0001\u0000\u0000\u0000()\u0001\u0000\u0000\u0000)\'\u0001"+
		"\u0000\u0000\u0000)*\u0001\u0000\u0000\u0000*\u0007\u0001\u0000\u0000"+
		"\u0000+,\u0003\n\u0005\u0000,-\u0003\f\u0006\u0000-\t\u0001\u0000\u0000"+
		"\u0000.0\u0005\u0005\u0000\u0000/1\u0003\u0016\u000b\u00000/\u0001\u0000"+
		"\u0000\u000001\u0001\u0000\u0000\u00001\u000b\u0001\u0000\u0000\u0000"+
		"23\u0005\b\u0000\u00003\r\u0001\u0000\u0000\u000045\u0003\b\u0004\u0000"+
		"5\u000f\u0001\u0000\u0000\u000067\u0005\u0001\u0000\u00007\u0011\u0001"+
		"\u0000\u0000\u00008:\u0003\u0014\n\u000098\u0001\u0000\u0000\u00009:\u0001"+
		"\u0000\u0000\u0000:\u0013\u0001\u0000\u0000\u0000;<\u0007\u0000\u0000"+
		"\u0000<\u0015\u0001\u0000\u0000\u0000=>\u0005\n\u0000\u0000>?\u0003\u0018"+
		"\f\u0000?A\u0005\t\u0000\u0000@B\u0003\u0018\f\u0000A@\u0001\u0000\u0000"+
		"\u0000AB\u0001\u0000\u0000\u0000BE\u0001\u0000\u0000\u0000CE\u0003\u0018"+
		"\f\u0000D=\u0001\u0000\u0000\u0000DC\u0001\u0000\u0000\u0000E\u0017\u0001"+
		"\u0000\u0000\u0000FG\u0007\u0001\u0000\u0000G\u0019\u0001\u0000\u0000"+
		"\u0000\u0007\u001f\')09AD";
	public static final ATN _ATN =
		new ATNDeserializer().deserialize(_serializedATN.toCharArray());
	static {
		_decisionToDFA = new DFA[_ATN.getNumberOfDecisions()];
		for (int i = 0; i < _ATN.getNumberOfDecisions(); i++) {
			_decisionToDFA[i] = new DFA(_ATN.getDecisionState(i), i);
		}
	}
}