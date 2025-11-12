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
        RANGE
    }

    public TypeChecker(AeroScriptParser.ProgramContext ctx){
        this.ctx = ctx;
    }

    public void check() {
        visitProgram(ctx);
    }

    @Override
    public Object visitProgram(AeroScriptParser.ProgramContext ctx) {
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
        if(ctx.action() != null) { return visitAction(ctx.action()); }
        else if(ctx.reaction() != null) { return visitReaction(ctx.reaction()); }
        else { throw new TypeError("Unknown statement"); }
    }

    @Override
    public Object visitAction(AeroScriptParser.ActionContext ctx) {
        if(ctx.acDock() != null) {
            //Any given expressions will be ignored
            return null;
        }
        else if(ctx.acMove() != null) {
            AeroScriptParser.AcMoveContext mctx = ctx.acMove();

            if(mctx.to != null) {
                if(mctx.point() == null) { throw new TypeError("Expected point type in 'move to' statement"); }
                else if(visitPoint(mctx.point()) != Type.POINT) { throw new TypeError("Expected point type in 'move to' statement"); }
            }
        }
        else {
            if(ctx.acTurn() != null && visitExpression(ctx.acTurn().expression()) != Type.NUM) {
                throw new TypeError("Expected number type in 'turn by' statement");
            }
            if(ctx.acAscend() != null && visitExpression(ctx.acAscend().expression()) != Type.NUM) {
                throw new TypeError("Expected number type in 'ascend by' statement");
            }
            if(ctx.acDecend() != null && ctx.acDecend().toGround == null && visitExpression(ctx.acDecend().expression()) != Type.NUM) {
                throw new TypeError("Expected number type in 'descend by' statement");
            }
        }
        if(ctx.timeExp != null && visitExpression(ctx.timeExp) != Type.NUM) throw new TypeError("Expected number type in 'for ... seconds' statement");
        if(ctx.speedExp != null && visitExpression(ctx.speedExp) != Type.NUM) throw new TypeError("Expected number type in 'at speed' statement");

        return null;
    }

    public Object visitExpression(AeroScriptParser.ExpressionContext ctx) {
        /*
        if(ctx.plusExp() != null) return visitPlusExp(ctx.plusExp());
        if(ctx.minusExp() != null) return visitMinusExp(ctx.minusExp());
        if(ctx.timesExp() != null) return visitTimesExp(ctx.timesExp());
        if(ctx.negExp() != null) return visitNegExp(ctx.negExp());
        if(ctx.parentExp() != null) return visitParentExp(ctx.parentExp());
        if(ctx.numExp() != null) return Type.NUM;
        if(ctx.rangeExp() != null) return visitRangeExp(ctx.rangeExp());
        if(ctx.pointExp() != null) return visitPointExp(ctx.pointExp());
        if(ctx.plusExp() != null) return visitPLusExp;

        return Type.NUM;*/


        Object out = switch(ctx) {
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

        System.out.println(((Type)out).toString());
        return (Type)out;
    }


    @Override
    public Object visitPlusExp(AeroScriptParser.PlusExpContext ctx) {
        if(ctx.left == null || ctx.right == null) { throw new TypeError("'+' takes to arguments (argument1, argument2)"); }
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
        if(ctx.left == null || ctx.right == null) { throw new TypeError("'-' takes to arguments (argument1, argument2)"); }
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
        if(ctx.left == null || ctx.right == null) { throw new TypeError("'*' takes to arguments (argument1, argument2)"); }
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
        if(ctx.range() != null) { visitRange(ctx.range()); }
        else {
            System.out.println("it's null");
        }
        return Type.NUM;
    }

    @Override
    public Object visitPoint(AeroScriptParser.PointContext ctx) {
        if(ctx.left == null || ctx.right == null) { throw new TypeError("Point construction takes to arguments (argument1, argument2)"); }
        Type left = (Type)visitExpression(ctx.left);
        Type right = (Type)visitExpression(ctx.right);

        if(left == null) { System.out.println("whuhuhuh"); }

        if(left != Type.NUM) throw new TypeError("Expected " + (Type.NUM).toString() + " as 1st paramater for point construction, but got " + left.toString());
        else if(right != Type.NUM) throw new TypeError("Expected " + (Type.NUM).toString() + " as 2nd paramater for point construction, but got " + right.toString());
        else return Type.POINT;
    }

    @Override
    public Object visitRange(AeroScriptParser.RangeContext ctx) {
        if(ctx == null) { throw new TypeError("WHAT THE FUCK"); }
        try{
            Object t = ctx.left;
        } catch(Exception e) {
            throw new TypeError("okay ctx is not null, but .left cannot be accessed");
        }
        if(ctx.left == null || ctx.right == null) { throw new TypeError("Range construction takes to arguments (argument1, argument2)"); }
        Type left = (Type)visitExpression(ctx.expression(0));
        Type right = (Type)visitExpression(ctx.expression(1));

        if(left != Type.NUM) throw new TypeError("Expected " + (Type.NUM).toString() + " as 1st paramater for range construction, but got " + left.toString());
        else if(right != Type.NUM) throw new TypeError("Expected " + (Type.NUM).toString() + " as 2nd paramater for range construction, but got " + right.toString());
        else return Type.RANGE;
    }
    @Override
    public Object visitReaction(AeroScriptParser.ReactionContext ctx) {
        if(ctx.event() == null) {
            throw new TypeError("Expected event in reaction statement");
        }
        if(ctx.ID() == null) {
            throw new TypeError("Expected ID in reaction statement after '->'");
        }
        visitEvent(ctx.event());

        return null;
    }


    @Override
    public Object visitEvent(AeroScriptParser.EventContext ctx) {
        if (ctx.message != null && ctx.ID() == null) {
            throw new TypeError("Message event must specify an identifier, e.g. [start_tour].");
        }
        else if(ctx.obstacle == null && ctx.low_battery == null && ctx.message == null){
            throw new TypeError("Unknown event type in reaction.");
        }

        return null;
    }
}

