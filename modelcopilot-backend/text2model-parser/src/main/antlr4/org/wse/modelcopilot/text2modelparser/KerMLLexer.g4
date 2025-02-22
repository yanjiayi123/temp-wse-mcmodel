lexer grammar KerMLLexer;

// Keywords
PUBLIC: 'public';
PRIVATE: 'private';
PROTECTED: 'protected';
DEPENDENCY: 'dependency';
FROM: 'from';
TO: 'to';
COMMENT: 'comment';
ABOUT: 'about';
LOCALE: 'locale';
DOC: 'doc';
REP: 'rep';
LANGUAGE: 'language';
NAMESPACE: 'namespace';
ALIAS: 'alias';
FOR: 'for';
IMPORT: 'import';
ALL: 'all';
STANDARD: 'standard';
LIBRARY: 'library';
PACKAGE: 'package';
FILTER: 'filter';
ABSTRACT: 'abstract';
TYPE: 'type';
SPECIALIZATION: 'specialization';
SPECIALIZES: 'specializes';
CONJUGATION: 'conjugation';
CONJUGATES: 'conjugates';
CONJUGATE: 'conjugate';
DISJOINING: 'disjoining';
DISJOINT: 'disjoint';
UNIONS: 'unions';
INTERSECTS: 'intersects';
DIFFERENCES: 'differences';
MEMBER: 'member';
CLASSFIER: 'classfier';
SUBCLASSFIER: 'subclassfier';
SUBTYPE: 'subtype';
METADATA: 'metadata';
TRUE: 'true';
FALSE: 'false';
NULL: 'null';
FEATURE: 'feature';
REDEFINES: 'redefines';
BY: 'by';
TYPED: 'typed';
METACLASS: 'metaclass';
OF: 'of';
FLOW: 'flow';
SUCCESSION: 'succession';
INTERACTION: 'interaction';
EXPR: 'expr';
BOOL: 'bool';
PREDICATE: 'predicate';
RETURN: 'return';
CLASS: 'class';
STRUCT: 'struct';
ASSOC: 'assoc';
CONNECTOR: 'connector';
BINDING: 'binding';
FIRST: 'first';
THEN: 'then';
STEP: 'step';
BEHAVIOR: 'behavior';
FUNCTION: 'function';
REFERENCES: 'references';

// Names
UNRESTRICTED_NAME // 匹配单引号中任意字符
    : '\'' (~['\\] | '\\' .)* '\'';

DECIMAL_VALUE: [0-9]+;

EXP_VALUE: DECIMAL_VALUE ('e' | 'E') ('+' | '-')? DECIMAL_VALUE;

ID: [a-zA-Z_] [a-zA-Z0-9_]*;

STRING_VALUE: '"' (~['\\] | '\\' .)*? '"';

REGULAR_COMMENT: '/*' .*? '*/' ;

// Separators
LBRACE: '{';
RBRACE: '}';
LPARENT: '(';
RPARENT: ')';
LBRACKET: '[';
RBRACKET: ']';
SEMI: ';';
COMMA: ',';
DOT: '.';
AT: '@';


// Operators
GT : '>';
LT : '<';
ASSIGN: '=';
DEFINED_BY: ':';
DEFINE: ':=';
SPECIALIZE: ':>';
REFERENCE: '::>';
REDEFINE: ':>>';
STAR: '*';
DOUBLE_STAR: '**';
DOUBLE_COLON: '::';
DOTDOT: '..';
DOT_QUESTION_MARK: '.?';
ARROW: '->';
NOT: '~';


