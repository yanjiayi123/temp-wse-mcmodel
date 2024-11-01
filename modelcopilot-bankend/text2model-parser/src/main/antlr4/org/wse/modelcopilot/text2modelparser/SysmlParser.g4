grammar SysmlParser;

import SysmlLexer;

/*options {
    tokenVocab = SysmlLexer;
}*/

root
    : rootNamespace
    ;

rootNamespace
    : packageBodyElement*
    ;


//--------package-----------
packageBodyElement//TODO
    : packageMember
    ;

packageMember
    : memberPrefix (definitionElement | usageElement)+
    ;

package
    :
    packageDeclaration packageBody
    ;

// package声明
packageDeclaration
    : PACKAGE identification?
    ;

packageBody //TODO
    : SEMI
    ;


//------package elements-----------
definitionElement//TODO
    : package
    ;

usageElement: 'usage';//TODO


//----------basic elements----------
// 可见性前缀
memberPrefix
    : visibilityIndicator?
    ;

visibilityIndicator
    : PUBLIC | PRIVATE | PROTECTED
    ;

// 变量名
identification
    :LT declaredShortName = name GT ( declaredName = name )?
    | declaredName = name
    ;

name
    : ID | UNRESTRICTED_NAME
    ;