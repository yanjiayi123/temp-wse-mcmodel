grammar KerMLExpressions;

import KerMLLexer;

ownedExpressionMember
    : ownedRelatedElement = ownedExpression
    ;

ownedExpression
// 和spec不同
    : conditionalExpression
    ;

ownedExpressionReference
    : ownedRelationship = ownedExpressionMember
    ;

conditionalExpression
// 和spec不同
    : nullCoalescingExpression
    | operator = conditionalOperator nullCoalescingExpression '?' ownedExpressionReference 'else' ownedExpressionReference
    ;

conditionalOperator
    : 'if'
    ;

nullCoalescingExpression
// 规则都不在spec中
    : impliesExpression (operator = nullCoalescingOperator operand += impliesExpressionReference)*
    ;

nullCoalescingOperator
    : '??'
    ;

impliesExpressionReference
    : ownedRelationship = impliesExpressionMember
    ;

impliesExpressionMember
    : ownedRelatedElement = impliesExpression
    ;

impliesExpression
    : orExpression (operator = impliesOperator operand += orExpressionReference)*
    ;

impliesOperator
    : 'implies'
    ;

orExpressionReference
    : ownedRelationship = orExpressionMember
    ;

orExpressionMember
    : ownedRelatedElement = orExpression
    ;

orExpression
    : xorExpression (orOperator xorExpression
      		        | conditionalOrOperator xorExpressionReference)*
    ;

orOperator
    : '|'
    ;

conditionalOrOperator
    : 'or'
    ;

xorExpressionReference
    : ownedRelationship = xorExpressionMember
    ;

xorExpressionMember
    : ownedRelatedElement = xorExpression
    ;

xorExpression
    : andExpression (operator = xorOperator operand += andExpression )*
    ;

xorOperator
    : 'xor'
    ;

andExpression
    : equalityExpression ( andOperator equalityExpression
      		             | conditionalAndOperator equalityExpressionReference)*
    ;

andOperator
    : '&'
    ;

conditionalAndOperator
    : 'and'
    ;

equalityExpressionReference
    : ownedRelationship = equalityExpressionMember
    ;

equalityExpressionMember
    : ownedRelatedElement = equalityExpression
    ;

equalityExpression
    : classificationExpression (operator = equalityOperator operand += classificationExpression )*
    ;

equalityOperator
    : '==' | '!=' | '===' | '!=='
    ;

classificationExpression
    : relationalExpression ( classificationTestOperator typeReferenceMember
      	                   | castOperator typeResultMember )?
    | selfReferenceExpression classificationTestOperator typeReferenceMember
    | metadataReference metaClassificationTestOperator typeReferenceMember
    | selfReferenceExpression castOperator typeResultMember
    | metadataReference metaCastOperator typeResultMember
    ;

classificationTestOperator
    : 'hastype' | 'istype' | '@'
    ;

metaClassificationTestOperator
    : '@@'
    ;

castOperator
    : 'as'
    ;

metaCastOperator
    : 'meta'
    ;

metadataReference
    : referencedElement = qualifiedName
    ;

typeReferenceMember
    : ownedRelatedElement = typeReference
    ;

typeResultMember
    : ownedRelatedElement = typeReference
    ;

typeReference
    : ownedRelationship = referenceTyping
    ;

referenceTyping
    : qualifiedName
    ;

selfReferenceExpression
    : ownedRelationship = selfReferenceMember
    ;

selfReferenceMember
    : ownedRelatedElement = emptyFeature
    ;

emptyFeature
//{SysML::Feature}
    :
    ;

relationalExpression
    : rangeExpression (operator = relationalOperator operand += rangeExpression)*
    ;

relationalOperator
    : '<' | '>' | '<=' | '>='
    ;

rangeExpression
    : additiveExpression (operator = '..' operand += additiveExpression)?
    ;

additiveExpression
    : multiplicativeExpression (operator = additiveOperator operand += multiplicativeExpression)*
    ;

additiveOperator
    : '+' | '-'
    ;

multiplicativeExpression
    : exponentiationExpression (operator = multiplicativeOperator operand += exponentiationExpression)*
    ;

multiplicativeOperator
    : '*' | '/' | '%'
    ;

exponentiationExpression
    : unaryExpression (operator = exponentiationOperator operand += exponentiationExpression)?
    ;

exponentiationOperator
    : '**' | '^'
    ;

unaryExpression
    : operator = unaryOperator operand += extentExpression
    | extentExpression
    ;

unaryOperator
    : '+' | '-' | '~' | 'not'
    ;

extentExpression
    : operator = 'all' ownedRelationship += typeResultMember
    | primaryExpression
    ;

primaryExpression
    : baseExpression ('.' featureChainMember)?
      	( (operator = '#' '(' sequenceExpression ')'
      	  | operator = '[' operand += sequenceExpression ']'
      	  | '->' referenceTyping ( bodyExpression
      	                         | functionReferenceExpression
      	                         | argumentList)
      	  | '.' bodyExpression
      	  | '.?' bodyExpression ) ( '.' featureChainMember )?
      	)*
    ;

functionReferenceExpression
    : ownedRelationship = functionReferenceMember
    ;

functionReferenceMember
    : ownedRelatedElement = functionReference
    ;

functionReference
    : ownedRelationship = referenceTyping
    ;

featureChainMember
    : qualifiedName
    | ownedFeatureChain
    ;

baseExpression
    : nullExpression
    | literalExpression
    | featureReferenceExpression
    | metadataAccessExpression
    | invocationExpression
    | bodyExpression
    | LPARENT sequenceExpression RPARENT
    ;

bodyExpression
    : ownedRelationship = expressionBodyMember
    ;

expressionBodyMember
    : ownedMemberFeature = expressionBody
    ;

expressionBody//TODO
    : 'expressionBody'
    ;

//resultExpressionMember//TODO
//    : 'resultExpressionMember'
//    ;

bodyParameterMember//TODO
    : 'bodyParameterMember'
    ;

bodyParameter//TODO
    : 'bodyParameter'
    ;

sequenceExpression
// different from spec
    : ownedExpression
      ( ','
      	| operator = ',' operand += sequenceExpression
      )?
    ;

featureReferenceExpression
    : featureReferenceMember
    ;

featureReferenceMember
    : qualifiedName
    ;

metadataAccessExpression
    : qualifiedName DOT METADATA
    ;

invocationExpression
    : ownedRelationship += ownedFeatureTyping argumentList //todo
    ;

ownedFeatureTyping
    : qualifiedName
	| ownedRelatedElement = ownedFeatureChain
    ;

ownedFeatureChain
    : featureChain
    ;

featureChain
    : ownedRelationship += ownedFeatureChaining
	( DOT ownedRelationship += ownedFeatureChaining )+
    ;

ownedFeatureChaining
    : chainingFeature = qualifiedName
    ;

argumentList
    : LPARENT (positionalArgumentList | namedArgumentList)? RPARENT
    ;

positionalArgumentList
    : ownedRelationship += argumentMember ( COMMA ownedRelationship += argumentMember )*
    ;

argumentMember
//ownedMemberParameter = Argument
    : argument
    ;

argument
//ownedRelationship += ArgumentValue
    : argumentValue
    ;

namedArgumentList
    : ownedRelationship += namedArgumentMember (COMMA ownedRelationship += namedArgumentMember)*
    ;

namedArgumentMember
// different from spec
    : ownedMemberFeature = namedArgument
    ;

namedArgument
    : parameterRedefinition ASSIGN_OP argumentValue
    ;

parameterRedefinition
    : qualifiedName
    ;

argumentValue
//value = OwnedExpression
    : ownedExpression
    ;

nullExpression
    : NULL
    | LPARENT RPARENT
    ;

literalExpression
    : literalBoolean
    | literalString
    | literalInteger
    | literalReal
    | literalInfinity
    ;

literalBoolean
    : booleanValue
    ;

booleanValue
    : TRUE | FALSE
    ;

literalString
    : STRING_VALUE
    ;

literalInteger
    : DECIMAL_VALUE
    ;

literalReal
    : realValue
    ;

realValue
    : DECIMAL_VALUE? DOT (DECIMAL_VALUE | EXP_VALUE)
    | EXP_VALUE
    ;

literalInfinity
    : STAR
    ;

identification
    : LT declaredShortName = NAME GT ( declaredName = NAME )?
    | declaredName = NAME
    ;

qualifiedName
    : ( NAME DOUBLE_COLON )* NAME
    ;


