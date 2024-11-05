lexer grammar SysmlLexer;

// Keywords
PUBLIC: 'public';
PRIVATE: 'private';
PROTECTED: 'protected';
PACKAGE: 'package';
PART: 'part';
DEF: 'def';
DEFAULT: 'default';
ENUM: 'enum';


// Names
UNRESTRICTED_NAME
    : '\'' (~['\\] | '\\' .)* '\''

    //TODO
    ;

ID: [a-zA-Z_] [a-zA-Z0-9_]*;


// Separators
LBRACE: '{';
RBRACE: '}';
SEMI: ';';


// Operators
GT : '>';
LT : '<';
EQL: '=';
ASSIGN: ':=';


WS: [ \t\r\n]+ -> skip;