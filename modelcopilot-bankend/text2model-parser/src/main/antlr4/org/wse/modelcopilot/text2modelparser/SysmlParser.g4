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
    : packageMember+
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
    | (LBRACE
        packageMember
    RBRACE)
    ;


//------package elements-----------
definitionElement//TODO
    : package
    | partDefinition
    | enumerationDefinition
    ;

usageElement
    : nonOccurrenceUsageElement
    | occurrenceUsageElement
    ;


//---------parts-------------
partDefinition
    : occurrenceDefinitionPrefix PART DEF definition
    ;

partUsage
    : occurrenceUsagePrefix partUsageKeyword usage
    ;

partUsageKeyword
    : PART
    ;

//-----------Definitions-----------
definition
    : definitionDeclaration definitionBody
    ;

definitionDeclaration//TODO
    : identification?
    ;

definitionBody//TODO
    : SEMI
    ;

//--------------Usages----------------
usage
    : usageDeclaration? usageCompletion
    ;

usageDeclaration
    : featureDeclaration
    ;

usageCompletion
    : valuePart? usageBody
    ;

usageBody
    : definitionBody
    ;

valuePart
    : featureValue
    ;

featureValue
    : (EQL | ASSIGN | DEFAULT (EQL | ASSIGN)) ownedExpression
    ;

//------------Body Elements-----------
nonOccurrenceUsageElement//TODO
    : enumerationUsage
    ;

occurrenceUsageElement//TODO
    : structureUsageElement
    ;

structureUsageElement//TODO
    : partUsage
    ;

//------------Enumerations------------
enumerationDefKeyword
    : ENUM DEF
    ;

enumerationUsageKeyword
    : ENUM
    ;

enumerationDefinition
    : enumerationDefKeyword definitionDeclaration enumerationBody
    ;

enumerationBody//TODO
    : SEMI
    | LBRACE
      enumerationUsageMember*
      RBRACE
    ;

enumerationUsageMember
    : memberPrefix enumeratedValue
    ;

enumeratedValue//TODO
    : enumerationUsageKeyword? usage
    ;

enumerationUsage//TODO
    : 'usagePrefix'* enumerationUsageKeyword usage
    ;

//------------Occurrences-------------
occurrenceDefinitionPrefix//TODO
    : 'occurrenceDefinitionPrefix'?
    ;

occurrenceUsagePrefix//TODO
    : 'occurrenceUsagePrefix'?
    ;

//------------Features-------------
featureDeclaration//TODO
    : identification
    ;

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

//-----------Kerml Expressions------------
ownedExpression//TODO
    : 'ownedExpression'?
    ;