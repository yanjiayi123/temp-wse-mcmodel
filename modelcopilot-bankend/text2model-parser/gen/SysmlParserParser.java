// Generated from D:/Code/WSE-ModelCopilot/modelcopilot-bankend/text2model-parser/src/main/antlr4/org/wse/modelcopilot/text2modelparser/SysmlParser.g4 by ANTLR 4.13.2
import org.antlr.v4.runtime.atn.*;
import org.antlr.v4.runtime.dfa.DFA;
import org.antlr.v4.runtime.*;
import org.antlr.v4.runtime.misc.*;
import org.antlr.v4.runtime.tree.*;
import java.util.List;
import java.util.Iterator;
import java.util.ArrayList;

@SuppressWarnings({"all", "warnings", "unchecked", "unused", "cast", "CheckReturnValue", "this-escape"})
public class SysmlParserParser extends Parser {
	static { RuntimeMetaData.checkVersion("4.13.2", RuntimeMetaData.VERSION); }

	protected static final DFA[] _decisionToDFA;
	protected static final PredictionContextCache _sharedContextCache =
		new PredictionContextCache();
	public static final int
		T__0=1, T__1=2, T__2=3, T__3=4, T__4=5, T__5=6, T__6=7, T__7=8, T__8=9, 
		T__9=10, T__10=11, T__11=12, T__12=13, T__13=14, T__14=15, PUBLIC=16, 
		PRIVATE=17, PROTECTED=18, PACKAGE=19, COMMENT=20, ABOUT=21, LOCALE=22, 
		PART=23, DEF=24, DOC=25, REP=26, LANGUAGE=27, METADATA=28, REF=29, REDEFINES=30, 
		DEFAULT=31, ENUM=32, PORT=33, UNRESTRICTED_NAME=34, ID=35, STRING_VALUE=36, 
		REGULAR_COMMENT=37, LBRACE=38, RBRACE=39, SEMI=40, COMMA=41, AT=42, GT=43, 
		LT=44, EQL=45, ASSIGN=46, WS=47, Doc=48, MetadataKeyword=49;
	public static final int
		RULE_root = 0, RULE_rootNamespace = 1, RULE_annotation = 2, RULE_ownedAnnotation = 3, 
		RULE_annotatingMember = 4, RULE_annotatingElement = 5, RULE_comment = 6, 
		RULE_documentation = 7, RULE_textualRepresentation = 8, RULE_metadataKeyword = 9, 
		RULE_metadataUsageKeyword = 10, RULE_metadataTyping = 11, RULE_metadataUsage = 12, 
		RULE_metadataUsageDeclaration = 13, RULE_metadataBody = 14, RULE_metadataBodyUsage = 15, 
		RULE_metadataBodyUsageMember = 16, RULE_prefixMetadataMember = 17, RULE_prefixMetadataUsage = 18, 
		RULE_usageExtensionKeyword = 19, RULE_packageBodyElement = 20, RULE_packageMember = 21, 
		RULE_package = 22, RULE_packageDeclaration = 23, RULE_packageBody = 24, 
		RULE_definitionElement = 25, RULE_usageElement = 26, RULE_partDefinition = 27, 
		RULE_partUsage = 28, RULE_partUsageKeyword = 29, RULE_basicDefinitionPrefix = 30, 
		RULE_definitionExtensionKeyword = 31, RULE_definitionPrefix = 32, RULE_definition = 33, 
		RULE_definitionDeclaration = 34, RULE_definitionBody = 35, RULE_definitionMember = 36, 
		RULE_usage = 37, RULE_usageDeclaration = 38, RULE_usageCompletion = 39, 
		RULE_usageBody = 40, RULE_valuePart = 41, RULE_featureValue = 42, RULE_portDefKeyword = 43, 
		RULE_portDefinition = 44, RULE_conjugatedPortDefinitionMember = 45, RULE_conjugatedPortDefinition = 46, 
		RULE_portConjugation = 47, RULE_conjugatedPortTyping = 48, RULE_conjugatedQualifiedName = 49, 
		RULE_portUsageKeyword = 50, RULE_portUsage = 51, RULE_nonOccurrenceUsageElement = 52, 
		RULE_occurrenceUsageElement = 53, RULE_structureUsageElement = 54, RULE_enumerationDefKeyword = 55, 
		RULE_enumerationUsageKeyword = 56, RULE_enumerationDefinition = 57, RULE_enumerationBody = 58, 
		RULE_enumerationUsageMember = 59, RULE_enumeratedValue = 60, RULE_enumerationUsage = 61, 
		RULE_occurrenceDefinitionPrefix = 62, RULE_occurrenceUsagePrefix = 63, 
		RULE_featureDeclaration = 64, RULE_memberPrefix = 65, RULE_visibilityIndicator = 66, 
		RULE_identification = 67, RULE_name = 68, RULE_relationshipBody = 69, 
		RULE_qualifiedName = 70, RULE_qualification = 71, RULE_ownedExpression = 72;
	private static String[] makeRuleNames() {
		return new String[] {
			"root", "rootNamespace", "annotation", "ownedAnnotation", "annotatingMember", 
			"annotatingElement", "comment", "documentation", "textualRepresentation", 
			"metadataKeyword", "metadataUsageKeyword", "metadataTyping", "metadataUsage", 
			"metadataUsageDeclaration", "metadataBody", "metadataBodyUsage", "metadataBodyUsageMember", 
			"prefixMetadataMember", "prefixMetadataUsage", "usageExtensionKeyword", 
			"packageBodyElement", "packageMember", "package", "packageDeclaration", 
			"packageBody", "definitionElement", "usageElement", "partDefinition", 
			"partUsage", "partUsageKeyword", "basicDefinitionPrefix", "definitionExtensionKeyword", 
			"definitionPrefix", "definition", "definitionDeclaration", "definitionBody", 
			"definitionMember", "usage", "usageDeclaration", "usageCompletion", "usageBody", 
			"valuePart", "featureValue", "portDefKeyword", "portDefinition", "conjugatedPortDefinitionMember", 
			"conjugatedPortDefinition", "portConjugation", "conjugatedPortTyping", 
			"conjugatedQualifiedName", "portUsageKeyword", "portUsage", "nonOccurrenceUsageElement", 
			"occurrenceUsageElement", "structureUsageElement", "enumerationDefKeyword", 
			"enumerationUsageKeyword", "enumerationDefinition", "enumerationBody", 
			"enumerationUsageMember", "enumeratedValue", "enumerationUsage", "occurrenceDefinitionPrefix", 
			"occurrenceUsagePrefix", "featureDeclaration", "memberPrefix", "visibilityIndicator", 
			"identification", "name", "relationshipBody", "qualifiedName", "qualification", 
			"ownedExpression"
		};
	}
	public static final String[] ruleNames = makeRuleNames();

	private static String[] makeLiteralNames() {
		return new String[] {
			null, "'definedByKeyword'", "'DefinitionMember'", "'AliasMember'", "'Import'", 
			"':>>'", "'OwnedRedefinition'", "'FeatureSpecializationPart'", "'#'", 
			"'123'", "'~'", "'usagePrefix'", "'occurrenceDefinitionPrefix'", "'occurrenceUsagePrefix'", 
			"'::'", "'ownedExpression'", "'public'", "'private'", "'protected'", 
			"'package'", "'comment'", "'about'", "'locale'", "'part'", "'def'", "'doc'", 
			"'rep'", "'language'", "'metadata'", "'ref'", "'redefines'", "'default'", 
			"'enum'", "'port'", null, null, null, null, "'{'", "'}'", "';'", "','", 
			"'@'", "'>'", "'<'", "'='", "':='"
		};
	}
	private static final String[] _LITERAL_NAMES = makeLiteralNames();
	private static String[] makeSymbolicNames() {
		return new String[] {
			null, null, null, null, null, null, null, null, null, null, null, null, 
			null, null, null, null, "PUBLIC", "PRIVATE", "PROTECTED", "PACKAGE", 
			"COMMENT", "ABOUT", "LOCALE", "PART", "DEF", "DOC", "REP", "LANGUAGE", 
			"METADATA", "REF", "REDEFINES", "DEFAULT", "ENUM", "PORT", "UNRESTRICTED_NAME", 
			"ID", "STRING_VALUE", "REGULAR_COMMENT", "LBRACE", "RBRACE", "SEMI", 
			"COMMA", "AT", "GT", "LT", "EQL", "ASSIGN", "WS", "Doc", "MetadataKeyword"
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
			setState(146);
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
			setState(151);
			_errHandler.sync(this);
			_la = _input.LA(1);
			while ((((_la) & ~0x3f) == 0 && ((1L << _la) & 4304353280L) != 0)) {
				{
				{
				setState(148);
				packageBodyElement();
				}
				}
				setState(153);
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
	public static class AnnotationContext extends ParserRuleContext {
		public QualifiedNameContext annotatedElement;
		public QualifiedNameContext qualifiedName() {
			return getRuleContext(QualifiedNameContext.class,0);
		}
		public AnnotationContext(ParserRuleContext parent, int invokingState) {
			super(parent, invokingState);
		}
		@Override public int getRuleIndex() { return RULE_annotation; }
		@Override
		public void enterRule(ParseTreeListener listener) {
			if ( listener instanceof SysmlParserListener ) ((SysmlParserListener)listener).enterAnnotation(this);
		}
		@Override
		public void exitRule(ParseTreeListener listener) {
			if ( listener instanceof SysmlParserListener ) ((SysmlParserListener)listener).exitAnnotation(this);
		}
		@Override
		public <T> T accept(ParseTreeVisitor<? extends T> visitor) {
			if ( visitor instanceof SysmlParserVisitor ) return ((SysmlParserVisitor<? extends T>)visitor).visitAnnotation(this);
			else return visitor.visitChildren(this);
		}
	}

	public final AnnotationContext annotation() throws RecognitionException {
		AnnotationContext _localctx = new AnnotationContext(_ctx, getState());
		enterRule(_localctx, 4, RULE_annotation);
		try {
			enterOuterAlt(_localctx, 1);
			{
			setState(154);
			((AnnotationContext)_localctx).annotatedElement = qualifiedName();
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
	public static class OwnedAnnotationContext extends ParserRuleContext {
		public AnnotatingElementContext ownedRelatedElement;
		public List<AnnotatingElementContext> annotatingElement() {
			return getRuleContexts(AnnotatingElementContext.class);
		}
		public AnnotatingElementContext annotatingElement(int i) {
			return getRuleContext(AnnotatingElementContext.class,i);
		}
		public OwnedAnnotationContext(ParserRuleContext parent, int invokingState) {
			super(parent, invokingState);
		}
		@Override public int getRuleIndex() { return RULE_ownedAnnotation; }
		@Override
		public void enterRule(ParseTreeListener listener) {
			if ( listener instanceof SysmlParserListener ) ((SysmlParserListener)listener).enterOwnedAnnotation(this);
		}
		@Override
		public void exitRule(ParseTreeListener listener) {
			if ( listener instanceof SysmlParserListener ) ((SysmlParserListener)listener).exitOwnedAnnotation(this);
		}
		@Override
		public <T> T accept(ParseTreeVisitor<? extends T> visitor) {
			if ( visitor instanceof SysmlParserVisitor ) return ((SysmlParserVisitor<? extends T>)visitor).visitOwnedAnnotation(this);
			else return visitor.visitChildren(this);
		}
	}

	public final OwnedAnnotationContext ownedAnnotation() throws RecognitionException {
		OwnedAnnotationContext _localctx = new OwnedAnnotationContext(_ctx, getState());
		enterRule(_localctx, 6, RULE_ownedAnnotation);
		try {
			int _alt;
			enterOuterAlt(_localctx, 1);
			{
			setState(157); 
			_errHandler.sync(this);
			_alt = 1;
			do {
				switch (_alt) {
				case 1:
					{
					{
					setState(156);
					((OwnedAnnotationContext)_localctx).ownedRelatedElement = annotatingElement();
					}
					}
					break;
				default:
					throw new NoViableAltException(this);
				}
				setState(159); 
				_errHandler.sync(this);
				_alt = getInterpreter().adaptivePredict(_input,1,_ctx);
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
	public static class AnnotatingMemberContext extends ParserRuleContext {
		public AnnotatingElementContext ownedRelatedElement;
		public List<AnnotatingElementContext> annotatingElement() {
			return getRuleContexts(AnnotatingElementContext.class);
		}
		public AnnotatingElementContext annotatingElement(int i) {
			return getRuleContext(AnnotatingElementContext.class,i);
		}
		public AnnotatingMemberContext(ParserRuleContext parent, int invokingState) {
			super(parent, invokingState);
		}
		@Override public int getRuleIndex() { return RULE_annotatingMember; }
		@Override
		public void enterRule(ParseTreeListener listener) {
			if ( listener instanceof SysmlParserListener ) ((SysmlParserListener)listener).enterAnnotatingMember(this);
		}
		@Override
		public void exitRule(ParseTreeListener listener) {
			if ( listener instanceof SysmlParserListener ) ((SysmlParserListener)listener).exitAnnotatingMember(this);
		}
		@Override
		public <T> T accept(ParseTreeVisitor<? extends T> visitor) {
			if ( visitor instanceof SysmlParserVisitor ) return ((SysmlParserVisitor<? extends T>)visitor).visitAnnotatingMember(this);
			else return visitor.visitChildren(this);
		}
	}

	public final AnnotatingMemberContext annotatingMember() throws RecognitionException {
		AnnotatingMemberContext _localctx = new AnnotatingMemberContext(_ctx, getState());
		enterRule(_localctx, 8, RULE_annotatingMember);
		int _la;
		try {
			enterOuterAlt(_localctx, 1);
			{
			setState(162); 
			_errHandler.sync(this);
			_la = _input.LA(1);
			do {
				{
				{
				setState(161);
				((AnnotatingMemberContext)_localctx).ownedRelatedElement = annotatingElement();
				}
				}
				setState(164); 
				_errHandler.sync(this);
				_la = _input.LA(1);
			} while ( (((_la) & ~0x3f) == 0 && ((1L << _la) & 848960622166528L) != 0) );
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
	public static class AnnotatingElementContext extends ParserRuleContext {
		public CommentContext comment() {
			return getRuleContext(CommentContext.class,0);
		}
		public DocumentationContext documentation() {
			return getRuleContext(DocumentationContext.class,0);
		}
		public TextualRepresentationContext textualRepresentation() {
			return getRuleContext(TextualRepresentationContext.class,0);
		}
		public MetadataUsageContext metadataUsage() {
			return getRuleContext(MetadataUsageContext.class,0);
		}
		public AnnotatingElementContext(ParserRuleContext parent, int invokingState) {
			super(parent, invokingState);
		}
		@Override public int getRuleIndex() { return RULE_annotatingElement; }
		@Override
		public void enterRule(ParseTreeListener listener) {
			if ( listener instanceof SysmlParserListener ) ((SysmlParserListener)listener).enterAnnotatingElement(this);
		}
		@Override
		public void exitRule(ParseTreeListener listener) {
			if ( listener instanceof SysmlParserListener ) ((SysmlParserListener)listener).exitAnnotatingElement(this);
		}
		@Override
		public <T> T accept(ParseTreeVisitor<? extends T> visitor) {
			if ( visitor instanceof SysmlParserVisitor ) return ((SysmlParserVisitor<? extends T>)visitor).visitAnnotatingElement(this);
			else return visitor.visitChildren(this);
		}
	}

	public final AnnotatingElementContext annotatingElement() throws RecognitionException {
		AnnotatingElementContext _localctx = new AnnotatingElementContext(_ctx, getState());
		enterRule(_localctx, 10, RULE_annotatingElement);
		try {
			setState(170);
			_errHandler.sync(this);
			switch (_input.LA(1)) {
			case COMMENT:
			case LOCALE:
			case REGULAR_COMMENT:
				enterOuterAlt(_localctx, 1);
				{
				setState(166);
				comment();
				}
				break;
			case Doc:
				enterOuterAlt(_localctx, 2);
				{
				setState(167);
				documentation();
				}
				break;
			case REP:
			case LANGUAGE:
				enterOuterAlt(_localctx, 3);
				{
				setState(168);
				textualRepresentation();
				}
				break;
			case T__8:
			case AT:
			case MetadataKeyword:
				enterOuterAlt(_localctx, 4);
				{
				setState(169);
				metadataUsage();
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
	public static class CommentContext extends ParserRuleContext {
		public AnnotationContext ownedRelationship;
		public Token locale;
		public Token body;
		public TerminalNode REGULAR_COMMENT() { return getToken(SysmlParserParser.REGULAR_COMMENT, 0); }
		public TerminalNode COMMENT() { return getToken(SysmlParserParser.COMMENT, 0); }
		public TerminalNode LOCALE() { return getToken(SysmlParserParser.LOCALE, 0); }
		public TerminalNode STRING_VALUE() { return getToken(SysmlParserParser.STRING_VALUE, 0); }
		public IdentificationContext identification() {
			return getRuleContext(IdentificationContext.class,0);
		}
		public TerminalNode ABOUT() { return getToken(SysmlParserParser.ABOUT, 0); }
		public List<TerminalNode> COMMA() { return getTokens(SysmlParserParser.COMMA); }
		public TerminalNode COMMA(int i) {
			return getToken(SysmlParserParser.COMMA, i);
		}
		public List<AnnotationContext> annotation() {
			return getRuleContexts(AnnotationContext.class);
		}
		public AnnotationContext annotation(int i) {
			return getRuleContext(AnnotationContext.class,i);
		}
		public CommentContext(ParserRuleContext parent, int invokingState) {
			super(parent, invokingState);
		}
		@Override public int getRuleIndex() { return RULE_comment; }
		@Override
		public void enterRule(ParseTreeListener listener) {
			if ( listener instanceof SysmlParserListener ) ((SysmlParserListener)listener).enterComment(this);
		}
		@Override
		public void exitRule(ParseTreeListener listener) {
			if ( listener instanceof SysmlParserListener ) ((SysmlParserListener)listener).exitComment(this);
		}
		@Override
		public <T> T accept(ParseTreeVisitor<? extends T> visitor) {
			if ( visitor instanceof SysmlParserVisitor ) return ((SysmlParserVisitor<? extends T>)visitor).visitComment(this);
			else return visitor.visitChildren(this);
		}
	}

	public final CommentContext comment() throws RecognitionException {
		CommentContext _localctx = new CommentContext(_ctx, getState());
		enterRule(_localctx, 12, RULE_comment);
		int _la;
		try {
			enterOuterAlt(_localctx, 1);
			{
			setState(195);
			_errHandler.sync(this);
			_la = _input.LA(1);
			if (_la==COMMENT) {
				{
				setState(172);
				match(COMMENT);
				setState(174);
				_errHandler.sync(this);
				_la = _input.LA(1);
				if ((((_la) & ~0x3f) == 0 && ((1L << _la) & 17643725651968L) != 0)) {
					{
					setState(173);
					identification();
					}
				}

				setState(193);
				_errHandler.sync(this);
				_la = _input.LA(1);
				if (_la==ABOUT) {
					{
					setState(176);
					match(ABOUT);
					setState(178); 
					_errHandler.sync(this);
					_la = _input.LA(1);
					do {
						{
						{
						setState(177);
						((CommentContext)_localctx).ownedRelationship = annotation();
						}
						}
						setState(180); 
						_errHandler.sync(this);
						_la = _input.LA(1);
					} while ( _la==UNRESTRICTED_NAME || _la==ID );
					setState(190);
					_errHandler.sync(this);
					_la = _input.LA(1);
					while (_la==COMMA) {
						{
						{
						setState(182);
						match(COMMA);
						setState(184); 
						_errHandler.sync(this);
						_la = _input.LA(1);
						do {
							{
							{
							setState(183);
							((CommentContext)_localctx).ownedRelationship = annotation();
							}
							}
							setState(186); 
							_errHandler.sync(this);
							_la = _input.LA(1);
						} while ( _la==UNRESTRICTED_NAME || _la==ID );
						}
						}
						setState(192);
						_errHandler.sync(this);
						_la = _input.LA(1);
					}
					}
				}

				}
			}

			setState(199);
			_errHandler.sync(this);
			_la = _input.LA(1);
			if (_la==LOCALE) {
				{
				setState(197);
				match(LOCALE);
				setState(198);
				((CommentContext)_localctx).locale = match(STRING_VALUE);
				}
			}

			setState(201);
			((CommentContext)_localctx).body = match(REGULAR_COMMENT);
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
	public static class DocumentationContext extends ParserRuleContext {
		public Token locale;
		public Token body;
		public TerminalNode Doc() { return getToken(SysmlParserParser.Doc, 0); }
		public TerminalNode REGULAR_COMMENT() { return getToken(SysmlParserParser.REGULAR_COMMENT, 0); }
		public IdentificationContext identification() {
			return getRuleContext(IdentificationContext.class,0);
		}
		public TerminalNode LOCALE() { return getToken(SysmlParserParser.LOCALE, 0); }
		public TerminalNode STRING_VALUE() { return getToken(SysmlParserParser.STRING_VALUE, 0); }
		public DocumentationContext(ParserRuleContext parent, int invokingState) {
			super(parent, invokingState);
		}
		@Override public int getRuleIndex() { return RULE_documentation; }
		@Override
		public void enterRule(ParseTreeListener listener) {
			if ( listener instanceof SysmlParserListener ) ((SysmlParserListener)listener).enterDocumentation(this);
		}
		@Override
		public void exitRule(ParseTreeListener listener) {
			if ( listener instanceof SysmlParserListener ) ((SysmlParserListener)listener).exitDocumentation(this);
		}
		@Override
		public <T> T accept(ParseTreeVisitor<? extends T> visitor) {
			if ( visitor instanceof SysmlParserVisitor ) return ((SysmlParserVisitor<? extends T>)visitor).visitDocumentation(this);
			else return visitor.visitChildren(this);
		}
	}

	public final DocumentationContext documentation() throws RecognitionException {
		DocumentationContext _localctx = new DocumentationContext(_ctx, getState());
		enterRule(_localctx, 14, RULE_documentation);
		int _la;
		try {
			enterOuterAlt(_localctx, 1);
			{
			setState(203);
			match(Doc);
			setState(205);
			_errHandler.sync(this);
			_la = _input.LA(1);
			if ((((_la) & ~0x3f) == 0 && ((1L << _la) & 17643725651968L) != 0)) {
				{
				setState(204);
				identification();
				}
			}

			setState(209);
			_errHandler.sync(this);
			_la = _input.LA(1);
			if (_la==LOCALE) {
				{
				setState(207);
				match(LOCALE);
				setState(208);
				((DocumentationContext)_localctx).locale = match(STRING_VALUE);
				}
			}

			setState(211);
			((DocumentationContext)_localctx).body = match(REGULAR_COMMENT);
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
	public static class TextualRepresentationContext extends ParserRuleContext {
		public Token language;
		public Token body;
		public TerminalNode LANGUAGE() { return getToken(SysmlParserParser.LANGUAGE, 0); }
		public TerminalNode STRING_VALUE() { return getToken(SysmlParserParser.STRING_VALUE, 0); }
		public TerminalNode REGULAR_COMMENT() { return getToken(SysmlParserParser.REGULAR_COMMENT, 0); }
		public TerminalNode REP() { return getToken(SysmlParserParser.REP, 0); }
		public IdentificationContext identification() {
			return getRuleContext(IdentificationContext.class,0);
		}
		public TextualRepresentationContext(ParserRuleContext parent, int invokingState) {
			super(parent, invokingState);
		}
		@Override public int getRuleIndex() { return RULE_textualRepresentation; }
		@Override
		public void enterRule(ParseTreeListener listener) {
			if ( listener instanceof SysmlParserListener ) ((SysmlParserListener)listener).enterTextualRepresentation(this);
		}
		@Override
		public void exitRule(ParseTreeListener listener) {
			if ( listener instanceof SysmlParserListener ) ((SysmlParserListener)listener).exitTextualRepresentation(this);
		}
		@Override
		public <T> T accept(ParseTreeVisitor<? extends T> visitor) {
			if ( visitor instanceof SysmlParserVisitor ) return ((SysmlParserVisitor<? extends T>)visitor).visitTextualRepresentation(this);
			else return visitor.visitChildren(this);
		}
	}

	public final TextualRepresentationContext textualRepresentation() throws RecognitionException {
		TextualRepresentationContext _localctx = new TextualRepresentationContext(_ctx, getState());
		enterRule(_localctx, 16, RULE_textualRepresentation);
		int _la;
		try {
			enterOuterAlt(_localctx, 1);
			{
			setState(217);
			_errHandler.sync(this);
			_la = _input.LA(1);
			if (_la==REP) {
				{
				setState(213);
				match(REP);
				setState(215);
				_errHandler.sync(this);
				_la = _input.LA(1);
				if ((((_la) & ~0x3f) == 0 && ((1L << _la) & 17643725651968L) != 0)) {
					{
					setState(214);
					identification();
					}
				}

				}
			}

			setState(219);
			match(LANGUAGE);
			setState(220);
			((TextualRepresentationContext)_localctx).language = match(STRING_VALUE);
			setState(221);
			((TextualRepresentationContext)_localctx).body = match(REGULAR_COMMENT);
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
	public static class MetadataKeywordContext extends ParserRuleContext {
		public TerminalNode METADATA() { return getToken(SysmlParserParser.METADATA, 0); }
		public MetadataKeywordContext(ParserRuleContext parent, int invokingState) {
			super(parent, invokingState);
		}
		@Override public int getRuleIndex() { return RULE_metadataKeyword; }
		@Override
		public void enterRule(ParseTreeListener listener) {
			if ( listener instanceof SysmlParserListener ) ((SysmlParserListener)listener).enterMetadataKeyword(this);
		}
		@Override
		public void exitRule(ParseTreeListener listener) {
			if ( listener instanceof SysmlParserListener ) ((SysmlParserListener)listener).exitMetadataKeyword(this);
		}
		@Override
		public <T> T accept(ParseTreeVisitor<? extends T> visitor) {
			if ( visitor instanceof SysmlParserVisitor ) return ((SysmlParserVisitor<? extends T>)visitor).visitMetadataKeyword(this);
			else return visitor.visitChildren(this);
		}
	}

	public final MetadataKeywordContext metadataKeyword() throws RecognitionException {
		MetadataKeywordContext _localctx = new MetadataKeywordContext(_ctx, getState());
		enterRule(_localctx, 18, RULE_metadataKeyword);
		try {
			enterOuterAlt(_localctx, 1);
			{
			setState(223);
			match(METADATA);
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
	public static class MetadataUsageKeywordContext extends ParserRuleContext {
		public TerminalNode MetadataKeyword() { return getToken(SysmlParserParser.MetadataKeyword, 0); }
		public TerminalNode AT() { return getToken(SysmlParserParser.AT, 0); }
		public MetadataUsageKeywordContext(ParserRuleContext parent, int invokingState) {
			super(parent, invokingState);
		}
		@Override public int getRuleIndex() { return RULE_metadataUsageKeyword; }
		@Override
		public void enterRule(ParseTreeListener listener) {
			if ( listener instanceof SysmlParserListener ) ((SysmlParserListener)listener).enterMetadataUsageKeyword(this);
		}
		@Override
		public void exitRule(ParseTreeListener listener) {
			if ( listener instanceof SysmlParserListener ) ((SysmlParserListener)listener).exitMetadataUsageKeyword(this);
		}
		@Override
		public <T> T accept(ParseTreeVisitor<? extends T> visitor) {
			if ( visitor instanceof SysmlParserVisitor ) return ((SysmlParserVisitor<? extends T>)visitor).visitMetadataUsageKeyword(this);
			else return visitor.visitChildren(this);
		}
	}

	public final MetadataUsageKeywordContext metadataUsageKeyword() throws RecognitionException {
		MetadataUsageKeywordContext _localctx = new MetadataUsageKeywordContext(_ctx, getState());
		enterRule(_localctx, 20, RULE_metadataUsageKeyword);
		int _la;
		try {
			enterOuterAlt(_localctx, 1);
			{
			setState(225);
			_la = _input.LA(1);
			if ( !(_la==AT || _la==MetadataKeyword) ) {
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
	public static class MetadataTypingContext extends ParserRuleContext {
		public QualifiedNameContext type;
		public QualifiedNameContext qualifiedName() {
			return getRuleContext(QualifiedNameContext.class,0);
		}
		public MetadataTypingContext(ParserRuleContext parent, int invokingState) {
			super(parent, invokingState);
		}
		@Override public int getRuleIndex() { return RULE_metadataTyping; }
		@Override
		public void enterRule(ParseTreeListener listener) {
			if ( listener instanceof SysmlParserListener ) ((SysmlParserListener)listener).enterMetadataTyping(this);
		}
		@Override
		public void exitRule(ParseTreeListener listener) {
			if ( listener instanceof SysmlParserListener ) ((SysmlParserListener)listener).exitMetadataTyping(this);
		}
		@Override
		public <T> T accept(ParseTreeVisitor<? extends T> visitor) {
			if ( visitor instanceof SysmlParserVisitor ) return ((SysmlParserVisitor<? extends T>)visitor).visitMetadataTyping(this);
			else return visitor.visitChildren(this);
		}
	}

	public final MetadataTypingContext metadataTyping() throws RecognitionException {
		MetadataTypingContext _localctx = new MetadataTypingContext(_ctx, getState());
		enterRule(_localctx, 22, RULE_metadataTyping);
		try {
			enterOuterAlt(_localctx, 1);
			{
			setState(227);
			((MetadataTypingContext)_localctx).type = qualifiedName();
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
	public static class MetadataUsageContext extends ParserRuleContext {
		public AnnotationContext ownedRelationship;
		public MetadataUsageKeywordContext metadataUsageKeyword() {
			return getRuleContext(MetadataUsageKeywordContext.class,0);
		}
		public MetadataUsageDeclarationContext metadataUsageDeclaration() {
			return getRuleContext(MetadataUsageDeclarationContext.class,0);
		}
		public MetadataBodyContext metadataBody() {
			return getRuleContext(MetadataBodyContext.class,0);
		}
		public List<UsageExtensionKeywordContext> usageExtensionKeyword() {
			return getRuleContexts(UsageExtensionKeywordContext.class);
		}
		public UsageExtensionKeywordContext usageExtensionKeyword(int i) {
			return getRuleContext(UsageExtensionKeywordContext.class,i);
		}
		public TerminalNode ABOUT() { return getToken(SysmlParserParser.ABOUT, 0); }
		public List<TerminalNode> COMMA() { return getTokens(SysmlParserParser.COMMA); }
		public TerminalNode COMMA(int i) {
			return getToken(SysmlParserParser.COMMA, i);
		}
		public List<AnnotationContext> annotation() {
			return getRuleContexts(AnnotationContext.class);
		}
		public AnnotationContext annotation(int i) {
			return getRuleContext(AnnotationContext.class,i);
		}
		public MetadataUsageContext(ParserRuleContext parent, int invokingState) {
			super(parent, invokingState);
		}
		@Override public int getRuleIndex() { return RULE_metadataUsage; }
		@Override
		public void enterRule(ParseTreeListener listener) {
			if ( listener instanceof SysmlParserListener ) ((SysmlParserListener)listener).enterMetadataUsage(this);
		}
		@Override
		public void exitRule(ParseTreeListener listener) {
			if ( listener instanceof SysmlParserListener ) ((SysmlParserListener)listener).exitMetadataUsage(this);
		}
		@Override
		public <T> T accept(ParseTreeVisitor<? extends T> visitor) {
			if ( visitor instanceof SysmlParserVisitor ) return ((SysmlParserVisitor<? extends T>)visitor).visitMetadataUsage(this);
			else return visitor.visitChildren(this);
		}
	}

	public final MetadataUsageContext metadataUsage() throws RecognitionException {
		MetadataUsageContext _localctx = new MetadataUsageContext(_ctx, getState());
		enterRule(_localctx, 24, RULE_metadataUsage);
		int _la;
		try {
			enterOuterAlt(_localctx, 1);
			{
			setState(232);
			_errHandler.sync(this);
			_la = _input.LA(1);
			while (_la==T__8) {
				{
				{
				setState(229);
				usageExtensionKeyword();
				}
				}
				setState(234);
				_errHandler.sync(this);
				_la = _input.LA(1);
			}
			setState(235);
			metadataUsageKeyword();
			setState(236);
			metadataUsageDeclaration();
			setState(254);
			_errHandler.sync(this);
			_la = _input.LA(1);
			if (_la==ABOUT) {
				{
				setState(237);
				match(ABOUT);
				setState(239); 
				_errHandler.sync(this);
				_la = _input.LA(1);
				do {
					{
					{
					setState(238);
					((MetadataUsageContext)_localctx).ownedRelationship = annotation();
					}
					}
					setState(241); 
					_errHandler.sync(this);
					_la = _input.LA(1);
				} while ( _la==UNRESTRICTED_NAME || _la==ID );
				setState(251);
				_errHandler.sync(this);
				_la = _input.LA(1);
				while (_la==COMMA) {
					{
					{
					setState(243);
					match(COMMA);
					setState(245); 
					_errHandler.sync(this);
					_la = _input.LA(1);
					do {
						{
						{
						setState(244);
						((MetadataUsageContext)_localctx).ownedRelationship = annotation();
						}
						}
						setState(247); 
						_errHandler.sync(this);
						_la = _input.LA(1);
					} while ( _la==UNRESTRICTED_NAME || _la==ID );
					}
					}
					setState(253);
					_errHandler.sync(this);
					_la = _input.LA(1);
				}
				}
			}

			setState(256);
			metadataBody();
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
	public static class MetadataUsageDeclarationContext extends ParserRuleContext {
		public MetadataTypingContext ownedRelationship;
		public List<MetadataTypingContext> metadataTyping() {
			return getRuleContexts(MetadataTypingContext.class);
		}
		public MetadataTypingContext metadataTyping(int i) {
			return getRuleContext(MetadataTypingContext.class,i);
		}
		public IdentificationContext identification() {
			return getRuleContext(IdentificationContext.class,0);
		}
		public MetadataUsageDeclarationContext(ParserRuleContext parent, int invokingState) {
			super(parent, invokingState);
		}
		@Override public int getRuleIndex() { return RULE_metadataUsageDeclaration; }
		@Override
		public void enterRule(ParseTreeListener listener) {
			if ( listener instanceof SysmlParserListener ) ((SysmlParserListener)listener).enterMetadataUsageDeclaration(this);
		}
		@Override
		public void exitRule(ParseTreeListener listener) {
			if ( listener instanceof SysmlParserListener ) ((SysmlParserListener)listener).exitMetadataUsageDeclaration(this);
		}
		@Override
		public <T> T accept(ParseTreeVisitor<? extends T> visitor) {
			if ( visitor instanceof SysmlParserVisitor ) return ((SysmlParserVisitor<? extends T>)visitor).visitMetadataUsageDeclaration(this);
			else return visitor.visitChildren(this);
		}
	}

	public final MetadataUsageDeclarationContext metadataUsageDeclaration() throws RecognitionException {
		MetadataUsageDeclarationContext _localctx = new MetadataUsageDeclarationContext(_ctx, getState());
		enterRule(_localctx, 26, RULE_metadataUsageDeclaration);
		int _la;
		try {
			enterOuterAlt(_localctx, 1);
			{
			setState(262);
			_errHandler.sync(this);
			switch ( getInterpreter().adaptivePredict(_input,21,_ctx) ) {
			case 1:
				{
				setState(259);
				_errHandler.sync(this);
				_la = _input.LA(1);
				if ((((_la) & ~0x3f) == 0 && ((1L << _la) & 17643725651968L) != 0)) {
					{
					setState(258);
					identification();
					}
				}

				setState(261);
				match(T__0);
				}
				break;
			}
			setState(265); 
			_errHandler.sync(this);
			_la = _input.LA(1);
			do {
				{
				{
				setState(264);
				((MetadataUsageDeclarationContext)_localctx).ownedRelationship = metadataTyping();
				}
				}
				setState(267); 
				_errHandler.sync(this);
				_la = _input.LA(1);
			} while ( _la==UNRESTRICTED_NAME || _la==ID );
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
	public static class MetadataBodyContext extends ParserRuleContext {
		public TerminalNode SEMI() { return getToken(SysmlParserParser.SEMI, 0); }
		public TerminalNode LBRACE() { return getToken(SysmlParserParser.LBRACE, 0); }
		public TerminalNode RBRACE() { return getToken(SysmlParserParser.RBRACE, 0); }
		public List<MetadataBodyUsageMemberContext> metadataBodyUsageMember() {
			return getRuleContexts(MetadataBodyUsageMemberContext.class);
		}
		public MetadataBodyUsageMemberContext metadataBodyUsageMember(int i) {
			return getRuleContext(MetadataBodyUsageMemberContext.class,i);
		}
		public MetadataBodyContext(ParserRuleContext parent, int invokingState) {
			super(parent, invokingState);
		}
		@Override public int getRuleIndex() { return RULE_metadataBody; }
		@Override
		public void enterRule(ParseTreeListener listener) {
			if ( listener instanceof SysmlParserListener ) ((SysmlParserListener)listener).enterMetadataBody(this);
		}
		@Override
		public void exitRule(ParseTreeListener listener) {
			if ( listener instanceof SysmlParserListener ) ((SysmlParserListener)listener).exitMetadataBody(this);
		}
		@Override
		public <T> T accept(ParseTreeVisitor<? extends T> visitor) {
			if ( visitor instanceof SysmlParserVisitor ) return ((SysmlParserVisitor<? extends T>)visitor).visitMetadataBody(this);
			else return visitor.visitChildren(this);
		}
	}

	public final MetadataBodyContext metadataBody() throws RecognitionException {
		MetadataBodyContext _localctx = new MetadataBodyContext(_ctx, getState());
		enterRule(_localctx, 28, RULE_metadataBody);
		int _la;
		try {
			int _alt;
			setState(297);
			_errHandler.sync(this);
			switch (_input.LA(1)) {
			case SEMI:
				enterOuterAlt(_localctx, 1);
				{
				setState(269);
				match(SEMI);
				}
				break;
			case LBRACE:
				enterOuterAlt(_localctx, 2);
				{
				setState(270);
				match(LBRACE);
				setState(293);
				_errHandler.sync(this);
				_la = _input.LA(1);
				while ((((_la) & ~0x3f) == 0 && ((1L << _la) & 1610612860L) != 0)) {
					{
					setState(291);
					_errHandler.sync(this);
					switch (_input.LA(1)) {
					case T__1:
						{
						setState(272); 
						_errHandler.sync(this);
						_alt = 1;
						do {
							switch (_alt) {
							case 1:
								{
								{
								setState(271);
								match(T__1);
								}
								}
								break;
							default:
								throw new NoViableAltException(this);
							}
							setState(274); 
							_errHandler.sync(this);
							_alt = getInterpreter().adaptivePredict(_input,23,_ctx);
						} while ( _alt!=2 && _alt!=org.antlr.v4.runtime.atn.ATN.INVALID_ALT_NUMBER );
						}
						break;
					case T__4:
					case T__5:
					case REF:
					case REDEFINES:
						{
						setState(277); 
						_errHandler.sync(this);
						_alt = 1;
						do {
							switch (_alt) {
							case 1:
								{
								{
								setState(276);
								metadataBodyUsageMember();
								}
								}
								break;
							default:
								throw new NoViableAltException(this);
							}
							setState(279); 
							_errHandler.sync(this);
							_alt = getInterpreter().adaptivePredict(_input,24,_ctx);
						} while ( _alt!=2 && _alt!=org.antlr.v4.runtime.atn.ATN.INVALID_ALT_NUMBER );
						}
						break;
					case T__2:
						{
						setState(282); 
						_errHandler.sync(this);
						_alt = 1;
						do {
							switch (_alt) {
							case 1:
								{
								{
								setState(281);
								match(T__2);
								}
								}
								break;
							default:
								throw new NoViableAltException(this);
							}
							setState(284); 
							_errHandler.sync(this);
							_alt = getInterpreter().adaptivePredict(_input,25,_ctx);
						} while ( _alt!=2 && _alt!=org.antlr.v4.runtime.atn.ATN.INVALID_ALT_NUMBER );
						}
						break;
					case T__3:
						{
						setState(287); 
						_errHandler.sync(this);
						_alt = 1;
						do {
							switch (_alt) {
							case 1:
								{
								{
								setState(286);
								match(T__3);
								}
								}
								break;
							default:
								throw new NoViableAltException(this);
							}
							setState(289); 
							_errHandler.sync(this);
							_alt = getInterpreter().adaptivePredict(_input,26,_ctx);
						} while ( _alt!=2 && _alt!=org.antlr.v4.runtime.atn.ATN.INVALID_ALT_NUMBER );
						}
						break;
					default:
						throw new NoViableAltException(this);
					}
					}
					setState(295);
					_errHandler.sync(this);
					_la = _input.LA(1);
				}
				setState(296);
				match(RBRACE);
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
	public static class MetadataBodyUsageContext extends ParserRuleContext {
		public Token ownedRelationship;
		public MetadataBodyContext metadataBody() {
			return getRuleContext(MetadataBodyContext.class,0);
		}
		public TerminalNode REF() { return getToken(SysmlParserParser.REF, 0); }
		public ValuePartContext valuePart() {
			return getRuleContext(ValuePartContext.class,0);
		}
		public TerminalNode REDEFINES() { return getToken(SysmlParserParser.REDEFINES, 0); }
		public MetadataBodyUsageContext(ParserRuleContext parent, int invokingState) {
			super(parent, invokingState);
		}
		@Override public int getRuleIndex() { return RULE_metadataBodyUsage; }
		@Override
		public void enterRule(ParseTreeListener listener) {
			if ( listener instanceof SysmlParserListener ) ((SysmlParserListener)listener).enterMetadataBodyUsage(this);
		}
		@Override
		public void exitRule(ParseTreeListener listener) {
			if ( listener instanceof SysmlParserListener ) ((SysmlParserListener)listener).exitMetadataBodyUsage(this);
		}
		@Override
		public <T> T accept(ParseTreeVisitor<? extends T> visitor) {
			if ( visitor instanceof SysmlParserVisitor ) return ((SysmlParserVisitor<? extends T>)visitor).visitMetadataBodyUsage(this);
			else return visitor.visitChildren(this);
		}
	}

	public final MetadataBodyUsageContext metadataBodyUsage() throws RecognitionException {
		MetadataBodyUsageContext _localctx = new MetadataBodyUsageContext(_ctx, getState());
		enterRule(_localctx, 30, RULE_metadataBodyUsage);
		int _la;
		try {
			enterOuterAlt(_localctx, 1);
			{
			setState(300);
			_errHandler.sync(this);
			_la = _input.LA(1);
			if (_la==REF) {
				{
				setState(299);
				match(REF);
				}
			}

			setState(303);
			_errHandler.sync(this);
			_la = _input.LA(1);
			if (_la==T__4 || _la==REDEFINES) {
				{
				setState(302);
				_la = _input.LA(1);
				if ( !(_la==T__4 || _la==REDEFINES) ) {
				_errHandler.recoverInline(this);
				}
				else {
					if ( _input.LA(1)==Token.EOF ) matchedEOF = true;
					_errHandler.reportMatch(this);
					consume();
				}
				}
			}

			setState(306); 
			_errHandler.sync(this);
			_la = _input.LA(1);
			do {
				{
				{
				setState(305);
				((MetadataBodyUsageContext)_localctx).ownedRelationship = match(T__5);
				}
				}
				setState(308); 
				_errHandler.sync(this);
				_la = _input.LA(1);
			} while ( _la==T__5 );
			setState(311);
			_errHandler.sync(this);
			_la = _input.LA(1);
			if (_la==T__6) {
				{
				setState(310);
				match(T__6);
				}
			}

			setState(314);
			_errHandler.sync(this);
			_la = _input.LA(1);
			if ((((_la) & ~0x3f) == 0 && ((1L << _la) & 105555263750144L) != 0)) {
				{
				setState(313);
				valuePart();
				}
			}

			setState(316);
			metadataBody();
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
	public static class MetadataBodyUsageMemberContext extends ParserRuleContext {
		public MetadataBodyUsageContext ownedRelatedElement;
		public List<MetadataBodyUsageContext> metadataBodyUsage() {
			return getRuleContexts(MetadataBodyUsageContext.class);
		}
		public MetadataBodyUsageContext metadataBodyUsage(int i) {
			return getRuleContext(MetadataBodyUsageContext.class,i);
		}
		public MetadataBodyUsageMemberContext(ParserRuleContext parent, int invokingState) {
			super(parent, invokingState);
		}
		@Override public int getRuleIndex() { return RULE_metadataBodyUsageMember; }
		@Override
		public void enterRule(ParseTreeListener listener) {
			if ( listener instanceof SysmlParserListener ) ((SysmlParserListener)listener).enterMetadataBodyUsageMember(this);
		}
		@Override
		public void exitRule(ParseTreeListener listener) {
			if ( listener instanceof SysmlParserListener ) ((SysmlParserListener)listener).exitMetadataBodyUsageMember(this);
		}
		@Override
		public <T> T accept(ParseTreeVisitor<? extends T> visitor) {
			if ( visitor instanceof SysmlParserVisitor ) return ((SysmlParserVisitor<? extends T>)visitor).visitMetadataBodyUsageMember(this);
			else return visitor.visitChildren(this);
		}
	}

	public final MetadataBodyUsageMemberContext metadataBodyUsageMember() throws RecognitionException {
		MetadataBodyUsageMemberContext _localctx = new MetadataBodyUsageMemberContext(_ctx, getState());
		enterRule(_localctx, 32, RULE_metadataBodyUsageMember);
		try {
			int _alt;
			enterOuterAlt(_localctx, 1);
			{
			setState(319); 
			_errHandler.sync(this);
			_alt = 1;
			do {
				switch (_alt) {
				case 1:
					{
					{
					setState(318);
					((MetadataBodyUsageMemberContext)_localctx).ownedRelatedElement = metadataBodyUsage();
					}
					}
					break;
				default:
					throw new NoViableAltException(this);
				}
				setState(321); 
				_errHandler.sync(this);
				_alt = getInterpreter().adaptivePredict(_input,35,_ctx);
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
	public static class PrefixMetadataMemberContext extends ParserRuleContext {
		public PrefixMetadataUsageContext ownedRelatedElement;
		public List<PrefixMetadataUsageContext> prefixMetadataUsage() {
			return getRuleContexts(PrefixMetadataUsageContext.class);
		}
		public PrefixMetadataUsageContext prefixMetadataUsage(int i) {
			return getRuleContext(PrefixMetadataUsageContext.class,i);
		}
		public PrefixMetadataMemberContext(ParserRuleContext parent, int invokingState) {
			super(parent, invokingState);
		}
		@Override public int getRuleIndex() { return RULE_prefixMetadataMember; }
		@Override
		public void enterRule(ParseTreeListener listener) {
			if ( listener instanceof SysmlParserListener ) ((SysmlParserListener)listener).enterPrefixMetadataMember(this);
		}
		@Override
		public void exitRule(ParseTreeListener listener) {
			if ( listener instanceof SysmlParserListener ) ((SysmlParserListener)listener).exitPrefixMetadataMember(this);
		}
		@Override
		public <T> T accept(ParseTreeVisitor<? extends T> visitor) {
			if ( visitor instanceof SysmlParserVisitor ) return ((SysmlParserVisitor<? extends T>)visitor).visitPrefixMetadataMember(this);
			else return visitor.visitChildren(this);
		}
	}

	public final PrefixMetadataMemberContext prefixMetadataMember() throws RecognitionException {
		PrefixMetadataMemberContext _localctx = new PrefixMetadataMemberContext(_ctx, getState());
		enterRule(_localctx, 34, RULE_prefixMetadataMember);
		int _la;
		try {
			enterOuterAlt(_localctx, 1);
			{
			setState(323);
			match(T__7);
			setState(325); 
			_errHandler.sync(this);
			_la = _input.LA(1);
			do {
				{
				{
				setState(324);
				((PrefixMetadataMemberContext)_localctx).ownedRelatedElement = prefixMetadataUsage();
				}
				}
				setState(327); 
				_errHandler.sync(this);
				_la = _input.LA(1);
			} while ( _la==UNRESTRICTED_NAME || _la==ID );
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
	public static class PrefixMetadataUsageContext extends ParserRuleContext {
		public MetadataTypingContext ownedRelationship;
		public List<MetadataTypingContext> metadataTyping() {
			return getRuleContexts(MetadataTypingContext.class);
		}
		public MetadataTypingContext metadataTyping(int i) {
			return getRuleContext(MetadataTypingContext.class,i);
		}
		public PrefixMetadataUsageContext(ParserRuleContext parent, int invokingState) {
			super(parent, invokingState);
		}
		@Override public int getRuleIndex() { return RULE_prefixMetadataUsage; }
		@Override
		public void enterRule(ParseTreeListener listener) {
			if ( listener instanceof SysmlParserListener ) ((SysmlParserListener)listener).enterPrefixMetadataUsage(this);
		}
		@Override
		public void exitRule(ParseTreeListener listener) {
			if ( listener instanceof SysmlParserListener ) ((SysmlParserListener)listener).exitPrefixMetadataUsage(this);
		}
		@Override
		public <T> T accept(ParseTreeVisitor<? extends T> visitor) {
			if ( visitor instanceof SysmlParserVisitor ) return ((SysmlParserVisitor<? extends T>)visitor).visitPrefixMetadataUsage(this);
			else return visitor.visitChildren(this);
		}
	}

	public final PrefixMetadataUsageContext prefixMetadataUsage() throws RecognitionException {
		PrefixMetadataUsageContext _localctx = new PrefixMetadataUsageContext(_ctx, getState());
		enterRule(_localctx, 36, RULE_prefixMetadataUsage);
		try {
			int _alt;
			enterOuterAlt(_localctx, 1);
			{
			setState(330); 
			_errHandler.sync(this);
			_alt = 1;
			do {
				switch (_alt) {
				case 1:
					{
					{
					setState(329);
					((PrefixMetadataUsageContext)_localctx).ownedRelationship = metadataTyping();
					}
					}
					break;
				default:
					throw new NoViableAltException(this);
				}
				setState(332); 
				_errHandler.sync(this);
				_alt = getInterpreter().adaptivePredict(_input,37,_ctx);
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
	public static class UsageExtensionKeywordContext extends ParserRuleContext {
		public UsageExtensionKeywordContext(ParserRuleContext parent, int invokingState) {
			super(parent, invokingState);
		}
		@Override public int getRuleIndex() { return RULE_usageExtensionKeyword; }
		@Override
		public void enterRule(ParseTreeListener listener) {
			if ( listener instanceof SysmlParserListener ) ((SysmlParserListener)listener).enterUsageExtensionKeyword(this);
		}
		@Override
		public void exitRule(ParseTreeListener listener) {
			if ( listener instanceof SysmlParserListener ) ((SysmlParserListener)listener).exitUsageExtensionKeyword(this);
		}
		@Override
		public <T> T accept(ParseTreeVisitor<? extends T> visitor) {
			if ( visitor instanceof SysmlParserVisitor ) return ((SysmlParserVisitor<? extends T>)visitor).visitUsageExtensionKeyword(this);
			else return visitor.visitChildren(this);
		}
	}

	public final UsageExtensionKeywordContext usageExtensionKeyword() throws RecognitionException {
		UsageExtensionKeywordContext _localctx = new UsageExtensionKeywordContext(_ctx, getState());
		enterRule(_localctx, 38, RULE_usageExtensionKeyword);
		try {
			enterOuterAlt(_localctx, 1);
			{
			setState(334);
			match(T__8);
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
		public List<PackageMemberContext> packageMember() {
			return getRuleContexts(PackageMemberContext.class);
		}
		public PackageMemberContext packageMember(int i) {
			return getRuleContext(PackageMemberContext.class,i);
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
		enterRule(_localctx, 40, RULE_packageBodyElement);
		try {
			int _alt;
			enterOuterAlt(_localctx, 1);
			{
			setState(337); 
			_errHandler.sync(this);
			_alt = 1;
			do {
				switch (_alt) {
				case 1:
					{
					{
					setState(336);
					packageMember();
					}
					}
					break;
				default:
					throw new NoViableAltException(this);
				}
				setState(339); 
				_errHandler.sync(this);
				_alt = getInterpreter().adaptivePredict(_input,38,_ctx);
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
		enterRule(_localctx, 42, RULE_packageMember);
		try {
			int _alt;
			enterOuterAlt(_localctx, 1);
			{
			setState(341);
			memberPrefix();
			setState(344); 
			_errHandler.sync(this);
			_alt = 1;
			do {
				switch (_alt) {
				case 1:
					{
					setState(344);
					_errHandler.sync(this);
					switch ( getInterpreter().adaptivePredict(_input,39,_ctx) ) {
					case 1:
						{
						setState(342);
						definitionElement();
						}
						break;
					case 2:
						{
						setState(343);
						usageElement();
						}
						break;
					}
					}
					break;
				default:
					throw new NoViableAltException(this);
				}
				setState(346); 
				_errHandler.sync(this);
				_alt = getInterpreter().adaptivePredict(_input,40,_ctx);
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
		enterRule(_localctx, 44, RULE_package);
		try {
			enterOuterAlt(_localctx, 1);
			{
			setState(348);
			packageDeclaration();
			setState(349);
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
		enterRule(_localctx, 46, RULE_packageDeclaration);
		int _la;
		try {
			enterOuterAlt(_localctx, 1);
			{
			setState(351);
			match(PACKAGE);
			setState(353);
			_errHandler.sync(this);
			_la = _input.LA(1);
			if ((((_la) & ~0x3f) == 0 && ((1L << _la) & 17643725651968L) != 0)) {
				{
				setState(352);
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
		public TerminalNode LBRACE() { return getToken(SysmlParserParser.LBRACE, 0); }
		public PackageMemberContext packageMember() {
			return getRuleContext(PackageMemberContext.class,0);
		}
		public TerminalNode RBRACE() { return getToken(SysmlParserParser.RBRACE, 0); }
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
		enterRule(_localctx, 48, RULE_packageBody);
		try {
			setState(360);
			_errHandler.sync(this);
			switch (_input.LA(1)) {
			case SEMI:
				enterOuterAlt(_localctx, 1);
				{
				setState(355);
				match(SEMI);
				}
				break;
			case LBRACE:
				enterOuterAlt(_localctx, 2);
				{
				{
				setState(356);
				match(LBRACE);
				setState(357);
				packageMember();
				setState(358);
				match(RBRACE);
				}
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
	public static class DefinitionElementContext extends ParserRuleContext {
		public PackageContext package_() {
			return getRuleContext(PackageContext.class,0);
		}
		public PartDefinitionContext partDefinition() {
			return getRuleContext(PartDefinitionContext.class,0);
		}
		public EnumerationDefinitionContext enumerationDefinition() {
			return getRuleContext(EnumerationDefinitionContext.class,0);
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
		enterRule(_localctx, 50, RULE_definitionElement);
		try {
			setState(365);
			_errHandler.sync(this);
			switch (_input.LA(1)) {
			case PACKAGE:
				enterOuterAlt(_localctx, 1);
				{
				setState(362);
				package_();
				}
				break;
			case T__11:
			case PART:
				enterOuterAlt(_localctx, 2);
				{
				setState(363);
				partDefinition();
				}
				break;
			case ENUM:
				enterOuterAlt(_localctx, 3);
				{
				setState(364);
				enumerationDefinition();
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
	public static class UsageElementContext extends ParserRuleContext {
		public NonOccurrenceUsageElementContext nonOccurrenceUsageElement() {
			return getRuleContext(NonOccurrenceUsageElementContext.class,0);
		}
		public OccurrenceUsageElementContext occurrenceUsageElement() {
			return getRuleContext(OccurrenceUsageElementContext.class,0);
		}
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
		enterRule(_localctx, 52, RULE_usageElement);
		try {
			setState(369);
			_errHandler.sync(this);
			switch (_input.LA(1)) {
			case T__10:
			case ENUM:
				enterOuterAlt(_localctx, 1);
				{
				setState(367);
				nonOccurrenceUsageElement();
				}
				break;
			case T__12:
			case PART:
				enterOuterAlt(_localctx, 2);
				{
				setState(368);
				occurrenceUsageElement();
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
	public static class PartDefinitionContext extends ParserRuleContext {
		public OccurrenceDefinitionPrefixContext occurrenceDefinitionPrefix() {
			return getRuleContext(OccurrenceDefinitionPrefixContext.class,0);
		}
		public TerminalNode PART() { return getToken(SysmlParserParser.PART, 0); }
		public TerminalNode DEF() { return getToken(SysmlParserParser.DEF, 0); }
		public DefinitionContext definition() {
			return getRuleContext(DefinitionContext.class,0);
		}
		public PartDefinitionContext(ParserRuleContext parent, int invokingState) {
			super(parent, invokingState);
		}
		@Override public int getRuleIndex() { return RULE_partDefinition; }
		@Override
		public void enterRule(ParseTreeListener listener) {
			if ( listener instanceof SysmlParserListener ) ((SysmlParserListener)listener).enterPartDefinition(this);
		}
		@Override
		public void exitRule(ParseTreeListener listener) {
			if ( listener instanceof SysmlParserListener ) ((SysmlParserListener)listener).exitPartDefinition(this);
		}
		@Override
		public <T> T accept(ParseTreeVisitor<? extends T> visitor) {
			if ( visitor instanceof SysmlParserVisitor ) return ((SysmlParserVisitor<? extends T>)visitor).visitPartDefinition(this);
			else return visitor.visitChildren(this);
		}
	}

	public final PartDefinitionContext partDefinition() throws RecognitionException {
		PartDefinitionContext _localctx = new PartDefinitionContext(_ctx, getState());
		enterRule(_localctx, 54, RULE_partDefinition);
		try {
			enterOuterAlt(_localctx, 1);
			{
			setState(371);
			occurrenceDefinitionPrefix();
			setState(372);
			match(PART);
			setState(373);
			match(DEF);
			setState(374);
			definition();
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
	public static class PartUsageContext extends ParserRuleContext {
		public OccurrenceUsagePrefixContext occurrenceUsagePrefix() {
			return getRuleContext(OccurrenceUsagePrefixContext.class,0);
		}
		public PartUsageKeywordContext partUsageKeyword() {
			return getRuleContext(PartUsageKeywordContext.class,0);
		}
		public UsageContext usage() {
			return getRuleContext(UsageContext.class,0);
		}
		public PartUsageContext(ParserRuleContext parent, int invokingState) {
			super(parent, invokingState);
		}
		@Override public int getRuleIndex() { return RULE_partUsage; }
		@Override
		public void enterRule(ParseTreeListener listener) {
			if ( listener instanceof SysmlParserListener ) ((SysmlParserListener)listener).enterPartUsage(this);
		}
		@Override
		public void exitRule(ParseTreeListener listener) {
			if ( listener instanceof SysmlParserListener ) ((SysmlParserListener)listener).exitPartUsage(this);
		}
		@Override
		public <T> T accept(ParseTreeVisitor<? extends T> visitor) {
			if ( visitor instanceof SysmlParserVisitor ) return ((SysmlParserVisitor<? extends T>)visitor).visitPartUsage(this);
			else return visitor.visitChildren(this);
		}
	}

	public final PartUsageContext partUsage() throws RecognitionException {
		PartUsageContext _localctx = new PartUsageContext(_ctx, getState());
		enterRule(_localctx, 56, RULE_partUsage);
		try {
			enterOuterAlt(_localctx, 1);
			{
			setState(376);
			occurrenceUsagePrefix();
			setState(377);
			partUsageKeyword();
			setState(378);
			usage();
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
	public static class PartUsageKeywordContext extends ParserRuleContext {
		public TerminalNode PART() { return getToken(SysmlParserParser.PART, 0); }
		public PartUsageKeywordContext(ParserRuleContext parent, int invokingState) {
			super(parent, invokingState);
		}
		@Override public int getRuleIndex() { return RULE_partUsageKeyword; }
		@Override
		public void enterRule(ParseTreeListener listener) {
			if ( listener instanceof SysmlParserListener ) ((SysmlParserListener)listener).enterPartUsageKeyword(this);
		}
		@Override
		public void exitRule(ParseTreeListener listener) {
			if ( listener instanceof SysmlParserListener ) ((SysmlParserListener)listener).exitPartUsageKeyword(this);
		}
		@Override
		public <T> T accept(ParseTreeVisitor<? extends T> visitor) {
			if ( visitor instanceof SysmlParserVisitor ) return ((SysmlParserVisitor<? extends T>)visitor).visitPartUsageKeyword(this);
			else return visitor.visitChildren(this);
		}
	}

	public final PartUsageKeywordContext partUsageKeyword() throws RecognitionException {
		PartUsageKeywordContext _localctx = new PartUsageKeywordContext(_ctx, getState());
		enterRule(_localctx, 58, RULE_partUsageKeyword);
		try {
			enterOuterAlt(_localctx, 1);
			{
			setState(380);
			match(PART);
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
	public static class BasicDefinitionPrefixContext extends ParserRuleContext {
		public BasicDefinitionPrefixContext(ParserRuleContext parent, int invokingState) {
			super(parent, invokingState);
		}
		@Override public int getRuleIndex() { return RULE_basicDefinitionPrefix; }
		@Override
		public void enterRule(ParseTreeListener listener) {
			if ( listener instanceof SysmlParserListener ) ((SysmlParserListener)listener).enterBasicDefinitionPrefix(this);
		}
		@Override
		public void exitRule(ParseTreeListener listener) {
			if ( listener instanceof SysmlParserListener ) ((SysmlParserListener)listener).exitBasicDefinitionPrefix(this);
		}
		@Override
		public <T> T accept(ParseTreeVisitor<? extends T> visitor) {
			if ( visitor instanceof SysmlParserVisitor ) return ((SysmlParserVisitor<? extends T>)visitor).visitBasicDefinitionPrefix(this);
			else return visitor.visitChildren(this);
		}
	}

	public final BasicDefinitionPrefixContext basicDefinitionPrefix() throws RecognitionException {
		BasicDefinitionPrefixContext _localctx = new BasicDefinitionPrefixContext(_ctx, getState());
		enterRule(_localctx, 60, RULE_basicDefinitionPrefix);
		try {
			enterOuterAlt(_localctx, 1);
			{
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
	public static class DefinitionExtensionKeywordContext extends ParserRuleContext {
		public PrefixMetadataMemberContext ownedRelationship;
		public List<PrefixMetadataMemberContext> prefixMetadataMember() {
			return getRuleContexts(PrefixMetadataMemberContext.class);
		}
		public PrefixMetadataMemberContext prefixMetadataMember(int i) {
			return getRuleContext(PrefixMetadataMemberContext.class,i);
		}
		public DefinitionExtensionKeywordContext(ParserRuleContext parent, int invokingState) {
			super(parent, invokingState);
		}
		@Override public int getRuleIndex() { return RULE_definitionExtensionKeyword; }
		@Override
		public void enterRule(ParseTreeListener listener) {
			if ( listener instanceof SysmlParserListener ) ((SysmlParserListener)listener).enterDefinitionExtensionKeyword(this);
		}
		@Override
		public void exitRule(ParseTreeListener listener) {
			if ( listener instanceof SysmlParserListener ) ((SysmlParserListener)listener).exitDefinitionExtensionKeyword(this);
		}
		@Override
		public <T> T accept(ParseTreeVisitor<? extends T> visitor) {
			if ( visitor instanceof SysmlParserVisitor ) return ((SysmlParserVisitor<? extends T>)visitor).visitDefinitionExtensionKeyword(this);
			else return visitor.visitChildren(this);
		}
	}

	public final DefinitionExtensionKeywordContext definitionExtensionKeyword() throws RecognitionException {
		DefinitionExtensionKeywordContext _localctx = new DefinitionExtensionKeywordContext(_ctx, getState());
		enterRule(_localctx, 62, RULE_definitionExtensionKeyword);
		try {
			int _alt;
			enterOuterAlt(_localctx, 1);
			{
			setState(385); 
			_errHandler.sync(this);
			_alt = 1;
			do {
				switch (_alt) {
				case 1:
					{
					{
					setState(384);
					((DefinitionExtensionKeywordContext)_localctx).ownedRelationship = prefixMetadataMember();
					}
					}
					break;
				default:
					throw new NoViableAltException(this);
				}
				setState(387); 
				_errHandler.sync(this);
				_alt = getInterpreter().adaptivePredict(_input,45,_ctx);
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
	public static class DefinitionPrefixContext extends ParserRuleContext {
		public BasicDefinitionPrefixContext basicDefinitionPrefix() {
			return getRuleContext(BasicDefinitionPrefixContext.class,0);
		}
		public List<DefinitionExtensionKeywordContext> definitionExtensionKeyword() {
			return getRuleContexts(DefinitionExtensionKeywordContext.class);
		}
		public DefinitionExtensionKeywordContext definitionExtensionKeyword(int i) {
			return getRuleContext(DefinitionExtensionKeywordContext.class,i);
		}
		public DefinitionPrefixContext(ParserRuleContext parent, int invokingState) {
			super(parent, invokingState);
		}
		@Override public int getRuleIndex() { return RULE_definitionPrefix; }
		@Override
		public void enterRule(ParseTreeListener listener) {
			if ( listener instanceof SysmlParserListener ) ((SysmlParserListener)listener).enterDefinitionPrefix(this);
		}
		@Override
		public void exitRule(ParseTreeListener listener) {
			if ( listener instanceof SysmlParserListener ) ((SysmlParserListener)listener).exitDefinitionPrefix(this);
		}
		@Override
		public <T> T accept(ParseTreeVisitor<? extends T> visitor) {
			if ( visitor instanceof SysmlParserVisitor ) return ((SysmlParserVisitor<? extends T>)visitor).visitDefinitionPrefix(this);
			else return visitor.visitChildren(this);
		}
	}

	public final DefinitionPrefixContext definitionPrefix() throws RecognitionException {
		DefinitionPrefixContext _localctx = new DefinitionPrefixContext(_ctx, getState());
		enterRule(_localctx, 64, RULE_definitionPrefix);
		int _la;
		try {
			enterOuterAlt(_localctx, 1);
			{
			setState(390);
			_errHandler.sync(this);
			switch ( getInterpreter().adaptivePredict(_input,46,_ctx) ) {
			case 1:
				{
				setState(389);
				basicDefinitionPrefix();
				}
				break;
			}
			setState(395);
			_errHandler.sync(this);
			_la = _input.LA(1);
			while (_la==T__7) {
				{
				{
				setState(392);
				definitionExtensionKeyword();
				}
				}
				setState(397);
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
	public static class DefinitionContext extends ParserRuleContext {
		public DefinitionDeclarationContext definitionDeclaration() {
			return getRuleContext(DefinitionDeclarationContext.class,0);
		}
		public DefinitionBodyContext definitionBody() {
			return getRuleContext(DefinitionBodyContext.class,0);
		}
		public DefinitionContext(ParserRuleContext parent, int invokingState) {
			super(parent, invokingState);
		}
		@Override public int getRuleIndex() { return RULE_definition; }
		@Override
		public void enterRule(ParseTreeListener listener) {
			if ( listener instanceof SysmlParserListener ) ((SysmlParserListener)listener).enterDefinition(this);
		}
		@Override
		public void exitRule(ParseTreeListener listener) {
			if ( listener instanceof SysmlParserListener ) ((SysmlParserListener)listener).exitDefinition(this);
		}
		@Override
		public <T> T accept(ParseTreeVisitor<? extends T> visitor) {
			if ( visitor instanceof SysmlParserVisitor ) return ((SysmlParserVisitor<? extends T>)visitor).visitDefinition(this);
			else return visitor.visitChildren(this);
		}
	}

	public final DefinitionContext definition() throws RecognitionException {
		DefinitionContext _localctx = new DefinitionContext(_ctx, getState());
		enterRule(_localctx, 66, RULE_definition);
		try {
			enterOuterAlt(_localctx, 1);
			{
			setState(398);
			definitionDeclaration();
			setState(399);
			definitionBody();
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
	public static class DefinitionDeclarationContext extends ParserRuleContext {
		public IdentificationContext identification() {
			return getRuleContext(IdentificationContext.class,0);
		}
		public DefinitionDeclarationContext(ParserRuleContext parent, int invokingState) {
			super(parent, invokingState);
		}
		@Override public int getRuleIndex() { return RULE_definitionDeclaration; }
		@Override
		public void enterRule(ParseTreeListener listener) {
			if ( listener instanceof SysmlParserListener ) ((SysmlParserListener)listener).enterDefinitionDeclaration(this);
		}
		@Override
		public void exitRule(ParseTreeListener listener) {
			if ( listener instanceof SysmlParserListener ) ((SysmlParserListener)listener).exitDefinitionDeclaration(this);
		}
		@Override
		public <T> T accept(ParseTreeVisitor<? extends T> visitor) {
			if ( visitor instanceof SysmlParserVisitor ) return ((SysmlParserVisitor<? extends T>)visitor).visitDefinitionDeclaration(this);
			else return visitor.visitChildren(this);
		}
	}

	public final DefinitionDeclarationContext definitionDeclaration() throws RecognitionException {
		DefinitionDeclarationContext _localctx = new DefinitionDeclarationContext(_ctx, getState());
		enterRule(_localctx, 68, RULE_definitionDeclaration);
		int _la;
		try {
			enterOuterAlt(_localctx, 1);
			{
			setState(402);
			_errHandler.sync(this);
			_la = _input.LA(1);
			if ((((_la) & ~0x3f) == 0 && ((1L << _la) & 17643725651968L) != 0)) {
				{
				setState(401);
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
	public static class DefinitionBodyContext extends ParserRuleContext {
		public TerminalNode SEMI() { return getToken(SysmlParserParser.SEMI, 0); }
		public DefinitionBodyContext(ParserRuleContext parent, int invokingState) {
			super(parent, invokingState);
		}
		@Override public int getRuleIndex() { return RULE_definitionBody; }
		@Override
		public void enterRule(ParseTreeListener listener) {
			if ( listener instanceof SysmlParserListener ) ((SysmlParserListener)listener).enterDefinitionBody(this);
		}
		@Override
		public void exitRule(ParseTreeListener listener) {
			if ( listener instanceof SysmlParserListener ) ((SysmlParserListener)listener).exitDefinitionBody(this);
		}
		@Override
		public <T> T accept(ParseTreeVisitor<? extends T> visitor) {
			if ( visitor instanceof SysmlParserVisitor ) return ((SysmlParserVisitor<? extends T>)visitor).visitDefinitionBody(this);
			else return visitor.visitChildren(this);
		}
	}

	public final DefinitionBodyContext definitionBody() throws RecognitionException {
		DefinitionBodyContext _localctx = new DefinitionBodyContext(_ctx, getState());
		enterRule(_localctx, 70, RULE_definitionBody);
		try {
			enterOuterAlt(_localctx, 1);
			{
			setState(404);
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
	public static class DefinitionMemberContext extends ParserRuleContext {
		public DefinitionElementContext ownedRelatedElement;
		public MemberPrefixContext memberPrefix() {
			return getRuleContext(MemberPrefixContext.class,0);
		}
		public List<DefinitionElementContext> definitionElement() {
			return getRuleContexts(DefinitionElementContext.class);
		}
		public DefinitionElementContext definitionElement(int i) {
			return getRuleContext(DefinitionElementContext.class,i);
		}
		public DefinitionMemberContext(ParserRuleContext parent, int invokingState) {
			super(parent, invokingState);
		}
		@Override public int getRuleIndex() { return RULE_definitionMember; }
		@Override
		public void enterRule(ParseTreeListener listener) {
			if ( listener instanceof SysmlParserListener ) ((SysmlParserListener)listener).enterDefinitionMember(this);
		}
		@Override
		public void exitRule(ParseTreeListener listener) {
			if ( listener instanceof SysmlParserListener ) ((SysmlParserListener)listener).exitDefinitionMember(this);
		}
		@Override
		public <T> T accept(ParseTreeVisitor<? extends T> visitor) {
			if ( visitor instanceof SysmlParserVisitor ) return ((SysmlParserVisitor<? extends T>)visitor).visitDefinitionMember(this);
			else return visitor.visitChildren(this);
		}
	}

	public final DefinitionMemberContext definitionMember() throws RecognitionException {
		DefinitionMemberContext _localctx = new DefinitionMemberContext(_ctx, getState());
		enterRule(_localctx, 72, RULE_definitionMember);
		int _la;
		try {
			enterOuterAlt(_localctx, 1);
			{
			setState(406);
			memberPrefix();
			setState(410);
			_errHandler.sync(this);
			_la = _input.LA(1);
			while ((((_la) & ~0x3f) == 0 && ((1L << _la) & 4303884288L) != 0)) {
				{
				{
				setState(407);
				((DefinitionMemberContext)_localctx).ownedRelatedElement = definitionElement();
				}
				}
				setState(412);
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
	public static class UsageContext extends ParserRuleContext {
		public UsageCompletionContext usageCompletion() {
			return getRuleContext(UsageCompletionContext.class,0);
		}
		public UsageDeclarationContext usageDeclaration() {
			return getRuleContext(UsageDeclarationContext.class,0);
		}
		public UsageContext(ParserRuleContext parent, int invokingState) {
			super(parent, invokingState);
		}
		@Override public int getRuleIndex() { return RULE_usage; }
		@Override
		public void enterRule(ParseTreeListener listener) {
			if ( listener instanceof SysmlParserListener ) ((SysmlParserListener)listener).enterUsage(this);
		}
		@Override
		public void exitRule(ParseTreeListener listener) {
			if ( listener instanceof SysmlParserListener ) ((SysmlParserListener)listener).exitUsage(this);
		}
		@Override
		public <T> T accept(ParseTreeVisitor<? extends T> visitor) {
			if ( visitor instanceof SysmlParserVisitor ) return ((SysmlParserVisitor<? extends T>)visitor).visitUsage(this);
			else return visitor.visitChildren(this);
		}
	}

	public final UsageContext usage() throws RecognitionException {
		UsageContext _localctx = new UsageContext(_ctx, getState());
		enterRule(_localctx, 74, RULE_usage);
		int _la;
		try {
			enterOuterAlt(_localctx, 1);
			{
			setState(414);
			_errHandler.sync(this);
			_la = _input.LA(1);
			if ((((_la) & ~0x3f) == 0 && ((1L << _la) & 17643725651968L) != 0)) {
				{
				setState(413);
				usageDeclaration();
				}
			}

			setState(416);
			usageCompletion();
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
	public static class UsageDeclarationContext extends ParserRuleContext {
		public FeatureDeclarationContext featureDeclaration() {
			return getRuleContext(FeatureDeclarationContext.class,0);
		}
		public UsageDeclarationContext(ParserRuleContext parent, int invokingState) {
			super(parent, invokingState);
		}
		@Override public int getRuleIndex() { return RULE_usageDeclaration; }
		@Override
		public void enterRule(ParseTreeListener listener) {
			if ( listener instanceof SysmlParserListener ) ((SysmlParserListener)listener).enterUsageDeclaration(this);
		}
		@Override
		public void exitRule(ParseTreeListener listener) {
			if ( listener instanceof SysmlParserListener ) ((SysmlParserListener)listener).exitUsageDeclaration(this);
		}
		@Override
		public <T> T accept(ParseTreeVisitor<? extends T> visitor) {
			if ( visitor instanceof SysmlParserVisitor ) return ((SysmlParserVisitor<? extends T>)visitor).visitUsageDeclaration(this);
			else return visitor.visitChildren(this);
		}
	}

	public final UsageDeclarationContext usageDeclaration() throws RecognitionException {
		UsageDeclarationContext _localctx = new UsageDeclarationContext(_ctx, getState());
		enterRule(_localctx, 76, RULE_usageDeclaration);
		try {
			enterOuterAlt(_localctx, 1);
			{
			setState(418);
			featureDeclaration();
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
	public static class UsageCompletionContext extends ParserRuleContext {
		public UsageBodyContext usageBody() {
			return getRuleContext(UsageBodyContext.class,0);
		}
		public ValuePartContext valuePart() {
			return getRuleContext(ValuePartContext.class,0);
		}
		public UsageCompletionContext(ParserRuleContext parent, int invokingState) {
			super(parent, invokingState);
		}
		@Override public int getRuleIndex() { return RULE_usageCompletion; }
		@Override
		public void enterRule(ParseTreeListener listener) {
			if ( listener instanceof SysmlParserListener ) ((SysmlParserListener)listener).enterUsageCompletion(this);
		}
		@Override
		public void exitRule(ParseTreeListener listener) {
			if ( listener instanceof SysmlParserListener ) ((SysmlParserListener)listener).exitUsageCompletion(this);
		}
		@Override
		public <T> T accept(ParseTreeVisitor<? extends T> visitor) {
			if ( visitor instanceof SysmlParserVisitor ) return ((SysmlParserVisitor<? extends T>)visitor).visitUsageCompletion(this);
			else return visitor.visitChildren(this);
		}
	}

	public final UsageCompletionContext usageCompletion() throws RecognitionException {
		UsageCompletionContext _localctx = new UsageCompletionContext(_ctx, getState());
		enterRule(_localctx, 78, RULE_usageCompletion);
		int _la;
		try {
			enterOuterAlt(_localctx, 1);
			{
			setState(421);
			_errHandler.sync(this);
			_la = _input.LA(1);
			if ((((_la) & ~0x3f) == 0 && ((1L << _la) & 105555263750144L) != 0)) {
				{
				setState(420);
				valuePart();
				}
			}

			setState(423);
			usageBody();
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
	public static class UsageBodyContext extends ParserRuleContext {
		public DefinitionBodyContext definitionBody() {
			return getRuleContext(DefinitionBodyContext.class,0);
		}
		public UsageBodyContext(ParserRuleContext parent, int invokingState) {
			super(parent, invokingState);
		}
		@Override public int getRuleIndex() { return RULE_usageBody; }
		@Override
		public void enterRule(ParseTreeListener listener) {
			if ( listener instanceof SysmlParserListener ) ((SysmlParserListener)listener).enterUsageBody(this);
		}
		@Override
		public void exitRule(ParseTreeListener listener) {
			if ( listener instanceof SysmlParserListener ) ((SysmlParserListener)listener).exitUsageBody(this);
		}
		@Override
		public <T> T accept(ParseTreeVisitor<? extends T> visitor) {
			if ( visitor instanceof SysmlParserVisitor ) return ((SysmlParserVisitor<? extends T>)visitor).visitUsageBody(this);
			else return visitor.visitChildren(this);
		}
	}

	public final UsageBodyContext usageBody() throws RecognitionException {
		UsageBodyContext _localctx = new UsageBodyContext(_ctx, getState());
		enterRule(_localctx, 80, RULE_usageBody);
		try {
			enterOuterAlt(_localctx, 1);
			{
			setState(425);
			definitionBody();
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
	public static class ValuePartContext extends ParserRuleContext {
		public FeatureValueContext featureValue() {
			return getRuleContext(FeatureValueContext.class,0);
		}
		public ValuePartContext(ParserRuleContext parent, int invokingState) {
			super(parent, invokingState);
		}
		@Override public int getRuleIndex() { return RULE_valuePart; }
		@Override
		public void enterRule(ParseTreeListener listener) {
			if ( listener instanceof SysmlParserListener ) ((SysmlParserListener)listener).enterValuePart(this);
		}
		@Override
		public void exitRule(ParseTreeListener listener) {
			if ( listener instanceof SysmlParserListener ) ((SysmlParserListener)listener).exitValuePart(this);
		}
		@Override
		public <T> T accept(ParseTreeVisitor<? extends T> visitor) {
			if ( visitor instanceof SysmlParserVisitor ) return ((SysmlParserVisitor<? extends T>)visitor).visitValuePart(this);
			else return visitor.visitChildren(this);
		}
	}

	public final ValuePartContext valuePart() throws RecognitionException {
		ValuePartContext _localctx = new ValuePartContext(_ctx, getState());
		enterRule(_localctx, 82, RULE_valuePart);
		try {
			enterOuterAlt(_localctx, 1);
			{
			setState(427);
			featureValue();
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
	public static class FeatureValueContext extends ParserRuleContext {
		public OwnedExpressionContext ownedExpression() {
			return getRuleContext(OwnedExpressionContext.class,0);
		}
		public TerminalNode EQL() { return getToken(SysmlParserParser.EQL, 0); }
		public TerminalNode ASSIGN() { return getToken(SysmlParserParser.ASSIGN, 0); }
		public TerminalNode DEFAULT() { return getToken(SysmlParserParser.DEFAULT, 0); }
		public FeatureValueContext(ParserRuleContext parent, int invokingState) {
			super(parent, invokingState);
		}
		@Override public int getRuleIndex() { return RULE_featureValue; }
		@Override
		public void enterRule(ParseTreeListener listener) {
			if ( listener instanceof SysmlParserListener ) ((SysmlParserListener)listener).enterFeatureValue(this);
		}
		@Override
		public void exitRule(ParseTreeListener listener) {
			if ( listener instanceof SysmlParserListener ) ((SysmlParserListener)listener).exitFeatureValue(this);
		}
		@Override
		public <T> T accept(ParseTreeVisitor<? extends T> visitor) {
			if ( visitor instanceof SysmlParserVisitor ) return ((SysmlParserVisitor<? extends T>)visitor).visitFeatureValue(this);
			else return visitor.visitChildren(this);
		}
	}

	public final FeatureValueContext featureValue() throws RecognitionException {
		FeatureValueContext _localctx = new FeatureValueContext(_ctx, getState());
		enterRule(_localctx, 84, RULE_featureValue);
		int _la;
		try {
			enterOuterAlt(_localctx, 1);
			{
			setState(433);
			_errHandler.sync(this);
			switch (_input.LA(1)) {
			case EQL:
				{
				setState(429);
				match(EQL);
				}
				break;
			case ASSIGN:
				{
				setState(430);
				match(ASSIGN);
				}
				break;
			case DEFAULT:
				{
				setState(431);
				match(DEFAULT);
				setState(432);
				_la = _input.LA(1);
				if ( !(_la==EQL || _la==ASSIGN) ) {
				_errHandler.recoverInline(this);
				}
				else {
					if ( _input.LA(1)==Token.EOF ) matchedEOF = true;
					_errHandler.reportMatch(this);
					consume();
				}
				}
				break;
			default:
				throw new NoViableAltException(this);
			}
			setState(435);
			ownedExpression();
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
	public static class PortDefKeywordContext extends ParserRuleContext {
		public TerminalNode PORT() { return getToken(SysmlParserParser.PORT, 0); }
		public TerminalNode DEF() { return getToken(SysmlParserParser.DEF, 0); }
		public PortDefKeywordContext(ParserRuleContext parent, int invokingState) {
			super(parent, invokingState);
		}
		@Override public int getRuleIndex() { return RULE_portDefKeyword; }
		@Override
		public void enterRule(ParseTreeListener listener) {
			if ( listener instanceof SysmlParserListener ) ((SysmlParserListener)listener).enterPortDefKeyword(this);
		}
		@Override
		public void exitRule(ParseTreeListener listener) {
			if ( listener instanceof SysmlParserListener ) ((SysmlParserListener)listener).exitPortDefKeyword(this);
		}
		@Override
		public <T> T accept(ParseTreeVisitor<? extends T> visitor) {
			if ( visitor instanceof SysmlParserVisitor ) return ((SysmlParserVisitor<? extends T>)visitor).visitPortDefKeyword(this);
			else return visitor.visitChildren(this);
		}
	}

	public final PortDefKeywordContext portDefKeyword() throws RecognitionException {
		PortDefKeywordContext _localctx = new PortDefKeywordContext(_ctx, getState());
		enterRule(_localctx, 86, RULE_portDefKeyword);
		try {
			enterOuterAlt(_localctx, 1);
			{
			setState(437);
			match(PORT);
			setState(438);
			match(DEF);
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
	public static class PortDefinitionContext extends ParserRuleContext {
		public ConjugatedPortDefinitionMemberContext ownedRelationship;
		public DefinitionPrefixContext definitionPrefix() {
			return getRuleContext(DefinitionPrefixContext.class,0);
		}
		public PortDefKeywordContext portDefKeyword() {
			return getRuleContext(PortDefKeywordContext.class,0);
		}
		public DefinitionContext definition() {
			return getRuleContext(DefinitionContext.class,0);
		}
		public List<ConjugatedPortDefinitionMemberContext> conjugatedPortDefinitionMember() {
			return getRuleContexts(ConjugatedPortDefinitionMemberContext.class);
		}
		public ConjugatedPortDefinitionMemberContext conjugatedPortDefinitionMember(int i) {
			return getRuleContext(ConjugatedPortDefinitionMemberContext.class,i);
		}
		public PortDefinitionContext(ParserRuleContext parent, int invokingState) {
			super(parent, invokingState);
		}
		@Override public int getRuleIndex() { return RULE_portDefinition; }
		@Override
		public void enterRule(ParseTreeListener listener) {
			if ( listener instanceof SysmlParserListener ) ((SysmlParserListener)listener).enterPortDefinition(this);
		}
		@Override
		public void exitRule(ParseTreeListener listener) {
			if ( listener instanceof SysmlParserListener ) ((SysmlParserListener)listener).exitPortDefinition(this);
		}
		@Override
		public <T> T accept(ParseTreeVisitor<? extends T> visitor) {
			if ( visitor instanceof SysmlParserVisitor ) return ((SysmlParserVisitor<? extends T>)visitor).visitPortDefinition(this);
			else return visitor.visitChildren(this);
		}
	}

	public final PortDefinitionContext portDefinition() throws RecognitionException {
		PortDefinitionContext _localctx = new PortDefinitionContext(_ctx, getState());
		enterRule(_localctx, 88, RULE_portDefinition);
		int _la;
		try {
			enterOuterAlt(_localctx, 1);
			{
			setState(440);
			definitionPrefix();
			setState(441);
			portDefKeyword();
			setState(442);
			definition();
			setState(444); 
			_errHandler.sync(this);
			_la = _input.LA(1);
			do {
				{
				{
				setState(443);
				((PortDefinitionContext)_localctx).ownedRelationship = conjugatedPortDefinitionMember();
				}
				}
				setState(446); 
				_errHandler.sync(this);
				_la = _input.LA(1);
			} while ( _la==T__8 );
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
	public static class ConjugatedPortDefinitionMemberContext extends ParserRuleContext {
		public ConjugatedPortDefinitionContext ownedRelatedElement;
		public List<ConjugatedPortDefinitionContext> conjugatedPortDefinition() {
			return getRuleContexts(ConjugatedPortDefinitionContext.class);
		}
		public ConjugatedPortDefinitionContext conjugatedPortDefinition(int i) {
			return getRuleContext(ConjugatedPortDefinitionContext.class,i);
		}
		public ConjugatedPortDefinitionMemberContext(ParserRuleContext parent, int invokingState) {
			super(parent, invokingState);
		}
		@Override public int getRuleIndex() { return RULE_conjugatedPortDefinitionMember; }
		@Override
		public void enterRule(ParseTreeListener listener) {
			if ( listener instanceof SysmlParserListener ) ((SysmlParserListener)listener).enterConjugatedPortDefinitionMember(this);
		}
		@Override
		public void exitRule(ParseTreeListener listener) {
			if ( listener instanceof SysmlParserListener ) ((SysmlParserListener)listener).exitConjugatedPortDefinitionMember(this);
		}
		@Override
		public <T> T accept(ParseTreeVisitor<? extends T> visitor) {
			if ( visitor instanceof SysmlParserVisitor ) return ((SysmlParserVisitor<? extends T>)visitor).visitConjugatedPortDefinitionMember(this);
			else return visitor.visitChildren(this);
		}
	}

	public final ConjugatedPortDefinitionMemberContext conjugatedPortDefinitionMember() throws RecognitionException {
		ConjugatedPortDefinitionMemberContext _localctx = new ConjugatedPortDefinitionMemberContext(_ctx, getState());
		enterRule(_localctx, 90, RULE_conjugatedPortDefinitionMember);
		try {
			int _alt;
			enterOuterAlt(_localctx, 1);
			{
			setState(449); 
			_errHandler.sync(this);
			_alt = 1;
			do {
				switch (_alt) {
				case 1:
					{
					{
					setState(448);
					((ConjugatedPortDefinitionMemberContext)_localctx).ownedRelatedElement = conjugatedPortDefinition();
					}
					}
					break;
				default:
					throw new NoViableAltException(this);
				}
				setState(451); 
				_errHandler.sync(this);
				_alt = getInterpreter().adaptivePredict(_input,54,_ctx);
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
	public static class ConjugatedPortDefinitionContext extends ParserRuleContext {
		public PortConjugationContext ownedRelationship;
		public List<PortConjugationContext> portConjugation() {
			return getRuleContexts(PortConjugationContext.class);
		}
		public PortConjugationContext portConjugation(int i) {
			return getRuleContext(PortConjugationContext.class,i);
		}
		public ConjugatedPortDefinitionContext(ParserRuleContext parent, int invokingState) {
			super(parent, invokingState);
		}
		@Override public int getRuleIndex() { return RULE_conjugatedPortDefinition; }
		@Override
		public void enterRule(ParseTreeListener listener) {
			if ( listener instanceof SysmlParserListener ) ((SysmlParserListener)listener).enterConjugatedPortDefinition(this);
		}
		@Override
		public void exitRule(ParseTreeListener listener) {
			if ( listener instanceof SysmlParserListener ) ((SysmlParserListener)listener).exitConjugatedPortDefinition(this);
		}
		@Override
		public <T> T accept(ParseTreeVisitor<? extends T> visitor) {
			if ( visitor instanceof SysmlParserVisitor ) return ((SysmlParserVisitor<? extends T>)visitor).visitConjugatedPortDefinition(this);
			else return visitor.visitChildren(this);
		}
	}

	public final ConjugatedPortDefinitionContext conjugatedPortDefinition() throws RecognitionException {
		ConjugatedPortDefinitionContext _localctx = new ConjugatedPortDefinitionContext(_ctx, getState());
		enterRule(_localctx, 92, RULE_conjugatedPortDefinition);
		try {
			int _alt;
			enterOuterAlt(_localctx, 1);
			{
			setState(454); 
			_errHandler.sync(this);
			_alt = 1;
			do {
				switch (_alt) {
				case 1:
					{
					{
					setState(453);
					((ConjugatedPortDefinitionContext)_localctx).ownedRelationship = portConjugation();
					}
					}
					break;
				default:
					throw new NoViableAltException(this);
				}
				setState(456); 
				_errHandler.sync(this);
				_alt = getInterpreter().adaptivePredict(_input,55,_ctx);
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
	public static class PortConjugationContext extends ParserRuleContext {
		public PortConjugationContext(ParserRuleContext parent, int invokingState) {
			super(parent, invokingState);
		}
		@Override public int getRuleIndex() { return RULE_portConjugation; }
		@Override
		public void enterRule(ParseTreeListener listener) {
			if ( listener instanceof SysmlParserListener ) ((SysmlParserListener)listener).enterPortConjugation(this);
		}
		@Override
		public void exitRule(ParseTreeListener listener) {
			if ( listener instanceof SysmlParserListener ) ((SysmlParserListener)listener).exitPortConjugation(this);
		}
		@Override
		public <T> T accept(ParseTreeVisitor<? extends T> visitor) {
			if ( visitor instanceof SysmlParserVisitor ) return ((SysmlParserVisitor<? extends T>)visitor).visitPortConjugation(this);
			else return visitor.visitChildren(this);
		}
	}

	public final PortConjugationContext portConjugation() throws RecognitionException {
		PortConjugationContext _localctx = new PortConjugationContext(_ctx, getState());
		enterRule(_localctx, 94, RULE_portConjugation);
		try {
			enterOuterAlt(_localctx, 1);
			{
			setState(458);
			match(T__8);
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
	public static class ConjugatedPortTypingContext extends ParserRuleContext {
		public ConjugatedQualifiedNameContext conjugatedQualifiedName() {
			return getRuleContext(ConjugatedQualifiedNameContext.class,0);
		}
		public ConjugatedPortTypingContext(ParserRuleContext parent, int invokingState) {
			super(parent, invokingState);
		}
		@Override public int getRuleIndex() { return RULE_conjugatedPortTyping; }
		@Override
		public void enterRule(ParseTreeListener listener) {
			if ( listener instanceof SysmlParserListener ) ((SysmlParserListener)listener).enterConjugatedPortTyping(this);
		}
		@Override
		public void exitRule(ParseTreeListener listener) {
			if ( listener instanceof SysmlParserListener ) ((SysmlParserListener)listener).exitConjugatedPortTyping(this);
		}
		@Override
		public <T> T accept(ParseTreeVisitor<? extends T> visitor) {
			if ( visitor instanceof SysmlParserVisitor ) return ((SysmlParserVisitor<? extends T>)visitor).visitConjugatedPortTyping(this);
			else return visitor.visitChildren(this);
		}
	}

	public final ConjugatedPortTypingContext conjugatedPortTyping() throws RecognitionException {
		ConjugatedPortTypingContext _localctx = new ConjugatedPortTypingContext(_ctx, getState());
		enterRule(_localctx, 96, RULE_conjugatedPortTyping);
		try {
			enterOuterAlt(_localctx, 1);
			{
			setState(460);
			conjugatedQualifiedName();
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
	public static class ConjugatedQualifiedNameContext extends ParserRuleContext {
		public QualifiedNameContext qualifiedName() {
			return getRuleContext(QualifiedNameContext.class,0);
		}
		public ConjugatedQualifiedNameContext(ParserRuleContext parent, int invokingState) {
			super(parent, invokingState);
		}
		@Override public int getRuleIndex() { return RULE_conjugatedQualifiedName; }
		@Override
		public void enterRule(ParseTreeListener listener) {
			if ( listener instanceof SysmlParserListener ) ((SysmlParserListener)listener).enterConjugatedQualifiedName(this);
		}
		@Override
		public void exitRule(ParseTreeListener listener) {
			if ( listener instanceof SysmlParserListener ) ((SysmlParserListener)listener).exitConjugatedQualifiedName(this);
		}
		@Override
		public <T> T accept(ParseTreeVisitor<? extends T> visitor) {
			if ( visitor instanceof SysmlParserVisitor ) return ((SysmlParserVisitor<? extends T>)visitor).visitConjugatedQualifiedName(this);
			else return visitor.visitChildren(this);
		}
	}

	public final ConjugatedQualifiedNameContext conjugatedQualifiedName() throws RecognitionException {
		ConjugatedQualifiedNameContext _localctx = new ConjugatedQualifiedNameContext(_ctx, getState());
		enterRule(_localctx, 98, RULE_conjugatedQualifiedName);
		try {
			enterOuterAlt(_localctx, 1);
			{
			setState(462);
			match(T__9);
			setState(463);
			qualifiedName();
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
	public static class PortUsageKeywordContext extends ParserRuleContext {
		public TerminalNode PORT() { return getToken(SysmlParserParser.PORT, 0); }
		public PortUsageKeywordContext(ParserRuleContext parent, int invokingState) {
			super(parent, invokingState);
		}
		@Override public int getRuleIndex() { return RULE_portUsageKeyword; }
		@Override
		public void enterRule(ParseTreeListener listener) {
			if ( listener instanceof SysmlParserListener ) ((SysmlParserListener)listener).enterPortUsageKeyword(this);
		}
		@Override
		public void exitRule(ParseTreeListener listener) {
			if ( listener instanceof SysmlParserListener ) ((SysmlParserListener)listener).exitPortUsageKeyword(this);
		}
		@Override
		public <T> T accept(ParseTreeVisitor<? extends T> visitor) {
			if ( visitor instanceof SysmlParserVisitor ) return ((SysmlParserVisitor<? extends T>)visitor).visitPortUsageKeyword(this);
			else return visitor.visitChildren(this);
		}
	}

	public final PortUsageKeywordContext portUsageKeyword() throws RecognitionException {
		PortUsageKeywordContext _localctx = new PortUsageKeywordContext(_ctx, getState());
		enterRule(_localctx, 100, RULE_portUsageKeyword);
		try {
			enterOuterAlt(_localctx, 1);
			{
			setState(465);
			match(PORT);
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
	public static class PortUsageContext extends ParserRuleContext {
		public OccurrenceUsagePrefixContext occurrenceUsagePrefix() {
			return getRuleContext(OccurrenceUsagePrefixContext.class,0);
		}
		public PortUsageKeywordContext portUsageKeyword() {
			return getRuleContext(PortUsageKeywordContext.class,0);
		}
		public UsageContext usage() {
			return getRuleContext(UsageContext.class,0);
		}
		public PortUsageContext(ParserRuleContext parent, int invokingState) {
			super(parent, invokingState);
		}
		@Override public int getRuleIndex() { return RULE_portUsage; }
		@Override
		public void enterRule(ParseTreeListener listener) {
			if ( listener instanceof SysmlParserListener ) ((SysmlParserListener)listener).enterPortUsage(this);
		}
		@Override
		public void exitRule(ParseTreeListener listener) {
			if ( listener instanceof SysmlParserListener ) ((SysmlParserListener)listener).exitPortUsage(this);
		}
		@Override
		public <T> T accept(ParseTreeVisitor<? extends T> visitor) {
			if ( visitor instanceof SysmlParserVisitor ) return ((SysmlParserVisitor<? extends T>)visitor).visitPortUsage(this);
			else return visitor.visitChildren(this);
		}
	}

	public final PortUsageContext portUsage() throws RecognitionException {
		PortUsageContext _localctx = new PortUsageContext(_ctx, getState());
		enterRule(_localctx, 102, RULE_portUsage);
		try {
			enterOuterAlt(_localctx, 1);
			{
			setState(467);
			occurrenceUsagePrefix();
			setState(468);
			portUsageKeyword();
			setState(469);
			usage();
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
	public static class NonOccurrenceUsageElementContext extends ParserRuleContext {
		public EnumerationUsageContext enumerationUsage() {
			return getRuleContext(EnumerationUsageContext.class,0);
		}
		public NonOccurrenceUsageElementContext(ParserRuleContext parent, int invokingState) {
			super(parent, invokingState);
		}
		@Override public int getRuleIndex() { return RULE_nonOccurrenceUsageElement; }
		@Override
		public void enterRule(ParseTreeListener listener) {
			if ( listener instanceof SysmlParserListener ) ((SysmlParserListener)listener).enterNonOccurrenceUsageElement(this);
		}
		@Override
		public void exitRule(ParseTreeListener listener) {
			if ( listener instanceof SysmlParserListener ) ((SysmlParserListener)listener).exitNonOccurrenceUsageElement(this);
		}
		@Override
		public <T> T accept(ParseTreeVisitor<? extends T> visitor) {
			if ( visitor instanceof SysmlParserVisitor ) return ((SysmlParserVisitor<? extends T>)visitor).visitNonOccurrenceUsageElement(this);
			else return visitor.visitChildren(this);
		}
	}

	public final NonOccurrenceUsageElementContext nonOccurrenceUsageElement() throws RecognitionException {
		NonOccurrenceUsageElementContext _localctx = new NonOccurrenceUsageElementContext(_ctx, getState());
		enterRule(_localctx, 104, RULE_nonOccurrenceUsageElement);
		try {
			enterOuterAlt(_localctx, 1);
			{
			setState(471);
			enumerationUsage();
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
	public static class OccurrenceUsageElementContext extends ParserRuleContext {
		public StructureUsageElementContext structureUsageElement() {
			return getRuleContext(StructureUsageElementContext.class,0);
		}
		public OccurrenceUsageElementContext(ParserRuleContext parent, int invokingState) {
			super(parent, invokingState);
		}
		@Override public int getRuleIndex() { return RULE_occurrenceUsageElement; }
		@Override
		public void enterRule(ParseTreeListener listener) {
			if ( listener instanceof SysmlParserListener ) ((SysmlParserListener)listener).enterOccurrenceUsageElement(this);
		}
		@Override
		public void exitRule(ParseTreeListener listener) {
			if ( listener instanceof SysmlParserListener ) ((SysmlParserListener)listener).exitOccurrenceUsageElement(this);
		}
		@Override
		public <T> T accept(ParseTreeVisitor<? extends T> visitor) {
			if ( visitor instanceof SysmlParserVisitor ) return ((SysmlParserVisitor<? extends T>)visitor).visitOccurrenceUsageElement(this);
			else return visitor.visitChildren(this);
		}
	}

	public final OccurrenceUsageElementContext occurrenceUsageElement() throws RecognitionException {
		OccurrenceUsageElementContext _localctx = new OccurrenceUsageElementContext(_ctx, getState());
		enterRule(_localctx, 106, RULE_occurrenceUsageElement);
		try {
			enterOuterAlt(_localctx, 1);
			{
			setState(473);
			structureUsageElement();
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
	public static class StructureUsageElementContext extends ParserRuleContext {
		public PartUsageContext partUsage() {
			return getRuleContext(PartUsageContext.class,0);
		}
		public StructureUsageElementContext(ParserRuleContext parent, int invokingState) {
			super(parent, invokingState);
		}
		@Override public int getRuleIndex() { return RULE_structureUsageElement; }
		@Override
		public void enterRule(ParseTreeListener listener) {
			if ( listener instanceof SysmlParserListener ) ((SysmlParserListener)listener).enterStructureUsageElement(this);
		}
		@Override
		public void exitRule(ParseTreeListener listener) {
			if ( listener instanceof SysmlParserListener ) ((SysmlParserListener)listener).exitStructureUsageElement(this);
		}
		@Override
		public <T> T accept(ParseTreeVisitor<? extends T> visitor) {
			if ( visitor instanceof SysmlParserVisitor ) return ((SysmlParserVisitor<? extends T>)visitor).visitStructureUsageElement(this);
			else return visitor.visitChildren(this);
		}
	}

	public final StructureUsageElementContext structureUsageElement() throws RecognitionException {
		StructureUsageElementContext _localctx = new StructureUsageElementContext(_ctx, getState());
		enterRule(_localctx, 108, RULE_structureUsageElement);
		try {
			enterOuterAlt(_localctx, 1);
			{
			setState(475);
			partUsage();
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
	public static class EnumerationDefKeywordContext extends ParserRuleContext {
		public TerminalNode ENUM() { return getToken(SysmlParserParser.ENUM, 0); }
		public TerminalNode DEF() { return getToken(SysmlParserParser.DEF, 0); }
		public EnumerationDefKeywordContext(ParserRuleContext parent, int invokingState) {
			super(parent, invokingState);
		}
		@Override public int getRuleIndex() { return RULE_enumerationDefKeyword; }
		@Override
		public void enterRule(ParseTreeListener listener) {
			if ( listener instanceof SysmlParserListener ) ((SysmlParserListener)listener).enterEnumerationDefKeyword(this);
		}
		@Override
		public void exitRule(ParseTreeListener listener) {
			if ( listener instanceof SysmlParserListener ) ((SysmlParserListener)listener).exitEnumerationDefKeyword(this);
		}
		@Override
		public <T> T accept(ParseTreeVisitor<? extends T> visitor) {
			if ( visitor instanceof SysmlParserVisitor ) return ((SysmlParserVisitor<? extends T>)visitor).visitEnumerationDefKeyword(this);
			else return visitor.visitChildren(this);
		}
	}

	public final EnumerationDefKeywordContext enumerationDefKeyword() throws RecognitionException {
		EnumerationDefKeywordContext _localctx = new EnumerationDefKeywordContext(_ctx, getState());
		enterRule(_localctx, 110, RULE_enumerationDefKeyword);
		try {
			enterOuterAlt(_localctx, 1);
			{
			setState(477);
			match(ENUM);
			setState(478);
			match(DEF);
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
	public static class EnumerationUsageKeywordContext extends ParserRuleContext {
		public TerminalNode ENUM() { return getToken(SysmlParserParser.ENUM, 0); }
		public EnumerationUsageKeywordContext(ParserRuleContext parent, int invokingState) {
			super(parent, invokingState);
		}
		@Override public int getRuleIndex() { return RULE_enumerationUsageKeyword; }
		@Override
		public void enterRule(ParseTreeListener listener) {
			if ( listener instanceof SysmlParserListener ) ((SysmlParserListener)listener).enterEnumerationUsageKeyword(this);
		}
		@Override
		public void exitRule(ParseTreeListener listener) {
			if ( listener instanceof SysmlParserListener ) ((SysmlParserListener)listener).exitEnumerationUsageKeyword(this);
		}
		@Override
		public <T> T accept(ParseTreeVisitor<? extends T> visitor) {
			if ( visitor instanceof SysmlParserVisitor ) return ((SysmlParserVisitor<? extends T>)visitor).visitEnumerationUsageKeyword(this);
			else return visitor.visitChildren(this);
		}
	}

	public final EnumerationUsageKeywordContext enumerationUsageKeyword() throws RecognitionException {
		EnumerationUsageKeywordContext _localctx = new EnumerationUsageKeywordContext(_ctx, getState());
		enterRule(_localctx, 112, RULE_enumerationUsageKeyword);
		try {
			enterOuterAlt(_localctx, 1);
			{
			setState(480);
			match(ENUM);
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
	public static class EnumerationDefinitionContext extends ParserRuleContext {
		public EnumerationDefKeywordContext enumerationDefKeyword() {
			return getRuleContext(EnumerationDefKeywordContext.class,0);
		}
		public DefinitionDeclarationContext definitionDeclaration() {
			return getRuleContext(DefinitionDeclarationContext.class,0);
		}
		public EnumerationBodyContext enumerationBody() {
			return getRuleContext(EnumerationBodyContext.class,0);
		}
		public EnumerationDefinitionContext(ParserRuleContext parent, int invokingState) {
			super(parent, invokingState);
		}
		@Override public int getRuleIndex() { return RULE_enumerationDefinition; }
		@Override
		public void enterRule(ParseTreeListener listener) {
			if ( listener instanceof SysmlParserListener ) ((SysmlParserListener)listener).enterEnumerationDefinition(this);
		}
		@Override
		public void exitRule(ParseTreeListener listener) {
			if ( listener instanceof SysmlParserListener ) ((SysmlParserListener)listener).exitEnumerationDefinition(this);
		}
		@Override
		public <T> T accept(ParseTreeVisitor<? extends T> visitor) {
			if ( visitor instanceof SysmlParserVisitor ) return ((SysmlParserVisitor<? extends T>)visitor).visitEnumerationDefinition(this);
			else return visitor.visitChildren(this);
		}
	}

	public final EnumerationDefinitionContext enumerationDefinition() throws RecognitionException {
		EnumerationDefinitionContext _localctx = new EnumerationDefinitionContext(_ctx, getState());
		enterRule(_localctx, 114, RULE_enumerationDefinition);
		try {
			enterOuterAlt(_localctx, 1);
			{
			setState(482);
			enumerationDefKeyword();
			setState(483);
			definitionDeclaration();
			setState(484);
			enumerationBody();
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
	public static class EnumerationBodyContext extends ParserRuleContext {
		public TerminalNode SEMI() { return getToken(SysmlParserParser.SEMI, 0); }
		public TerminalNode LBRACE() { return getToken(SysmlParserParser.LBRACE, 0); }
		public TerminalNode RBRACE() { return getToken(SysmlParserParser.RBRACE, 0); }
		public List<EnumerationUsageMemberContext> enumerationUsageMember() {
			return getRuleContexts(EnumerationUsageMemberContext.class);
		}
		public EnumerationUsageMemberContext enumerationUsageMember(int i) {
			return getRuleContext(EnumerationUsageMemberContext.class,i);
		}
		public EnumerationBodyContext(ParserRuleContext parent, int invokingState) {
			super(parent, invokingState);
		}
		@Override public int getRuleIndex() { return RULE_enumerationBody; }
		@Override
		public void enterRule(ParseTreeListener listener) {
			if ( listener instanceof SysmlParserListener ) ((SysmlParserListener)listener).enterEnumerationBody(this);
		}
		@Override
		public void exitRule(ParseTreeListener listener) {
			if ( listener instanceof SysmlParserListener ) ((SysmlParserListener)listener).exitEnumerationBody(this);
		}
		@Override
		public <T> T accept(ParseTreeVisitor<? extends T> visitor) {
			if ( visitor instanceof SysmlParserVisitor ) return ((SysmlParserVisitor<? extends T>)visitor).visitEnumerationBody(this);
			else return visitor.visitChildren(this);
		}
	}

	public final EnumerationBodyContext enumerationBody() throws RecognitionException {
		EnumerationBodyContext _localctx = new EnumerationBodyContext(_ctx, getState());
		enterRule(_localctx, 116, RULE_enumerationBody);
		int _la;
		try {
			setState(495);
			_errHandler.sync(this);
			switch (_input.LA(1)) {
			case SEMI:
				enterOuterAlt(_localctx, 1);
				{
				setState(486);
				match(SEMI);
				}
				break;
			case LBRACE:
				enterOuterAlt(_localctx, 2);
				{
				setState(487);
				match(LBRACE);
				setState(491);
				_errHandler.sync(this);
				_la = _input.LA(1);
				while ((((_la) & ~0x3f) == 0 && ((1L << _la) & 124302796455936L) != 0)) {
					{
					{
					setState(488);
					enumerationUsageMember();
					}
					}
					setState(493);
					_errHandler.sync(this);
					_la = _input.LA(1);
				}
				setState(494);
				match(RBRACE);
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
	public static class EnumerationUsageMemberContext extends ParserRuleContext {
		public MemberPrefixContext memberPrefix() {
			return getRuleContext(MemberPrefixContext.class,0);
		}
		public EnumeratedValueContext enumeratedValue() {
			return getRuleContext(EnumeratedValueContext.class,0);
		}
		public EnumerationUsageMemberContext(ParserRuleContext parent, int invokingState) {
			super(parent, invokingState);
		}
		@Override public int getRuleIndex() { return RULE_enumerationUsageMember; }
		@Override
		public void enterRule(ParseTreeListener listener) {
			if ( listener instanceof SysmlParserListener ) ((SysmlParserListener)listener).enterEnumerationUsageMember(this);
		}
		@Override
		public void exitRule(ParseTreeListener listener) {
			if ( listener instanceof SysmlParserListener ) ((SysmlParserListener)listener).exitEnumerationUsageMember(this);
		}
		@Override
		public <T> T accept(ParseTreeVisitor<? extends T> visitor) {
			if ( visitor instanceof SysmlParserVisitor ) return ((SysmlParserVisitor<? extends T>)visitor).visitEnumerationUsageMember(this);
			else return visitor.visitChildren(this);
		}
	}

	public final EnumerationUsageMemberContext enumerationUsageMember() throws RecognitionException {
		EnumerationUsageMemberContext _localctx = new EnumerationUsageMemberContext(_ctx, getState());
		enterRule(_localctx, 118, RULE_enumerationUsageMember);
		try {
			enterOuterAlt(_localctx, 1);
			{
			setState(497);
			memberPrefix();
			setState(498);
			enumeratedValue();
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
	public static class EnumeratedValueContext extends ParserRuleContext {
		public UsageContext usage() {
			return getRuleContext(UsageContext.class,0);
		}
		public EnumerationUsageKeywordContext enumerationUsageKeyword() {
			return getRuleContext(EnumerationUsageKeywordContext.class,0);
		}
		public EnumeratedValueContext(ParserRuleContext parent, int invokingState) {
			super(parent, invokingState);
		}
		@Override public int getRuleIndex() { return RULE_enumeratedValue; }
		@Override
		public void enterRule(ParseTreeListener listener) {
			if ( listener instanceof SysmlParserListener ) ((SysmlParserListener)listener).enterEnumeratedValue(this);
		}
		@Override
		public void exitRule(ParseTreeListener listener) {
			if ( listener instanceof SysmlParserListener ) ((SysmlParserListener)listener).exitEnumeratedValue(this);
		}
		@Override
		public <T> T accept(ParseTreeVisitor<? extends T> visitor) {
			if ( visitor instanceof SysmlParserVisitor ) return ((SysmlParserVisitor<? extends T>)visitor).visitEnumeratedValue(this);
			else return visitor.visitChildren(this);
		}
	}

	public final EnumeratedValueContext enumeratedValue() throws RecognitionException {
		EnumeratedValueContext _localctx = new EnumeratedValueContext(_ctx, getState());
		enterRule(_localctx, 120, RULE_enumeratedValue);
		int _la;
		try {
			enterOuterAlt(_localctx, 1);
			{
			setState(501);
			_errHandler.sync(this);
			_la = _input.LA(1);
			if (_la==ENUM) {
				{
				setState(500);
				enumerationUsageKeyword();
				}
			}

			setState(503);
			usage();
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
	public static class EnumerationUsageContext extends ParserRuleContext {
		public EnumerationUsageKeywordContext enumerationUsageKeyword() {
			return getRuleContext(EnumerationUsageKeywordContext.class,0);
		}
		public UsageContext usage() {
			return getRuleContext(UsageContext.class,0);
		}
		public EnumerationUsageContext(ParserRuleContext parent, int invokingState) {
			super(parent, invokingState);
		}
		@Override public int getRuleIndex() { return RULE_enumerationUsage; }
		@Override
		public void enterRule(ParseTreeListener listener) {
			if ( listener instanceof SysmlParserListener ) ((SysmlParserListener)listener).enterEnumerationUsage(this);
		}
		@Override
		public void exitRule(ParseTreeListener listener) {
			if ( listener instanceof SysmlParserListener ) ((SysmlParserListener)listener).exitEnumerationUsage(this);
		}
		@Override
		public <T> T accept(ParseTreeVisitor<? extends T> visitor) {
			if ( visitor instanceof SysmlParserVisitor ) return ((SysmlParserVisitor<? extends T>)visitor).visitEnumerationUsage(this);
			else return visitor.visitChildren(this);
		}
	}

	public final EnumerationUsageContext enumerationUsage() throws RecognitionException {
		EnumerationUsageContext _localctx = new EnumerationUsageContext(_ctx, getState());
		enterRule(_localctx, 122, RULE_enumerationUsage);
		int _la;
		try {
			enterOuterAlt(_localctx, 1);
			{
			setState(508);
			_errHandler.sync(this);
			_la = _input.LA(1);
			while (_la==T__10) {
				{
				{
				setState(505);
				match(T__10);
				}
				}
				setState(510);
				_errHandler.sync(this);
				_la = _input.LA(1);
			}
			setState(511);
			enumerationUsageKeyword();
			setState(512);
			usage();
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
	public static class OccurrenceDefinitionPrefixContext extends ParserRuleContext {
		public OccurrenceDefinitionPrefixContext(ParserRuleContext parent, int invokingState) {
			super(parent, invokingState);
		}
		@Override public int getRuleIndex() { return RULE_occurrenceDefinitionPrefix; }
		@Override
		public void enterRule(ParseTreeListener listener) {
			if ( listener instanceof SysmlParserListener ) ((SysmlParserListener)listener).enterOccurrenceDefinitionPrefix(this);
		}
		@Override
		public void exitRule(ParseTreeListener listener) {
			if ( listener instanceof SysmlParserListener ) ((SysmlParserListener)listener).exitOccurrenceDefinitionPrefix(this);
		}
		@Override
		public <T> T accept(ParseTreeVisitor<? extends T> visitor) {
			if ( visitor instanceof SysmlParserVisitor ) return ((SysmlParserVisitor<? extends T>)visitor).visitOccurrenceDefinitionPrefix(this);
			else return visitor.visitChildren(this);
		}
	}

	public final OccurrenceDefinitionPrefixContext occurrenceDefinitionPrefix() throws RecognitionException {
		OccurrenceDefinitionPrefixContext _localctx = new OccurrenceDefinitionPrefixContext(_ctx, getState());
		enterRule(_localctx, 124, RULE_occurrenceDefinitionPrefix);
		int _la;
		try {
			enterOuterAlt(_localctx, 1);
			{
			setState(515);
			_errHandler.sync(this);
			_la = _input.LA(1);
			if (_la==T__11) {
				{
				setState(514);
				match(T__11);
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
	public static class OccurrenceUsagePrefixContext extends ParserRuleContext {
		public OccurrenceUsagePrefixContext(ParserRuleContext parent, int invokingState) {
			super(parent, invokingState);
		}
		@Override public int getRuleIndex() { return RULE_occurrenceUsagePrefix; }
		@Override
		public void enterRule(ParseTreeListener listener) {
			if ( listener instanceof SysmlParserListener ) ((SysmlParserListener)listener).enterOccurrenceUsagePrefix(this);
		}
		@Override
		public void exitRule(ParseTreeListener listener) {
			if ( listener instanceof SysmlParserListener ) ((SysmlParserListener)listener).exitOccurrenceUsagePrefix(this);
		}
		@Override
		public <T> T accept(ParseTreeVisitor<? extends T> visitor) {
			if ( visitor instanceof SysmlParserVisitor ) return ((SysmlParserVisitor<? extends T>)visitor).visitOccurrenceUsagePrefix(this);
			else return visitor.visitChildren(this);
		}
	}

	public final OccurrenceUsagePrefixContext occurrenceUsagePrefix() throws RecognitionException {
		OccurrenceUsagePrefixContext _localctx = new OccurrenceUsagePrefixContext(_ctx, getState());
		enterRule(_localctx, 126, RULE_occurrenceUsagePrefix);
		int _la;
		try {
			enterOuterAlt(_localctx, 1);
			{
			setState(518);
			_errHandler.sync(this);
			_la = _input.LA(1);
			if (_la==T__12) {
				{
				setState(517);
				match(T__12);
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
	public static class FeatureDeclarationContext extends ParserRuleContext {
		public IdentificationContext identification() {
			return getRuleContext(IdentificationContext.class,0);
		}
		public FeatureDeclarationContext(ParserRuleContext parent, int invokingState) {
			super(parent, invokingState);
		}
		@Override public int getRuleIndex() { return RULE_featureDeclaration; }
		@Override
		public void enterRule(ParseTreeListener listener) {
			if ( listener instanceof SysmlParserListener ) ((SysmlParserListener)listener).enterFeatureDeclaration(this);
		}
		@Override
		public void exitRule(ParseTreeListener listener) {
			if ( listener instanceof SysmlParserListener ) ((SysmlParserListener)listener).exitFeatureDeclaration(this);
		}
		@Override
		public <T> T accept(ParseTreeVisitor<? extends T> visitor) {
			if ( visitor instanceof SysmlParserVisitor ) return ((SysmlParserVisitor<? extends T>)visitor).visitFeatureDeclaration(this);
			else return visitor.visitChildren(this);
		}
	}

	public final FeatureDeclarationContext featureDeclaration() throws RecognitionException {
		FeatureDeclarationContext _localctx = new FeatureDeclarationContext(_ctx, getState());
		enterRule(_localctx, 128, RULE_featureDeclaration);
		try {
			enterOuterAlt(_localctx, 1);
			{
			setState(520);
			identification();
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
		enterRule(_localctx, 130, RULE_memberPrefix);
		int _la;
		try {
			enterOuterAlt(_localctx, 1);
			{
			setState(523);
			_errHandler.sync(this);
			_la = _input.LA(1);
			if ((((_la) & ~0x3f) == 0 && ((1L << _la) & 458752L) != 0)) {
				{
				setState(522);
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
		enterRule(_localctx, 132, RULE_visibilityIndicator);
		int _la;
		try {
			enterOuterAlt(_localctx, 1);
			{
			setState(525);
			_la = _input.LA(1);
			if ( !((((_la) & ~0x3f) == 0 && ((1L << _la) & 458752L) != 0)) ) {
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
		enterRule(_localctx, 134, RULE_identification);
		int _la;
		try {
			setState(534);
			_errHandler.sync(this);
			switch (_input.LA(1)) {
			case LT:
				enterOuterAlt(_localctx, 1);
				{
				setState(527);
				match(LT);
				setState(528);
				((IdentificationContext)_localctx).declaredShortName = name();
				setState(529);
				match(GT);
				setState(531);
				_errHandler.sync(this);
				_la = _input.LA(1);
				if (_la==UNRESTRICTED_NAME || _la==ID) {
					{
					setState(530);
					((IdentificationContext)_localctx).declaredName = name();
					}
				}

				}
				break;
			case UNRESTRICTED_NAME:
			case ID:
				enterOuterAlt(_localctx, 2);
				{
				setState(533);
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
		enterRule(_localctx, 136, RULE_name);
		int _la;
		try {
			enterOuterAlt(_localctx, 1);
			{
			setState(536);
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

	@SuppressWarnings("CheckReturnValue")
	public static class RelationshipBodyContext extends ParserRuleContext {
		public OwnedAnnotationContext ownedRelationship;
		public TerminalNode SEMI() { return getToken(SysmlParserParser.SEMI, 0); }
		public TerminalNode LBRACE() { return getToken(SysmlParserParser.LBRACE, 0); }
		public TerminalNode RBRACE() { return getToken(SysmlParserParser.RBRACE, 0); }
		public List<OwnedAnnotationContext> ownedAnnotation() {
			return getRuleContexts(OwnedAnnotationContext.class);
		}
		public OwnedAnnotationContext ownedAnnotation(int i) {
			return getRuleContext(OwnedAnnotationContext.class,i);
		}
		public RelationshipBodyContext(ParserRuleContext parent, int invokingState) {
			super(parent, invokingState);
		}
		@Override public int getRuleIndex() { return RULE_relationshipBody; }
		@Override
		public void enterRule(ParseTreeListener listener) {
			if ( listener instanceof SysmlParserListener ) ((SysmlParserListener)listener).enterRelationshipBody(this);
		}
		@Override
		public void exitRule(ParseTreeListener listener) {
			if ( listener instanceof SysmlParserListener ) ((SysmlParserListener)listener).exitRelationshipBody(this);
		}
		@Override
		public <T> T accept(ParseTreeVisitor<? extends T> visitor) {
			if ( visitor instanceof SysmlParserVisitor ) return ((SysmlParserVisitor<? extends T>)visitor).visitRelationshipBody(this);
			else return visitor.visitChildren(this);
		}
	}

	public final RelationshipBodyContext relationshipBody() throws RecognitionException {
		RelationshipBodyContext _localctx = new RelationshipBodyContext(_ctx, getState());
		enterRule(_localctx, 138, RULE_relationshipBody);
		int _la;
		try {
			int _alt;
			setState(551);
			_errHandler.sync(this);
			switch (_input.LA(1)) {
			case SEMI:
				enterOuterAlt(_localctx, 1);
				{
				setState(538);
				match(SEMI);
				}
				break;
			case LBRACE:
				enterOuterAlt(_localctx, 2);
				{
				setState(539);
				match(LBRACE);
				setState(547);
				_errHandler.sync(this);
				_la = _input.LA(1);
				while ((((_la) & ~0x3f) == 0 && ((1L << _la) & 848960622166528L) != 0)) {
					{
					{
					setState(541); 
					_errHandler.sync(this);
					_alt = 1;
					do {
						switch (_alt) {
						case 1:
							{
							{
							setState(540);
							((RelationshipBodyContext)_localctx).ownedRelationship = ownedAnnotation();
							}
							}
							break;
						default:
							throw new NoViableAltException(this);
						}
						setState(543); 
						_errHandler.sync(this);
						_alt = getInterpreter().adaptivePredict(_input,65,_ctx);
					} while ( _alt!=2 && _alt!=org.antlr.v4.runtime.atn.ATN.INVALID_ALT_NUMBER );
					}
					}
					setState(549);
					_errHandler.sync(this);
					_la = _input.LA(1);
				}
				setState(550);
				match(RBRACE);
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
	public static class QualifiedNameContext extends ParserRuleContext {
		public NameContext name() {
			return getRuleContext(NameContext.class,0);
		}
		public QualificationContext qualification() {
			return getRuleContext(QualificationContext.class,0);
		}
		public QualifiedNameContext(ParserRuleContext parent, int invokingState) {
			super(parent, invokingState);
		}
		@Override public int getRuleIndex() { return RULE_qualifiedName; }
		@Override
		public void enterRule(ParseTreeListener listener) {
			if ( listener instanceof SysmlParserListener ) ((SysmlParserListener)listener).enterQualifiedName(this);
		}
		@Override
		public void exitRule(ParseTreeListener listener) {
			if ( listener instanceof SysmlParserListener ) ((SysmlParserListener)listener).exitQualifiedName(this);
		}
		@Override
		public <T> T accept(ParseTreeVisitor<? extends T> visitor) {
			if ( visitor instanceof SysmlParserVisitor ) return ((SysmlParserVisitor<? extends T>)visitor).visitQualifiedName(this);
			else return visitor.visitChildren(this);
		}
	}

	public final QualifiedNameContext qualifiedName() throws RecognitionException {
		QualifiedNameContext _localctx = new QualifiedNameContext(_ctx, getState());
		enterRule(_localctx, 140, RULE_qualifiedName);
		try {
			enterOuterAlt(_localctx, 1);
			{
			setState(554);
			_errHandler.sync(this);
			switch ( getInterpreter().adaptivePredict(_input,68,_ctx) ) {
			case 1:
				{
				setState(553);
				qualification();
				}
				break;
			}
			setState(556);
			name();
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
	public static class QualificationContext extends ParserRuleContext {
		public List<NameContext> name() {
			return getRuleContexts(NameContext.class);
		}
		public NameContext name(int i) {
			return getRuleContext(NameContext.class,i);
		}
		public QualificationContext(ParserRuleContext parent, int invokingState) {
			super(parent, invokingState);
		}
		@Override public int getRuleIndex() { return RULE_qualification; }
		@Override
		public void enterRule(ParseTreeListener listener) {
			if ( listener instanceof SysmlParserListener ) ((SysmlParserListener)listener).enterQualification(this);
		}
		@Override
		public void exitRule(ParseTreeListener listener) {
			if ( listener instanceof SysmlParserListener ) ((SysmlParserListener)listener).exitQualification(this);
		}
		@Override
		public <T> T accept(ParseTreeVisitor<? extends T> visitor) {
			if ( visitor instanceof SysmlParserVisitor ) return ((SysmlParserVisitor<? extends T>)visitor).visitQualification(this);
			else return visitor.visitChildren(this);
		}
	}

	public final QualificationContext qualification() throws RecognitionException {
		QualificationContext _localctx = new QualificationContext(_ctx, getState());
		enterRule(_localctx, 142, RULE_qualification);
		try {
			int _alt;
			enterOuterAlt(_localctx, 1);
			{
			setState(561); 
			_errHandler.sync(this);
			_alt = 1;
			do {
				switch (_alt) {
				case 1:
					{
					{
					setState(558);
					name();
					setState(559);
					match(T__13);
					}
					}
					break;
				default:
					throw new NoViableAltException(this);
				}
				setState(563); 
				_errHandler.sync(this);
				_alt = getInterpreter().adaptivePredict(_input,69,_ctx);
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
	public static class OwnedExpressionContext extends ParserRuleContext {
		public OwnedExpressionContext(ParserRuleContext parent, int invokingState) {
			super(parent, invokingState);
		}
		@Override public int getRuleIndex() { return RULE_ownedExpression; }
		@Override
		public void enterRule(ParseTreeListener listener) {
			if ( listener instanceof SysmlParserListener ) ((SysmlParserListener)listener).enterOwnedExpression(this);
		}
		@Override
		public void exitRule(ParseTreeListener listener) {
			if ( listener instanceof SysmlParserListener ) ((SysmlParserListener)listener).exitOwnedExpression(this);
		}
		@Override
		public <T> T accept(ParseTreeVisitor<? extends T> visitor) {
			if ( visitor instanceof SysmlParserVisitor ) return ((SysmlParserVisitor<? extends T>)visitor).visitOwnedExpression(this);
			else return visitor.visitChildren(this);
		}
	}

	public final OwnedExpressionContext ownedExpression() throws RecognitionException {
		OwnedExpressionContext _localctx = new OwnedExpressionContext(_ctx, getState());
		enterRule(_localctx, 144, RULE_ownedExpression);
		int _la;
		try {
			enterOuterAlt(_localctx, 1);
			{
			setState(566);
			_errHandler.sync(this);
			_la = _input.LA(1);
			if (_la==T__14) {
				{
				setState(565);
				match(T__14);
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

	public static final String _serializedATN =
		"\u0004\u00011\u0239\u0002\u0000\u0007\u0000\u0002\u0001\u0007\u0001\u0002"+
		"\u0002\u0007\u0002\u0002\u0003\u0007\u0003\u0002\u0004\u0007\u0004\u0002"+
		"\u0005\u0007\u0005\u0002\u0006\u0007\u0006\u0002\u0007\u0007\u0007\u0002"+
		"\b\u0007\b\u0002\t\u0007\t\u0002\n\u0007\n\u0002\u000b\u0007\u000b\u0002"+
		"\f\u0007\f\u0002\r\u0007\r\u0002\u000e\u0007\u000e\u0002\u000f\u0007\u000f"+
		"\u0002\u0010\u0007\u0010\u0002\u0011\u0007\u0011\u0002\u0012\u0007\u0012"+
		"\u0002\u0013\u0007\u0013\u0002\u0014\u0007\u0014\u0002\u0015\u0007\u0015"+
		"\u0002\u0016\u0007\u0016\u0002\u0017\u0007\u0017\u0002\u0018\u0007\u0018"+
		"\u0002\u0019\u0007\u0019\u0002\u001a\u0007\u001a\u0002\u001b\u0007\u001b"+
		"\u0002\u001c\u0007\u001c\u0002\u001d\u0007\u001d\u0002\u001e\u0007\u001e"+
		"\u0002\u001f\u0007\u001f\u0002 \u0007 \u0002!\u0007!\u0002\"\u0007\"\u0002"+
		"#\u0007#\u0002$\u0007$\u0002%\u0007%\u0002&\u0007&\u0002\'\u0007\'\u0002"+
		"(\u0007(\u0002)\u0007)\u0002*\u0007*\u0002+\u0007+\u0002,\u0007,\u0002"+
		"-\u0007-\u0002.\u0007.\u0002/\u0007/\u00020\u00070\u00021\u00071\u0002"+
		"2\u00072\u00023\u00073\u00024\u00074\u00025\u00075\u00026\u00076\u0002"+
		"7\u00077\u00028\u00078\u00029\u00079\u0002:\u0007:\u0002;\u0007;\u0002"+
		"<\u0007<\u0002=\u0007=\u0002>\u0007>\u0002?\u0007?\u0002@\u0007@\u0002"+
		"A\u0007A\u0002B\u0007B\u0002C\u0007C\u0002D\u0007D\u0002E\u0007E\u0002"+
		"F\u0007F\u0002G\u0007G\u0002H\u0007H\u0001\u0000\u0001\u0000\u0001\u0001"+
		"\u0005\u0001\u0096\b\u0001\n\u0001\f\u0001\u0099\t\u0001\u0001\u0002\u0001"+
		"\u0002\u0001\u0003\u0004\u0003\u009e\b\u0003\u000b\u0003\f\u0003\u009f"+
		"\u0001\u0004\u0004\u0004\u00a3\b\u0004\u000b\u0004\f\u0004\u00a4\u0001"+
		"\u0005\u0001\u0005\u0001\u0005\u0001\u0005\u0003\u0005\u00ab\b\u0005\u0001"+
		"\u0006\u0001\u0006\u0003\u0006\u00af\b\u0006\u0001\u0006\u0001\u0006\u0004"+
		"\u0006\u00b3\b\u0006\u000b\u0006\f\u0006\u00b4\u0001\u0006\u0001\u0006"+
		"\u0004\u0006\u00b9\b\u0006\u000b\u0006\f\u0006\u00ba\u0005\u0006\u00bd"+
		"\b\u0006\n\u0006\f\u0006\u00c0\t\u0006\u0003\u0006\u00c2\b\u0006\u0003"+
		"\u0006\u00c4\b\u0006\u0001\u0006\u0001\u0006\u0003\u0006\u00c8\b\u0006"+
		"\u0001\u0006\u0001\u0006\u0001\u0007\u0001\u0007\u0003\u0007\u00ce\b\u0007"+
		"\u0001\u0007\u0001\u0007\u0003\u0007\u00d2\b\u0007\u0001\u0007\u0001\u0007"+
		"\u0001\b\u0001\b\u0003\b\u00d8\b\b\u0003\b\u00da\b\b\u0001\b\u0001\b\u0001"+
		"\b\u0001\b\u0001\t\u0001\t\u0001\n\u0001\n\u0001\u000b\u0001\u000b\u0001"+
		"\f\u0005\f\u00e7\b\f\n\f\f\f\u00ea\t\f\u0001\f\u0001\f\u0001\f\u0001\f"+
		"\u0004\f\u00f0\b\f\u000b\f\f\f\u00f1\u0001\f\u0001\f\u0004\f\u00f6\b\f"+
		"\u000b\f\f\f\u00f7\u0005\f\u00fa\b\f\n\f\f\f\u00fd\t\f\u0003\f\u00ff\b"+
		"\f\u0001\f\u0001\f\u0001\r\u0003\r\u0104\b\r\u0001\r\u0003\r\u0107\b\r"+
		"\u0001\r\u0004\r\u010a\b\r\u000b\r\f\r\u010b\u0001\u000e\u0001\u000e\u0001"+
		"\u000e\u0004\u000e\u0111\b\u000e\u000b\u000e\f\u000e\u0112\u0001\u000e"+
		"\u0004\u000e\u0116\b\u000e\u000b\u000e\f\u000e\u0117\u0001\u000e\u0004"+
		"\u000e\u011b\b\u000e\u000b\u000e\f\u000e\u011c\u0001\u000e\u0004\u000e"+
		"\u0120\b\u000e\u000b\u000e\f\u000e\u0121\u0005\u000e\u0124\b\u000e\n\u000e"+
		"\f\u000e\u0127\t\u000e\u0001\u000e\u0003\u000e\u012a\b\u000e\u0001\u000f"+
		"\u0003\u000f\u012d\b\u000f\u0001\u000f\u0003\u000f\u0130\b\u000f\u0001"+
		"\u000f\u0004\u000f\u0133\b\u000f\u000b\u000f\f\u000f\u0134\u0001\u000f"+
		"\u0003\u000f\u0138\b\u000f\u0001\u000f\u0003\u000f\u013b\b\u000f\u0001"+
		"\u000f\u0001\u000f\u0001\u0010\u0004\u0010\u0140\b\u0010\u000b\u0010\f"+
		"\u0010\u0141\u0001\u0011\u0001\u0011\u0004\u0011\u0146\b\u0011\u000b\u0011"+
		"\f\u0011\u0147\u0001\u0012\u0004\u0012\u014b\b\u0012\u000b\u0012\f\u0012"+
		"\u014c\u0001\u0013\u0001\u0013\u0001\u0014\u0004\u0014\u0152\b\u0014\u000b"+
		"\u0014\f\u0014\u0153\u0001\u0015\u0001\u0015\u0001\u0015\u0004\u0015\u0159"+
		"\b\u0015\u000b\u0015\f\u0015\u015a\u0001\u0016\u0001\u0016\u0001\u0016"+
		"\u0001\u0017\u0001\u0017\u0003\u0017\u0162\b\u0017\u0001\u0018\u0001\u0018"+
		"\u0001\u0018\u0001\u0018\u0001\u0018\u0003\u0018\u0169\b\u0018\u0001\u0019"+
		"\u0001\u0019\u0001\u0019\u0003\u0019\u016e\b\u0019\u0001\u001a\u0001\u001a"+
		"\u0003\u001a\u0172\b\u001a\u0001\u001b\u0001\u001b\u0001\u001b\u0001\u001b"+
		"\u0001\u001b\u0001\u001c\u0001\u001c\u0001\u001c\u0001\u001c\u0001\u001d"+
		"\u0001\u001d\u0001\u001e\u0001\u001e\u0001\u001f\u0004\u001f\u0182\b\u001f"+
		"\u000b\u001f\f\u001f\u0183\u0001 \u0003 \u0187\b \u0001 \u0005 \u018a"+
		"\b \n \f \u018d\t \u0001!\u0001!\u0001!\u0001\"\u0003\"\u0193\b\"\u0001"+
		"#\u0001#\u0001$\u0001$\u0005$\u0199\b$\n$\f$\u019c\t$\u0001%\u0003%\u019f"+
		"\b%\u0001%\u0001%\u0001&\u0001&\u0001\'\u0003\'\u01a6\b\'\u0001\'\u0001"+
		"\'\u0001(\u0001(\u0001)\u0001)\u0001*\u0001*\u0001*\u0001*\u0003*\u01b2"+
		"\b*\u0001*\u0001*\u0001+\u0001+\u0001+\u0001,\u0001,\u0001,\u0001,\u0004"+
		",\u01bd\b,\u000b,\f,\u01be\u0001-\u0004-\u01c2\b-\u000b-\f-\u01c3\u0001"+
		".\u0004.\u01c7\b.\u000b.\f.\u01c8\u0001/\u0001/\u00010\u00010\u00011\u0001"+
		"1\u00011\u00012\u00012\u00013\u00013\u00013\u00013\u00014\u00014\u0001"+
		"5\u00015\u00016\u00016\u00017\u00017\u00017\u00018\u00018\u00019\u0001"+
		"9\u00019\u00019\u0001:\u0001:\u0001:\u0005:\u01ea\b:\n:\f:\u01ed\t:\u0001"+
		":\u0003:\u01f0\b:\u0001;\u0001;\u0001;\u0001<\u0003<\u01f6\b<\u0001<\u0001"+
		"<\u0001=\u0005=\u01fb\b=\n=\f=\u01fe\t=\u0001=\u0001=\u0001=\u0001>\u0003"+
		">\u0204\b>\u0001?\u0003?\u0207\b?\u0001@\u0001@\u0001A\u0003A\u020c\b"+
		"A\u0001B\u0001B\u0001C\u0001C\u0001C\u0001C\u0003C\u0214\bC\u0001C\u0003"+
		"C\u0217\bC\u0001D\u0001D\u0001E\u0001E\u0001E\u0004E\u021e\bE\u000bE\f"+
		"E\u021f\u0005E\u0222\bE\nE\fE\u0225\tE\u0001E\u0003E\u0228\bE\u0001F\u0003"+
		"F\u022b\bF\u0001F\u0001F\u0001G\u0001G\u0001G\u0004G\u0232\bG\u000bG\f"+
		"G\u0233\u0001H\u0003H\u0237\bH\u0001H\u0000\u0000I\u0000\u0002\u0004\u0006"+
		"\b\n\f\u000e\u0010\u0012\u0014\u0016\u0018\u001a\u001c\u001e \"$&(*,."+
		"02468:<>@BDFHJLNPRTVXZ\\^`bdfhjlnprtvxz|~\u0080\u0082\u0084\u0086\u0088"+
		"\u008a\u008c\u008e\u0090\u0000\u0005\u0002\u0000**11\u0002\u0000\u0005"+
		"\u0005\u001e\u001e\u0001\u0000-.\u0001\u0000\u0010\u0012\u0001\u0000\""+
		"#\u023c\u0000\u0092\u0001\u0000\u0000\u0000\u0002\u0097\u0001\u0000\u0000"+
		"\u0000\u0004\u009a\u0001\u0000\u0000\u0000\u0006\u009d\u0001\u0000\u0000"+
		"\u0000\b\u00a2\u0001\u0000\u0000\u0000\n\u00aa\u0001\u0000\u0000\u0000"+
		"\f\u00c3\u0001\u0000\u0000\u0000\u000e\u00cb\u0001\u0000\u0000\u0000\u0010"+
		"\u00d9\u0001\u0000\u0000\u0000\u0012\u00df\u0001\u0000\u0000\u0000\u0014"+
		"\u00e1\u0001\u0000\u0000\u0000\u0016\u00e3\u0001\u0000\u0000\u0000\u0018"+
		"\u00e8\u0001\u0000\u0000\u0000\u001a\u0106\u0001\u0000\u0000\u0000\u001c"+
		"\u0129\u0001\u0000\u0000\u0000\u001e\u012c\u0001\u0000\u0000\u0000 \u013f"+
		"\u0001\u0000\u0000\u0000\"\u0143\u0001\u0000\u0000\u0000$\u014a\u0001"+
		"\u0000\u0000\u0000&\u014e\u0001\u0000\u0000\u0000(\u0151\u0001\u0000\u0000"+
		"\u0000*\u0155\u0001\u0000\u0000\u0000,\u015c\u0001\u0000\u0000\u0000."+
		"\u015f\u0001\u0000\u0000\u00000\u0168\u0001\u0000\u0000\u00002\u016d\u0001"+
		"\u0000\u0000\u00004\u0171\u0001\u0000\u0000\u00006\u0173\u0001\u0000\u0000"+
		"\u00008\u0178\u0001\u0000\u0000\u0000:\u017c\u0001\u0000\u0000\u0000<"+
		"\u017e\u0001\u0000\u0000\u0000>\u0181\u0001\u0000\u0000\u0000@\u0186\u0001"+
		"\u0000\u0000\u0000B\u018e\u0001\u0000\u0000\u0000D\u0192\u0001\u0000\u0000"+
		"\u0000F\u0194\u0001\u0000\u0000\u0000H\u0196\u0001\u0000\u0000\u0000J"+
		"\u019e\u0001\u0000\u0000\u0000L\u01a2\u0001\u0000\u0000\u0000N\u01a5\u0001"+
		"\u0000\u0000\u0000P\u01a9\u0001\u0000\u0000\u0000R\u01ab\u0001\u0000\u0000"+
		"\u0000T\u01b1\u0001\u0000\u0000\u0000V\u01b5\u0001\u0000\u0000\u0000X"+
		"\u01b8\u0001\u0000\u0000\u0000Z\u01c1\u0001\u0000\u0000\u0000\\\u01c6"+
		"\u0001\u0000\u0000\u0000^\u01ca\u0001\u0000\u0000\u0000`\u01cc\u0001\u0000"+
		"\u0000\u0000b\u01ce\u0001\u0000\u0000\u0000d\u01d1\u0001\u0000\u0000\u0000"+
		"f\u01d3\u0001\u0000\u0000\u0000h\u01d7\u0001\u0000\u0000\u0000j\u01d9"+
		"\u0001\u0000\u0000\u0000l\u01db\u0001\u0000\u0000\u0000n\u01dd\u0001\u0000"+
		"\u0000\u0000p\u01e0\u0001\u0000\u0000\u0000r\u01e2\u0001\u0000\u0000\u0000"+
		"t\u01ef\u0001\u0000\u0000\u0000v\u01f1\u0001\u0000\u0000\u0000x\u01f5"+
		"\u0001\u0000\u0000\u0000z\u01fc\u0001\u0000\u0000\u0000|\u0203\u0001\u0000"+
		"\u0000\u0000~\u0206\u0001\u0000\u0000\u0000\u0080\u0208\u0001\u0000\u0000"+
		"\u0000\u0082\u020b\u0001\u0000\u0000\u0000\u0084\u020d\u0001\u0000\u0000"+
		"\u0000\u0086\u0216\u0001\u0000\u0000\u0000\u0088\u0218\u0001\u0000\u0000"+
		"\u0000\u008a\u0227\u0001\u0000\u0000\u0000\u008c\u022a\u0001\u0000\u0000"+
		"\u0000\u008e\u0231\u0001\u0000\u0000\u0000\u0090\u0236\u0001\u0000\u0000"+
		"\u0000\u0092\u0093\u0003\u0002\u0001\u0000\u0093\u0001\u0001\u0000\u0000"+
		"\u0000\u0094\u0096\u0003(\u0014\u0000\u0095\u0094\u0001\u0000\u0000\u0000"+
		"\u0096\u0099\u0001\u0000\u0000\u0000\u0097\u0095\u0001\u0000\u0000\u0000"+
		"\u0097\u0098\u0001\u0000\u0000\u0000\u0098\u0003\u0001\u0000\u0000\u0000"+
		"\u0099\u0097\u0001\u0000\u0000\u0000\u009a\u009b\u0003\u008cF\u0000\u009b"+
		"\u0005\u0001\u0000\u0000\u0000\u009c\u009e\u0003\n\u0005\u0000\u009d\u009c"+
		"\u0001\u0000\u0000\u0000\u009e\u009f\u0001\u0000\u0000\u0000\u009f\u009d"+
		"\u0001\u0000\u0000\u0000\u009f\u00a0\u0001\u0000\u0000\u0000\u00a0\u0007"+
		"\u0001\u0000\u0000\u0000\u00a1\u00a3\u0003\n\u0005\u0000\u00a2\u00a1\u0001"+
		"\u0000\u0000\u0000\u00a3\u00a4\u0001\u0000\u0000\u0000\u00a4\u00a2\u0001"+
		"\u0000\u0000\u0000\u00a4\u00a5\u0001\u0000\u0000\u0000\u00a5\t\u0001\u0000"+
		"\u0000\u0000\u00a6\u00ab\u0003\f\u0006\u0000\u00a7\u00ab\u0003\u000e\u0007"+
		"\u0000\u00a8\u00ab\u0003\u0010\b\u0000\u00a9\u00ab\u0003\u0018\f\u0000"+
		"\u00aa\u00a6\u0001\u0000\u0000\u0000\u00aa\u00a7\u0001\u0000\u0000\u0000"+
		"\u00aa\u00a8\u0001\u0000\u0000\u0000\u00aa\u00a9\u0001\u0000\u0000\u0000"+
		"\u00ab\u000b\u0001\u0000\u0000\u0000\u00ac\u00ae\u0005\u0014\u0000\u0000"+
		"\u00ad\u00af\u0003\u0086C\u0000\u00ae\u00ad\u0001\u0000\u0000\u0000\u00ae"+
		"\u00af\u0001\u0000\u0000\u0000\u00af\u00c1\u0001\u0000\u0000\u0000\u00b0"+
		"\u00b2\u0005\u0015\u0000\u0000\u00b1\u00b3\u0003\u0004\u0002\u0000\u00b2"+
		"\u00b1\u0001\u0000\u0000\u0000\u00b3\u00b4\u0001\u0000\u0000\u0000\u00b4"+
		"\u00b2\u0001\u0000\u0000\u0000\u00b4\u00b5\u0001\u0000\u0000\u0000\u00b5"+
		"\u00be\u0001\u0000\u0000\u0000\u00b6\u00b8\u0005)\u0000\u0000\u00b7\u00b9"+
		"\u0003\u0004\u0002\u0000\u00b8\u00b7\u0001\u0000\u0000\u0000\u00b9\u00ba"+
		"\u0001\u0000\u0000\u0000\u00ba\u00b8\u0001\u0000\u0000\u0000\u00ba\u00bb"+
		"\u0001\u0000\u0000\u0000\u00bb\u00bd\u0001\u0000\u0000\u0000\u00bc\u00b6"+
		"\u0001\u0000\u0000\u0000\u00bd\u00c0\u0001\u0000\u0000\u0000\u00be\u00bc"+
		"\u0001\u0000\u0000\u0000\u00be\u00bf\u0001\u0000\u0000\u0000\u00bf\u00c2"+
		"\u0001\u0000\u0000\u0000\u00c0\u00be\u0001\u0000\u0000\u0000\u00c1\u00b0"+
		"\u0001\u0000\u0000\u0000\u00c1\u00c2\u0001\u0000\u0000\u0000\u00c2\u00c4"+
		"\u0001\u0000\u0000\u0000\u00c3\u00ac\u0001\u0000\u0000\u0000\u00c3\u00c4"+
		"\u0001\u0000\u0000\u0000\u00c4\u00c7\u0001\u0000\u0000\u0000\u00c5\u00c6"+
		"\u0005\u0016\u0000\u0000\u00c6\u00c8\u0005$\u0000\u0000\u00c7\u00c5\u0001"+
		"\u0000\u0000\u0000\u00c7\u00c8\u0001\u0000\u0000\u0000\u00c8\u00c9\u0001"+
		"\u0000\u0000\u0000\u00c9\u00ca\u0005%\u0000\u0000\u00ca\r\u0001\u0000"+
		"\u0000\u0000\u00cb\u00cd\u00050\u0000\u0000\u00cc\u00ce\u0003\u0086C\u0000"+
		"\u00cd\u00cc\u0001\u0000\u0000\u0000\u00cd\u00ce\u0001\u0000\u0000\u0000"+
		"\u00ce\u00d1\u0001\u0000\u0000\u0000\u00cf\u00d0\u0005\u0016\u0000\u0000"+
		"\u00d0\u00d2\u0005$\u0000\u0000\u00d1\u00cf\u0001\u0000\u0000\u0000\u00d1"+
		"\u00d2\u0001\u0000\u0000\u0000\u00d2\u00d3\u0001\u0000\u0000\u0000\u00d3"+
		"\u00d4\u0005%\u0000\u0000\u00d4\u000f\u0001\u0000\u0000\u0000\u00d5\u00d7"+
		"\u0005\u001a\u0000\u0000\u00d6\u00d8\u0003\u0086C\u0000\u00d7\u00d6\u0001"+
		"\u0000\u0000\u0000\u00d7\u00d8\u0001\u0000\u0000\u0000\u00d8\u00da\u0001"+
		"\u0000\u0000\u0000\u00d9\u00d5\u0001\u0000\u0000\u0000\u00d9\u00da\u0001"+
		"\u0000\u0000\u0000\u00da\u00db\u0001\u0000\u0000\u0000\u00db\u00dc\u0005"+
		"\u001b\u0000\u0000\u00dc\u00dd\u0005$\u0000\u0000\u00dd\u00de\u0005%\u0000"+
		"\u0000\u00de\u0011\u0001\u0000\u0000\u0000\u00df\u00e0\u0005\u001c\u0000"+
		"\u0000\u00e0\u0013\u0001\u0000\u0000\u0000\u00e1\u00e2\u0007\u0000\u0000"+
		"\u0000\u00e2\u0015\u0001\u0000\u0000\u0000\u00e3\u00e4\u0003\u008cF\u0000"+
		"\u00e4\u0017\u0001\u0000\u0000\u0000\u00e5\u00e7\u0003&\u0013\u0000\u00e6"+
		"\u00e5\u0001\u0000\u0000\u0000\u00e7\u00ea\u0001\u0000\u0000\u0000\u00e8"+
		"\u00e6\u0001\u0000\u0000\u0000\u00e8\u00e9\u0001\u0000\u0000\u0000\u00e9"+
		"\u00eb\u0001\u0000\u0000\u0000\u00ea\u00e8\u0001\u0000\u0000\u0000\u00eb"+
		"\u00ec\u0003\u0014\n\u0000\u00ec\u00fe\u0003\u001a\r\u0000\u00ed\u00ef"+
		"\u0005\u0015\u0000\u0000\u00ee\u00f0\u0003\u0004\u0002\u0000\u00ef\u00ee"+
		"\u0001\u0000\u0000\u0000\u00f0\u00f1\u0001\u0000\u0000\u0000\u00f1\u00ef"+
		"\u0001\u0000\u0000\u0000\u00f1\u00f2\u0001\u0000\u0000\u0000\u00f2\u00fb"+
		"\u0001\u0000\u0000\u0000\u00f3\u00f5\u0005)\u0000\u0000\u00f4\u00f6\u0003"+
		"\u0004\u0002\u0000\u00f5\u00f4\u0001\u0000\u0000\u0000\u00f6\u00f7\u0001"+
		"\u0000\u0000\u0000\u00f7\u00f5\u0001\u0000\u0000\u0000\u00f7\u00f8\u0001"+
		"\u0000\u0000\u0000\u00f8\u00fa\u0001\u0000\u0000\u0000\u00f9\u00f3\u0001"+
		"\u0000\u0000\u0000\u00fa\u00fd\u0001\u0000\u0000\u0000\u00fb\u00f9\u0001"+
		"\u0000\u0000\u0000\u00fb\u00fc\u0001\u0000\u0000\u0000\u00fc\u00ff\u0001"+
		"\u0000\u0000\u0000\u00fd\u00fb\u0001\u0000\u0000\u0000\u00fe\u00ed\u0001"+
		"\u0000\u0000\u0000\u00fe\u00ff\u0001\u0000\u0000\u0000\u00ff\u0100\u0001"+
		"\u0000\u0000\u0000\u0100\u0101\u0003\u001c\u000e\u0000\u0101\u0019\u0001"+
		"\u0000\u0000\u0000\u0102\u0104\u0003\u0086C\u0000\u0103\u0102\u0001\u0000"+
		"\u0000\u0000\u0103\u0104\u0001\u0000\u0000\u0000\u0104\u0105\u0001\u0000"+
		"\u0000\u0000\u0105\u0107\u0005\u0001\u0000\u0000\u0106\u0103\u0001\u0000"+
		"\u0000\u0000\u0106\u0107\u0001\u0000\u0000\u0000\u0107\u0109\u0001\u0000"+
		"\u0000\u0000\u0108\u010a\u0003\u0016\u000b\u0000\u0109\u0108\u0001\u0000"+
		"\u0000\u0000\u010a\u010b\u0001\u0000\u0000\u0000\u010b\u0109\u0001\u0000"+
		"\u0000\u0000\u010b\u010c\u0001\u0000\u0000\u0000\u010c\u001b\u0001\u0000"+
		"\u0000\u0000\u010d\u012a\u0005(\u0000\u0000\u010e\u0125\u0005&\u0000\u0000"+
		"\u010f\u0111\u0005\u0002\u0000\u0000\u0110\u010f\u0001\u0000\u0000\u0000"+
		"\u0111\u0112\u0001\u0000\u0000\u0000\u0112\u0110\u0001\u0000\u0000\u0000"+
		"\u0112\u0113\u0001\u0000\u0000\u0000\u0113\u0124\u0001\u0000\u0000\u0000"+
		"\u0114\u0116\u0003 \u0010\u0000\u0115\u0114\u0001\u0000\u0000\u0000\u0116"+
		"\u0117\u0001\u0000\u0000\u0000\u0117\u0115\u0001\u0000\u0000\u0000\u0117"+
		"\u0118\u0001\u0000\u0000\u0000\u0118\u0124\u0001\u0000\u0000\u0000\u0119"+
		"\u011b\u0005\u0003\u0000\u0000\u011a\u0119\u0001\u0000\u0000\u0000\u011b"+
		"\u011c\u0001\u0000\u0000\u0000\u011c\u011a\u0001\u0000\u0000\u0000\u011c"+
		"\u011d\u0001\u0000\u0000\u0000\u011d\u0124\u0001\u0000\u0000\u0000\u011e"+
		"\u0120\u0005\u0004\u0000\u0000\u011f\u011e\u0001\u0000\u0000\u0000\u0120"+
		"\u0121\u0001\u0000\u0000\u0000\u0121\u011f\u0001\u0000\u0000\u0000\u0121"+
		"\u0122\u0001\u0000\u0000\u0000\u0122\u0124\u0001\u0000\u0000\u0000\u0123"+
		"\u0110\u0001\u0000\u0000\u0000\u0123\u0115\u0001\u0000\u0000\u0000\u0123"+
		"\u011a\u0001\u0000\u0000\u0000\u0123\u011f\u0001\u0000\u0000\u0000\u0124"+
		"\u0127\u0001\u0000\u0000\u0000\u0125\u0123\u0001\u0000\u0000\u0000\u0125"+
		"\u0126\u0001\u0000\u0000\u0000\u0126\u0128\u0001\u0000\u0000\u0000\u0127"+
		"\u0125\u0001\u0000\u0000\u0000\u0128\u012a\u0005\'\u0000\u0000\u0129\u010d"+
		"\u0001\u0000\u0000\u0000\u0129\u010e\u0001\u0000\u0000\u0000\u012a\u001d"+
		"\u0001\u0000\u0000\u0000\u012b\u012d\u0005\u001d\u0000\u0000\u012c\u012b"+
		"\u0001\u0000\u0000\u0000\u012c\u012d\u0001\u0000\u0000\u0000\u012d\u012f"+
		"\u0001\u0000\u0000\u0000\u012e\u0130\u0007\u0001\u0000\u0000\u012f\u012e"+
		"\u0001\u0000\u0000\u0000\u012f\u0130\u0001\u0000\u0000\u0000\u0130\u0132"+
		"\u0001\u0000\u0000\u0000\u0131\u0133\u0005\u0006\u0000\u0000\u0132\u0131"+
		"\u0001\u0000\u0000\u0000\u0133\u0134\u0001\u0000\u0000\u0000\u0134\u0132"+
		"\u0001\u0000\u0000\u0000\u0134\u0135\u0001\u0000\u0000\u0000\u0135\u0137"+
		"\u0001\u0000\u0000\u0000\u0136\u0138\u0005\u0007\u0000\u0000\u0137\u0136"+
		"\u0001\u0000\u0000\u0000\u0137\u0138\u0001\u0000\u0000\u0000\u0138\u013a"+
		"\u0001\u0000\u0000\u0000\u0139\u013b\u0003R)\u0000\u013a\u0139\u0001\u0000"+
		"\u0000\u0000\u013a\u013b\u0001\u0000\u0000\u0000\u013b\u013c\u0001\u0000"+
		"\u0000\u0000\u013c\u013d\u0003\u001c\u000e\u0000\u013d\u001f\u0001\u0000"+
		"\u0000\u0000\u013e\u0140\u0003\u001e\u000f\u0000\u013f\u013e\u0001\u0000"+
		"\u0000\u0000\u0140\u0141\u0001\u0000\u0000\u0000\u0141\u013f\u0001\u0000"+
		"\u0000\u0000\u0141\u0142\u0001\u0000\u0000\u0000\u0142!\u0001\u0000\u0000"+
		"\u0000\u0143\u0145\u0005\b\u0000\u0000\u0144\u0146\u0003$\u0012\u0000"+
		"\u0145\u0144\u0001\u0000\u0000\u0000\u0146\u0147\u0001\u0000\u0000\u0000"+
		"\u0147\u0145\u0001\u0000\u0000\u0000\u0147\u0148\u0001\u0000\u0000\u0000"+
		"\u0148#\u0001\u0000\u0000\u0000\u0149\u014b\u0003\u0016\u000b\u0000\u014a"+
		"\u0149\u0001\u0000\u0000\u0000\u014b\u014c\u0001\u0000\u0000\u0000\u014c"+
		"\u014a\u0001\u0000\u0000\u0000\u014c\u014d\u0001\u0000\u0000\u0000\u014d"+
		"%\u0001\u0000\u0000\u0000\u014e\u014f\u0005\t\u0000\u0000\u014f\'\u0001"+
		"\u0000\u0000\u0000\u0150\u0152\u0003*\u0015\u0000\u0151\u0150\u0001\u0000"+
		"\u0000\u0000\u0152\u0153\u0001\u0000\u0000\u0000\u0153\u0151\u0001\u0000"+
		"\u0000\u0000\u0153\u0154\u0001\u0000\u0000\u0000\u0154)\u0001\u0000\u0000"+
		"\u0000\u0155\u0158\u0003\u0082A\u0000\u0156\u0159\u00032\u0019\u0000\u0157"+
		"\u0159\u00034\u001a\u0000\u0158\u0156\u0001\u0000\u0000\u0000\u0158\u0157"+
		"\u0001\u0000\u0000\u0000\u0159\u015a\u0001\u0000\u0000\u0000\u015a\u0158"+
		"\u0001\u0000\u0000\u0000\u015a\u015b\u0001\u0000\u0000\u0000\u015b+\u0001"+
		"\u0000\u0000\u0000\u015c\u015d\u0003.\u0017\u0000\u015d\u015e\u00030\u0018"+
		"\u0000\u015e-\u0001\u0000\u0000\u0000\u015f\u0161\u0005\u0013\u0000\u0000"+
		"\u0160\u0162\u0003\u0086C\u0000\u0161\u0160\u0001\u0000\u0000\u0000\u0161"+
		"\u0162\u0001\u0000\u0000\u0000\u0162/\u0001\u0000\u0000\u0000\u0163\u0169"+
		"\u0005(\u0000\u0000\u0164\u0165\u0005&\u0000\u0000\u0165\u0166\u0003*"+
		"\u0015\u0000\u0166\u0167\u0005\'\u0000\u0000\u0167\u0169\u0001\u0000\u0000"+
		"\u0000\u0168\u0163\u0001\u0000\u0000\u0000\u0168\u0164\u0001\u0000\u0000"+
		"\u0000\u01691\u0001\u0000\u0000\u0000\u016a\u016e\u0003,\u0016\u0000\u016b"+
		"\u016e\u00036\u001b\u0000\u016c\u016e\u0003r9\u0000\u016d\u016a\u0001"+
		"\u0000\u0000\u0000\u016d\u016b\u0001\u0000\u0000\u0000\u016d\u016c\u0001"+
		"\u0000\u0000\u0000\u016e3\u0001\u0000\u0000\u0000\u016f\u0172\u0003h4"+
		"\u0000\u0170\u0172\u0003j5\u0000\u0171\u016f\u0001\u0000\u0000\u0000\u0171"+
		"\u0170\u0001\u0000\u0000\u0000\u01725\u0001\u0000\u0000\u0000\u0173\u0174"+
		"\u0003|>\u0000\u0174\u0175\u0005\u0017\u0000\u0000\u0175\u0176\u0005\u0018"+
		"\u0000\u0000\u0176\u0177\u0003B!\u0000\u01777\u0001\u0000\u0000\u0000"+
		"\u0178\u0179\u0003~?\u0000\u0179\u017a\u0003:\u001d\u0000\u017a\u017b"+
		"\u0003J%\u0000\u017b9\u0001\u0000\u0000\u0000\u017c\u017d\u0005\u0017"+
		"\u0000\u0000\u017d;\u0001\u0000\u0000\u0000\u017e\u017f\u0001\u0000\u0000"+
		"\u0000\u017f=\u0001\u0000\u0000\u0000\u0180\u0182\u0003\"\u0011\u0000"+
		"\u0181\u0180\u0001\u0000\u0000\u0000\u0182\u0183\u0001\u0000\u0000\u0000"+
		"\u0183\u0181\u0001\u0000\u0000\u0000\u0183\u0184\u0001\u0000\u0000\u0000"+
		"\u0184?\u0001\u0000\u0000\u0000\u0185\u0187\u0003<\u001e\u0000\u0186\u0185"+
		"\u0001\u0000\u0000\u0000\u0186\u0187\u0001\u0000\u0000\u0000\u0187\u018b"+
		"\u0001\u0000\u0000\u0000\u0188\u018a\u0003>\u001f\u0000\u0189\u0188\u0001"+
		"\u0000\u0000\u0000\u018a\u018d\u0001\u0000\u0000\u0000\u018b\u0189\u0001"+
		"\u0000\u0000\u0000\u018b\u018c\u0001\u0000\u0000\u0000\u018cA\u0001\u0000"+
		"\u0000\u0000\u018d\u018b\u0001\u0000\u0000\u0000\u018e\u018f\u0003D\""+
		"\u0000\u018f\u0190\u0003F#\u0000\u0190C\u0001\u0000\u0000\u0000\u0191"+
		"\u0193\u0003\u0086C\u0000\u0192\u0191\u0001\u0000\u0000\u0000\u0192\u0193"+
		"\u0001\u0000\u0000\u0000\u0193E\u0001\u0000\u0000\u0000\u0194\u0195\u0005"+
		"(\u0000\u0000\u0195G\u0001\u0000\u0000\u0000\u0196\u019a\u0003\u0082A"+
		"\u0000\u0197\u0199\u00032\u0019\u0000\u0198\u0197\u0001\u0000\u0000\u0000"+
		"\u0199\u019c\u0001\u0000\u0000\u0000\u019a\u0198\u0001\u0000\u0000\u0000"+
		"\u019a\u019b\u0001\u0000\u0000\u0000\u019bI\u0001\u0000\u0000\u0000\u019c"+
		"\u019a\u0001\u0000\u0000\u0000\u019d\u019f\u0003L&\u0000\u019e\u019d\u0001"+
		"\u0000\u0000\u0000\u019e\u019f\u0001\u0000\u0000\u0000\u019f\u01a0\u0001"+
		"\u0000\u0000\u0000\u01a0\u01a1\u0003N\'\u0000\u01a1K\u0001\u0000\u0000"+
		"\u0000\u01a2\u01a3\u0003\u0080@\u0000\u01a3M\u0001\u0000\u0000\u0000\u01a4"+
		"\u01a6\u0003R)\u0000\u01a5\u01a4\u0001\u0000\u0000\u0000\u01a5\u01a6\u0001"+
		"\u0000\u0000\u0000\u01a6\u01a7\u0001\u0000\u0000\u0000\u01a7\u01a8\u0003"+
		"P(\u0000\u01a8O\u0001\u0000\u0000\u0000\u01a9\u01aa\u0003F#\u0000\u01aa"+
		"Q\u0001\u0000\u0000\u0000\u01ab\u01ac\u0003T*\u0000\u01acS\u0001\u0000"+
		"\u0000\u0000\u01ad\u01b2\u0005-\u0000\u0000\u01ae\u01b2\u0005.\u0000\u0000"+
		"\u01af\u01b0\u0005\u001f\u0000\u0000\u01b0\u01b2\u0007\u0002\u0000\u0000"+
		"\u01b1\u01ad\u0001\u0000\u0000\u0000\u01b1\u01ae\u0001\u0000\u0000\u0000"+
		"\u01b1\u01af\u0001\u0000\u0000\u0000\u01b2\u01b3\u0001\u0000\u0000\u0000"+
		"\u01b3\u01b4\u0003\u0090H\u0000\u01b4U\u0001\u0000\u0000\u0000\u01b5\u01b6"+
		"\u0005!\u0000\u0000\u01b6\u01b7\u0005\u0018\u0000\u0000\u01b7W\u0001\u0000"+
		"\u0000\u0000\u01b8\u01b9\u0003@ \u0000\u01b9\u01ba\u0003V+\u0000\u01ba"+
		"\u01bc\u0003B!\u0000\u01bb\u01bd\u0003Z-\u0000\u01bc\u01bb\u0001\u0000"+
		"\u0000\u0000\u01bd\u01be\u0001\u0000\u0000\u0000\u01be\u01bc\u0001\u0000"+
		"\u0000\u0000\u01be\u01bf\u0001\u0000\u0000\u0000\u01bfY\u0001\u0000\u0000"+
		"\u0000\u01c0\u01c2\u0003\\.\u0000\u01c1\u01c0\u0001\u0000\u0000\u0000"+
		"\u01c2\u01c3\u0001\u0000\u0000\u0000\u01c3\u01c1\u0001\u0000\u0000\u0000"+
		"\u01c3\u01c4\u0001\u0000\u0000\u0000\u01c4[\u0001\u0000\u0000\u0000\u01c5"+
		"\u01c7\u0003^/\u0000\u01c6\u01c5\u0001\u0000\u0000\u0000\u01c7\u01c8\u0001"+
		"\u0000\u0000\u0000\u01c8\u01c6\u0001\u0000\u0000\u0000\u01c8\u01c9\u0001"+
		"\u0000\u0000\u0000\u01c9]\u0001\u0000\u0000\u0000\u01ca\u01cb\u0005\t"+
		"\u0000\u0000\u01cb_\u0001\u0000\u0000\u0000\u01cc\u01cd\u0003b1\u0000"+
		"\u01cda\u0001\u0000\u0000\u0000\u01ce\u01cf\u0005\n\u0000\u0000\u01cf"+
		"\u01d0\u0003\u008cF\u0000\u01d0c\u0001\u0000\u0000\u0000\u01d1\u01d2\u0005"+
		"!\u0000\u0000\u01d2e\u0001\u0000\u0000\u0000\u01d3\u01d4\u0003~?\u0000"+
		"\u01d4\u01d5\u0003d2\u0000\u01d5\u01d6\u0003J%\u0000\u01d6g\u0001\u0000"+
		"\u0000\u0000\u01d7\u01d8\u0003z=\u0000\u01d8i\u0001\u0000\u0000\u0000"+
		"\u01d9\u01da\u0003l6\u0000\u01dak\u0001\u0000\u0000\u0000\u01db\u01dc"+
		"\u00038\u001c\u0000\u01dcm\u0001\u0000\u0000\u0000\u01dd\u01de\u0005 "+
		"\u0000\u0000\u01de\u01df\u0005\u0018\u0000\u0000\u01dfo\u0001\u0000\u0000"+
		"\u0000\u01e0\u01e1\u0005 \u0000\u0000\u01e1q\u0001\u0000\u0000\u0000\u01e2"+
		"\u01e3\u0003n7\u0000\u01e3\u01e4\u0003D\"\u0000\u01e4\u01e5\u0003t:\u0000"+
		"\u01e5s\u0001\u0000\u0000\u0000\u01e6\u01f0\u0005(\u0000\u0000\u01e7\u01eb"+
		"\u0005&\u0000\u0000\u01e8\u01ea\u0003v;\u0000\u01e9\u01e8\u0001\u0000"+
		"\u0000\u0000\u01ea\u01ed\u0001\u0000\u0000\u0000\u01eb\u01e9\u0001\u0000"+
		"\u0000\u0000\u01eb\u01ec\u0001\u0000\u0000\u0000\u01ec\u01ee\u0001\u0000"+
		"\u0000\u0000\u01ed\u01eb\u0001\u0000\u0000\u0000\u01ee\u01f0\u0005\'\u0000"+
		"\u0000\u01ef\u01e6\u0001\u0000\u0000\u0000\u01ef\u01e7\u0001\u0000\u0000"+
		"\u0000\u01f0u\u0001\u0000\u0000\u0000\u01f1\u01f2\u0003\u0082A\u0000\u01f2"+
		"\u01f3\u0003x<\u0000\u01f3w\u0001\u0000\u0000\u0000\u01f4\u01f6\u0003"+
		"p8\u0000\u01f5\u01f4\u0001\u0000\u0000\u0000\u01f5\u01f6\u0001\u0000\u0000"+
		"\u0000\u01f6\u01f7\u0001\u0000\u0000\u0000\u01f7\u01f8\u0003J%\u0000\u01f8"+
		"y\u0001\u0000\u0000\u0000\u01f9\u01fb\u0005\u000b\u0000\u0000\u01fa\u01f9"+
		"\u0001\u0000\u0000\u0000\u01fb\u01fe\u0001\u0000\u0000\u0000\u01fc\u01fa"+
		"\u0001\u0000\u0000\u0000\u01fc\u01fd\u0001\u0000\u0000\u0000\u01fd\u01ff"+
		"\u0001\u0000\u0000\u0000\u01fe\u01fc\u0001\u0000\u0000\u0000\u01ff\u0200"+
		"\u0003p8\u0000\u0200\u0201\u0003J%\u0000\u0201{\u0001\u0000\u0000\u0000"+
		"\u0202\u0204\u0005\f\u0000\u0000\u0203\u0202\u0001\u0000\u0000\u0000\u0203"+
		"\u0204\u0001\u0000\u0000\u0000\u0204}\u0001\u0000\u0000\u0000\u0205\u0207"+
		"\u0005\r\u0000\u0000\u0206\u0205\u0001\u0000\u0000\u0000\u0206\u0207\u0001"+
		"\u0000\u0000\u0000\u0207\u007f\u0001\u0000\u0000\u0000\u0208\u0209\u0003"+
		"\u0086C\u0000\u0209\u0081\u0001\u0000\u0000\u0000\u020a\u020c\u0003\u0084"+
		"B\u0000\u020b\u020a\u0001\u0000\u0000\u0000\u020b\u020c\u0001\u0000\u0000"+
		"\u0000\u020c\u0083\u0001\u0000\u0000\u0000\u020d\u020e\u0007\u0003\u0000"+
		"\u0000\u020e\u0085\u0001\u0000\u0000\u0000\u020f\u0210\u0005,\u0000\u0000"+
		"\u0210\u0211\u0003\u0088D\u0000\u0211\u0213\u0005+\u0000\u0000\u0212\u0214"+
		"\u0003\u0088D\u0000\u0213\u0212\u0001\u0000\u0000\u0000\u0213\u0214\u0001"+
		"\u0000\u0000\u0000\u0214\u0217\u0001\u0000\u0000\u0000\u0215\u0217\u0003"+
		"\u0088D\u0000\u0216\u020f\u0001\u0000\u0000\u0000\u0216\u0215\u0001\u0000"+
		"\u0000\u0000\u0217\u0087\u0001\u0000\u0000\u0000\u0218\u0219\u0007\u0004"+
		"\u0000\u0000\u0219\u0089\u0001\u0000\u0000\u0000\u021a\u0228\u0005(\u0000"+
		"\u0000\u021b\u0223\u0005&\u0000\u0000\u021c\u021e\u0003\u0006\u0003\u0000"+
		"\u021d\u021c\u0001\u0000\u0000\u0000\u021e\u021f\u0001\u0000\u0000\u0000"+
		"\u021f\u021d\u0001\u0000\u0000\u0000\u021f\u0220\u0001\u0000\u0000\u0000"+
		"\u0220\u0222\u0001\u0000\u0000\u0000\u0221\u021d\u0001\u0000\u0000\u0000"+
		"\u0222\u0225\u0001\u0000\u0000\u0000\u0223\u0221\u0001\u0000\u0000\u0000"+
		"\u0223\u0224\u0001\u0000\u0000\u0000\u0224\u0226\u0001\u0000\u0000\u0000"+
		"\u0225\u0223\u0001\u0000\u0000\u0000\u0226\u0228\u0005\'\u0000\u0000\u0227"+
		"\u021a\u0001\u0000\u0000\u0000\u0227\u021b\u0001\u0000\u0000\u0000\u0228"+
		"\u008b\u0001\u0000\u0000\u0000\u0229\u022b\u0003\u008eG\u0000\u022a\u0229"+
		"\u0001\u0000\u0000\u0000\u022a\u022b\u0001\u0000\u0000\u0000\u022b\u022c"+
		"\u0001\u0000\u0000\u0000\u022c\u022d\u0003\u0088D\u0000\u022d\u008d\u0001"+
		"\u0000\u0000\u0000\u022e\u022f\u0003\u0088D\u0000\u022f\u0230\u0005\u000e"+
		"\u0000\u0000\u0230\u0232\u0001\u0000\u0000\u0000\u0231\u022e\u0001\u0000"+
		"\u0000\u0000\u0232\u0233\u0001\u0000\u0000\u0000\u0233\u0231\u0001\u0000"+
		"\u0000\u0000\u0233\u0234\u0001\u0000\u0000\u0000\u0234\u008f\u0001\u0000"+
		"\u0000\u0000\u0235\u0237\u0005\u000f\u0000\u0000\u0236\u0235\u0001\u0000"+
		"\u0000\u0000\u0236\u0237\u0001\u0000\u0000\u0000\u0237\u0091\u0001\u0000"+
		"\u0000\u0000G\u0097\u009f\u00a4\u00aa\u00ae\u00b4\u00ba\u00be\u00c1\u00c3"+
		"\u00c7\u00cd\u00d1\u00d7\u00d9\u00e8\u00f1\u00f7\u00fb\u00fe\u0103\u0106"+
		"\u010b\u0112\u0117\u011c\u0121\u0123\u0125\u0129\u012c\u012f\u0134\u0137"+
		"\u013a\u0141\u0147\u014c\u0153\u0158\u015a\u0161\u0168\u016d\u0171\u0183"+
		"\u0186\u018b\u0192\u019a\u019e\u01a5\u01b1\u01be\u01c3\u01c8\u01eb\u01ef"+
		"\u01f5\u01fc\u0203\u0206\u020b\u0213\u0216\u021f\u0223\u0227\u022a\u0233"+
		"\u0236";
	public static final ATN _ATN =
		new ATNDeserializer().deserialize(_serializedATN.toCharArray());
	static {
		_decisionToDFA = new DFA[_ATN.getNumberOfDecisions()];
		for (int i = 0; i < _ATN.getNumberOfDecisions(); i++) {
			_decisionToDFA[i] = new DFA(_ATN.getDecisionState(i), i);
		}
	}
}