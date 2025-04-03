lexer grammar SysmlLexer;

// SysML special lexical terminals
DEFINED_BY: ':' | 'defined' 'by';
SPECIALIZES: 'specializes'; // | ':>'
SUBSETS: 'subsets'; // | ':>'
REFERENCES: '::>' | 'references';
CROSSES: '=>' | 'crosses';
REDEFINES: ':>>' | 'redefines';

// Keywords
PUBLIC: 'public';
PRIVATE: 'private';
PROTECTED: 'protected';
PACKAGE: 'package';
COMMENT: 'comment';
ABOUT: 'about';
LOCALE: 'locale';
PART: 'part';
OCCURRENCE: 'occurrence';
DEF: 'def';
DOC: 'doc';
REP: 'rep';
LANGUAGE: 'language';
METADATA: 'metadata';
REF: 'ref';
DEFAULT: 'default';
ENUM: 'enum';
PORT: 'port';
STANDARD: 'standard';
LIBRARY: 'library';
ITEM: 'item';
ATTRIBUTE: 'attribute';
ABSTRACT: 'abstract';
VARIATION: 'variation';
CONSTANT: 'constant';
READONLY: 'readonly';
DERIVED: 'derived';
END: 'end';
IN: 'in';
OUT: 'out';
INOUT: 'inout';
ACTION: 'action';
PERFORM: 'perform';
VIA: 'via';
STATE: 'state';
PARALLEL: 'parallel';
ENTRY: 'entry';
DO: 'do';
EXIT: 'exit';
FIRST: 'first';
THEN: 'then';
ALIAS: 'alias';
FOR: 'for';
VIEW: 'view';
RENDER: 'render';
RENDERING: 'rendering';
EXPOSE: 'expose';
VIEWPOINT: 'viewpoint';
INDIVIDUAL: 'individual';
SNAPSHOT: 'snapshot';
TIMESLICE: 'timeslice';
EVENT: 'event';
CONNECTION: 'connection';
CONNECT: 'connect';
TO: 'to';
BINDING: 'binding';
BIND: 'bind';
SUCCESSION: 'succession';
INTERFACE: 'interface';
CALC: 'calc';
RETURN: 'return';
CONSTRAINT: 'constraint';
ASSERT: 'assert';
NOT: 'not';
DEFINED: 'defined';
BY: 'by';
ORDERED: 'ordered';
NONUNIQUE: 'nonunique';
EXHIBIT: 'exhibit';
TRANSITION: 'transition';
ACCEPT: 'accept';
IF: 'if';
ELSE: 'else';
WHILE: 'while';
LOOP: 'loop';
UNTIL: 'until';
MERGE: 'merge';
DECIDE: 'decide';
JOIN: 'join';
FORK: 'fork';
WHEN: 'when';
AFTER: 'after';
SEND: 'send';
FILTER: 'filter';
IMPORT: 'import';
ALL: 'all';
ALLOCATION: 'allocation';
ALLOCATE: 'allocate';
REQUIREMENT: 'requirement';
SUBJECT: 'subject';
ASSUME: 'assume';
REQUIRE: 'require';
FRAME: 'frame';
ACTOR: 'actor';
STAKEHOLDER: 'stakeholder';
SATISFY: 'satisfy';
CONCERN: 'concern';
VARIANT: 'variant';
CASE: 'case';
OBJECTIVE: 'objective';
ANALYSIS: 'analysis';
VERIFICATION: 'verification';
VERIFY: 'verify';
USE: 'use';
INCLUDE: 'include';
DEPENDENCY: 'dependency';
FROM: 'from';
FLOW: 'flow';
MESSAGE: 'message';
OF: 'of';
TRUE: 'true';
FALSE: 'false';
NULL: 'null';
AT: 'at';
ASSIGN: 'assign';
TERMINATE: 'terminate';

// Names
NAME: [a-zA-Z_] [a-zA-Z0-9_]* | '\'' (~['\\] | '\\' .)* '\'';

DECIMAL_VALUE: [0-9]+;

EXP_VALUE: DECIMAL_VALUE ('e' | 'E') ('+' | '-')? DECIMAL_VALUE;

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
HASH: '#';

// Operators
GT : '>';
LT : '<';
ASSIGN_OP: '=';
DEFINE: ':=';
STAR: '*';
DOUBLE_STAR: '**';
DOUBLE_COLON: '::';
DOTDOT: '..';
DOT_QUESTION_MARK: '.?';
ARROW: '->';
COLON_ARROW: ':>';


WS: [ \t\r\n\u000C]+ -> channel(HIDDEN);
LINE_COMMENT: '//' ~[\r\n]*    -> channel(HIDDEN);