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
program : (expression)* EOF;

expression : 'ex'/* Insert expressions */; # expression definisjon, plus/minus har lavere presedens
multExpr : ; # definerer multiplikasjon
negExpr : ; # definerer negasjon
element : ; # definerer mulige elementer

point : 'p'/* Insert point */; # grammatikk for point
range : 'r'/* Insert range */; # grammatikk for range
