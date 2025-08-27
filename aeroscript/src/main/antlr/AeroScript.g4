grammar AeroScript;

@header {
package no.uio.aeroscript.antlr;
}

// Whitespace and comments added
WS           : [ \t\r\n\u000C]+ -> channel(HIDDEN);
COMMENT      : '/*' .*? '*/' -> channel(HIDDEN) ;
LINE_COMMENT : '//' ~[\r\n]* -> channel(HIDDEN) ;

LCURL   : '{';
RCURL   : '}';
LSQUARE : '[';
RSQUARE : ']';
LPAREN  : '(';
RPAREN  : ')';

SEMI    : ';';
COMMA   : ',';

NEG     : '--';
PLUS    : '+';
MINUS   : '-';
TIMES   : '*';
RANDOM  : 'random';
POINT   : 'point';

// Keywords
NUMBER: '-'?[0-9]+('.'[0-9]+)?;

// Entry point
program : (expression)* EOF; // 0 eller flere expression til END OF FILE

expression : multExpr ((PLUS | MINUS) multExpr)*; // expression definisjon, plus/minus har lavere presedens
multExpr : negExpr (TIMES negExpr)*; // definerer multiplikasjon
negExpr : NEG negExpr | element; // definerer negasjon
element : NUMBER                // definerer mulige elementer
  | LPAREN expression RPAREN
  | point
  | range; 

point : POINT LPAREN expression COMMA expression RPAREN; // grammatikk for point
range : RANDOM LSQUARE expression COMMA expression RSQUARE; // grammatikk for range

/* 
point og range hadde orginalt ett tegn 'p'/'r' før kommentaren "Insert point/range",
men i expression.aero så bruker de ikke bokstaven men det står "random".
Derfor har jeg valgt å fjerne tegnene og heller skrive ut slik grammatikken for point og range er.
*/
