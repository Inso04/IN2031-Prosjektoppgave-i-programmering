package no.uio.aeroscript.runtime;

import no.uio.aeroscript.antlr.AeroScriptBaseVisitor;
import no.uio.aeroscript.antlr.AeroScriptParser;
import no.uio.aeroscript.ast.expr.*;
import no.uio.aeroscript.ast.stmt.*;
import no.uio.aeroscript.type.*;

import no.uio.aeroscript.error.*;



public class TypeChecker extends AeroScriptBaseVisitor<Object> {
    private AeroScriptParser.ProgramContext ctx;

    enum Type {
        NUM,
        POINT,
        RANGE,
    }

    public TypeChecker(AeroScriptParser.ProgramContext ctx){
        this.ctx = ctx;
    }

    public void check() {
        visitPogram(ctx);
    }

    public Object visitPogram(AeroScriptParser.ProgramContext ctx) {
        if(ctx == null) return null;

        for (AeroScriptParser.ExecutionContext ectx : ctx.execution()) {
            visitExecution(ectx);
        }

        return null;
    }

    @Override
    public Object visitExecution(AeroScriptParser.ExecutionContext ctx) {
        for(AeroScriptParser.StatementContext sctx : ctx.statement()) {
            visitStatement(sctx);
        }

        return null;
    }

    @Override
    public Object visitStatement(AeroScriptParser.StatementContext ctx) {
        if(ctx.action() != null) return visitAction(ctx.action());
        else if(ctx.reaction() != null) return visitReaction(ctx.reaction());

        return null;
    }

    @Override
    public Object visitAction(AeroScriptParser.ActionContext ctx) {
        if(ctx.acDock() != null) {
            //Any given expressions will be ignored
            return null;
        }
        else if(ctx.acMove() != null) {
            AeroScriptParser.AcMoveContext mctx = ctx.acMove();

            if(mctx.point() != null) {
                if(visitPoint(mctx.point()) != Type.POINT) throw new TypeError("Expected point type in 'move to' statement");
            }
        }
        else {
            if(ctx.acTurn() != null && visitExpression(ctx.acTurn().expression()) != Type.NUM) {
                throw new TypeError("Expected number type in 'turn by' statement");
            }
            if(ctx.acAscend() != null && visitExpression(ctx.acAscend().expression()) != Type.NUM) {
                throw new TypeError("Expected number type in 'ascend by' statement");
            }
            if(ctx.acDecend() != null && visitExpression(ctx.acDecend().expression()) != Type.NUM) {
                throw new TypeError("Expected number type in 'descend by' statement");
            }
        }
        if(ctx.timeExp != null && visitExpression(ctx.timeExp) != Type.NUM) throw new TypeError("Expected number type in 'for ... seconds' statement");
        if(ctx.speedExp != null && visitExpression(ctx.speedExp) != Type.NUM) throw new TypeError("Expected number type in 'at speed' statement");

        return null;
    }

    public Object visitExpression(AeroScriptParser.ExpressionContext ctx) {
        return switch(ctx) {
            case AeroScriptParser.PlusExpContext pex -> visitPlusExp(pex);
            case AeroScriptParser.MinusExpContext pex -> visitMinusExp(pex);
            case AeroScriptParser.TimesExpContext pex -> visitTimesExp(pex);
            case AeroScriptParser.NegExpContext pex -> visitNegExp(pex);
            case AeroScriptParser.ParentExpContext pex -> visitParentExp(pex);
            case AeroScriptParser.NumExpContext pex -> visitNumExp(pex);
            case AeroScriptParser.RangeExpContext pex -> visitRangeExp(pex);
            case AeroScriptParser.PointExpContext pex -> visitPointExp(pex);
            default -> Type.NUM;
        };
    }

    @Override
    public Object visitPlusExp(AeroScriptParser.PlusExpContext ctx) {
        Type left = (Type)visitExpression(ctx.left);
        Type right = (Type)visitExpression(ctx.right);

        if(left == Type.RANGE || right == Type.RANGE) throw new TypeError("'" + left.toString() + " + " + right.toString() + "' is not defined");
        else if(left == Type.POINT || right == Type.POINT) {
            if(left == Type.NUM || right == Type.NUM) throw new TypeError("'" + left.toString() + " + " + right.toString() + "' is not defined");
            else return Type.POINT;
        }
        else return Type.NUM;
    }

    @Override
    public Object visitMinusExp(AeroScriptParser.MinusExpContext ctx) {
        Type left = (Type)visitExpression(ctx.left);
        Type right = (Type)visitExpression(ctx.right);

        if(left == Type.RANGE || right == Type.RANGE) throw new TypeError("'" + left.toString() + " - " + right.toString() + "' is not defined");
        else if(left == Type.POINT || right == Type.POINT) {
            if(left == Type.NUM || right == Type.NUM) throw new TypeError("'" + left.toString() + " - " + right.toString() + "' is not defined");
            else return Type.POINT;
        }
        else return Type.NUM;
    }

    @Override
    public Object visitTimesExp(AeroScriptParser.TimesExpContext ctx) {
        Type left = (Type)visitExpression(ctx.left);
        Type right = (Type)visitExpression(ctx.right);

        if(left == Type.RANGE || right == Type.RANGE) throw new TypeError("'" + left.toString() + " * " + right.toString() + "' is not defined");
        else if(left == Type.POINT || right == Type.POINT) {
            if(left == Type.POINT && right == Type.POINT) throw new TypeError("'" + left.toString() + " * " + right.toString() + "' is not defined");
            else return Type.POINT;
        }
        else return Type.NUM;
    }

    @Override
    public Object visitNegExp(AeroScriptParser.NegExpContext ctx) {
        Type exp = (Type)visitExpression(ctx.expression());

        if(exp == Type.RANGE) { throw new TypeError("'--" + exp.toString() + "' is not defined"); }
        else return exp;
    }

    @Override
    public Object visitParentExp(AeroScriptParser.ParentExpContext ctx) {
        return visitExpression(ctx.expression());
    }

    @Override
    public Object visitNumExp(AeroScriptParser.NumExpContext ctx) {
        return Type.NUM;
    }

    @Override
    public Object visitPointExp(AeroScriptParser.PointExpContext ctx) {
        return visitPoint(ctx.point());
    }

    @Override
    public Object visitRangeExp(AeroScriptParser.RangeExpContext ctx) {
        if(ctx.range() != null) visitRange(ctx.range());
        return Type.NUM;
    }

    @Override
    public Object visitPoint(AeroScriptParser.PointContext ctx) {
        Type left = (Type)visitExpression(ctx.left);
        Type right = (Type)visitExpression(ctx.right);

        if(left != Type.NUM) throw new TypeError("Expected " + (Type.NUM).toString() + "as 1st paramater for point construction, but got " + left.toString());
        else if(right != Type.NUM) throw new TypeError("Expected " + (Type.NUM).toString() + "as 2nd paramater for point construction, but got " + right.toString());
        else return Type.POINT;
    }

    @Override
    public Object visitRange(AeroScriptParser.RangeContext ctx) {
        Type left = (Type)visitExpression(ctx.left);
        Type right = (Type)visitExpression(ctx.right);

        if(left != Type.NUM) throw new TypeError("Expected " + (Type.NUM).toString() + "as 1st paramater for range construction, but got " + left.toString());
        else if(right != Type.NUM) throw new TypeError("Expected " + (Type.NUM).toString() + "as 2nd paramater for range construction, but got " + right.toString());
        else return Type.RANGE;
    }

    @Override
    public Object visitReaction(AeroScriptParser.ReactionContext ctx) {
        return null;
    }
}
