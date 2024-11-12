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
STATE: 'state';
PARALLEL: 'parallel';
ENTRY: 'entry';
DO: 'do';
EXIT: 'exit';
THEN: 'then';
ALIAS: 'alias';
FOR: 'for';
VIEW: 'view';
RENDER: 'render';
RENDERING: 'rendering';
EXPOSE: 'expose';
VIEWPOINT: 'viewpoint';


// Names
UNRESTRICTED_NAME // 匹配单引号中任意字符
    : '\'' (~['\\] | '\\' .)* '\'';

ID: [a-zA-Z_] [a-zA-Z0-9_]*;

STRING_VALUE: '"' (~['\\] | '\\' .)* '"';

REGULAR_COMMENT: '/*' (~['\\] | '\\' .)* '*/';

// Separators
LBRACE: '{';
RBRACE: '}';
SEMI: ';';
COMMA: ',';
AT: '@';


// Operators
GT : '>';
LT : '<';
EQL: '=';
COLON: ':';
ASSIGN: ':=';
SPECIALIZATION: ':>';


WS: [ \t\r\n]+ -> skip;