lexer grammar SysmlLexer;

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
REDEFINES: 'redefines';
DEFAULT: 'default';
ENUM: 'enum';
PORT: 'port';
SPECIALIZES: 'specializes';
STANDARD: 'standard';
LIBRARY: 'library';
ITEM: 'item';
ATTRIBUTE: 'attribute';
ABSTRACT: 'abstract';
VARIATION: 'variation';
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
SUBSETS: 'subsets';
REFERENCES: 'references';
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
SPECIALIZATION: ':>';
REFERENCE: '::>';
REDEFINE: ':>>';
STAR: '*';
DOUBLE_STAR: '**';
DOUBLE_COLON: '::';
DOTDOT: '..';
DOT_QUESTION_MARK: '.?';
ARROW: '->';


WS: [ \t\r\n\u000C]+ -> channel(HIDDEN);
LINE_COMMENT: '//' ~[\r\n]*    -> channel(HIDDEN);