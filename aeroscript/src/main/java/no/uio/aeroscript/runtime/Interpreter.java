package no.uio.aeroscript.runtime;

import no.uio.aeroscript.antlr.AeroScriptBaseVisitor;
import no.uio.aeroscript.antlr.AeroScriptParser;
import no.uio.aeroscript.ast.expr.Node;
import no.uio.aeroscript.ast.expr.NumberNode;
import no.uio.aeroscript.ast.expr.OperationNode;

public class Interpreter extends AeroScriptBaseVisitor<Object> {
    @Override
    public Node visitExpression(AeroScriptParser.ExpressionContext ctx) {
        // Add implementation here

        if(ctx.NUMBER() != null) {
            return new NumberNode(Float.parseFloat(ctx.NUMBER().getText()));
        }
        
        // -- expr
        if(ctx.NEG() != null) {
            Node expr = (Node)visit(ctx.num1);
            return new OperationNode("NEG", expr, null);
        }

        // expr +|-|* expr
        if(ctx.PLUS() != null) {
            Node expr1 = (Node) visit(ctx.num1);
            Node expr2 = (Node) visit(ctx.num2);
            return new OperationNode("PLUS", expr1, expr2);
        }
        if(ctx.MINUS() != null) {
            Node expr1 = (Node) visit(ctx.num1);
            Node expr2 = (Node) visit(ctx.num2);
            return new OperationNode("MINUS", expr1, expr2);
        }
        if(ctx.TIMES() != null) {
            Node expr1 = (Node) visit(ctx.num1);
            Node expr2 = (Node) visit(ctx.num2);
            return new OperationNode("TIMES", expr1, expr2);
        }

        // random range[low,high]?
        if(ctx.RANDOM() != null) {
            if(ctx.range() != null) {
                Node low = (Node) visit(ctx.range().num1);
                Node high = (Node) visit(ctx.range().num2);
                return new OperationNode("RANDOM", low, high);
            }
            return new OperationNode("RANDOM", null, null);
        }

        // point (x,y)
        if(ctx.POINT() != null) {
            Node x = (Node) visit(ctx.point().num1);
            Node y = (Node) visit(ctx.point().num2);
            return new OperationNode("POINT", x, y);
        }

        // (expr)
        if (ctx.LPAREN() != null) {
            Node expr = (Node) visit(ctx.num1);
            return expr;
        }

        // calculator har 2 Numbernode
        return new NumberNode(Float.parseFloat(ctx.NUMBER().getText()));
    }
}
