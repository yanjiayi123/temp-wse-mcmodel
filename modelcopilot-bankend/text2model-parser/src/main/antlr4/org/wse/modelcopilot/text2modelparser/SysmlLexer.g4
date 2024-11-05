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

// Names
UNRESTRICTED_NAME
    : '\'' (~['\\] | '\\' .)* '\''

    //TODO
    ;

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


WS: [ \t\r\n]+ -> skip;