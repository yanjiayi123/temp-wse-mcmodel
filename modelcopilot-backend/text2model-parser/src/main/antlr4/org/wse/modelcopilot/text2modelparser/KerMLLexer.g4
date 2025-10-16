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
CLASSIFIER: 'classifier';
SUBCLASSIFIER: 'subclassifier';
SUBTYPE: 'subtype';
METADATA: 'metadata';
TRUE: 'true';
FALSE: 'false';
NULL: 'null';
FEATURE: 'feature';
FEATURED: 'featured';
FEATURING: 'featuring';
REDEFINES: 'redefines';
REDEFINITION: 'redefinition';
BY: 'by';
TYPED: 'typed';
TYPING: 'typing';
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
IN: 'in';
OUT: 'out';
INOUT: 'inout';
COMPOSITE: 'composite';
PORTION: 'portion';
READONLY: 'readonly';
DERIVED: 'derived';
END: 'end';
CHAINS: 'chains';
INVERSE: 'inverse';
ORDERED: 'ordered';
NONUNIQUE: 'nonunique';
SUBSET: 'subset';
SUBSETS: 'subsets';
INVERTING: 'inverting';
DEFAULT: 'default';
MULTIPLICITY: 'multiplicity';
DATATYPE: 'datatype';
INV: 'inv';
CROSSES: 'crosses';

// Names
NAME: [a-zA-Z_] [a-zA-Z0-9_]* | '\'' (~['\\] | '\\' .)* '\'';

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
AT_OP: '@';


// Operators
GT : '>';
LT : '<';
ASSIGN_OP: '=';
DEFINED_BY: ':';
DEFINE: ':=';
SPECIALIZE: ':>';
REFERENCE: '::>';
REDEFINE: ':>>';
CROSS: '=>';
STAR: '*';
DOUBLE_STAR: '**';
DOUBLE_COLON: '::';
DOTDOT: '..';
DOT_QUESTION_MARK: '.?';
ARROW: '->';
NOT: '~';


WS: [ \t\r\n\u000C]+ -> channel(HIDDEN);
LINE_COMMENT: '//' ~[\r\n]*    -> channel(HIDDEN);

ML_NOTE: '//*' .*? '*/' -> channel(HIDDEN);


