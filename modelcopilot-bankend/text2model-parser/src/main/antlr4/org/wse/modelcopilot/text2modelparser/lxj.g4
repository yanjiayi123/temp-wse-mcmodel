grammar lxj;

import SysmlLexer;
import Sysmlparser;

relationshipBody
    : SEMI | LBRACE( ownedRelationship = ownedAnnotation* )* RBRACE
    ;



//------Annotation---------

annotation
    : annotatedElement = qualifiedName // discussion
    ;

ownedAnnotation
    : ownedRelatedElement = annotatingElement*
    ;

annotatingMember
    : ownedRelatedElement = annotatingElement*
    ;

annotatingElement
    : comment|documentation|textualRepresentation|metadataUsage
    ;


//------comment-----------
comment
    : ( COMMENT identification?
      	  (ABOUT ownedRelationship = annotation*
      	     ( COMMA ownedRelationship = annotation* )* )?
      	)?
      	( LOCALE locale = STRING_VALUE )?
      	body = REGULAR_COMMENT
    ;

documentation
    : Doc identification?
    (LOCALE locale = STRING_VALUE)?
    body = REGULAR_COMMENT
    ;

//-------Textual Representation------
textualRepresentation
    :  ( REP identification? )?
          LANGUAGE language = STRING_VALUE
          body = REGULAR_COMMENT
    ;

// ±äÁ¿Ãû
qualifiedName
    : qualification? name
    ;

qualification
    : ( name '::' )+
    ;

