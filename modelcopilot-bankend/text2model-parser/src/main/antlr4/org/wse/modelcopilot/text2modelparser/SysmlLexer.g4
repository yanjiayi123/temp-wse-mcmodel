lexer grammar SysmlLexer;

// Keywords
PUBLIC: 'public';
PRIVATE: 'private';
PROTECTED: 'protected';
PACKAGE: 'package';
COMMENT: 'comment';
ABOUT: 'about';
LOCALE: 'locale';


// Names
UNRESTRICTED_NAME
    : '\'' (~['\\] | '\\' .)* '\''

    //TODO
    ;

ID: [a-zA-Z_] [a-zA-Z0-9_]*;


// Separators
SEMI: ';';


// Operators
GT : '>';
LT : '<';


WS: [ \t\r\n]+ -> skip;