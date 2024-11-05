lexer grammar SysmlLexer;

// Keywords
PUBLIC: 'public';
PRIVATE: 'private';
PROTECTED: 'protected';
PACKAGE: 'package';
PART: 'part';
DEF: 'def';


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


WS: [ \t\r\n]+ -> skip;