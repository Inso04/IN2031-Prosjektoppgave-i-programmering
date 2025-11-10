package no.uio.aeroscript.runtime;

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

    @Override
    public Object visitPogram(AeroScriptParser.ProgramContext ctx) {
        if(ctx == null) retun null;

        for (AeroScriptParser.ExecutionContext ectx : ctx.execution()) {
            visit(ectx);
        }

        return null;
    }

    @Override
    public Object visitExecution(AeroScriptParser.ExecutionContext ctx) {
        for(AeroScriptParser.StatementContext sctx : ctx.statement()) {
            visit(sctx);
        }

        return null
    }

    @Override
    public Object visitStatement(AeroScriptParser.StatementContext ctx) {
        if(ctx.action() != null) return visitAction(ctx.action());
        else if(ctx.reaction() != null) return visitReaction(ctx.reaction());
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
            else if(mctx.NUMBER() != null) {
                if(visitNumber(mctx.number()) != Type.NUM) throw new TypeError("Expected number in type 'move by' statement");
            }

        }
        else {
            switch(ctx) {
                case AeroScriptParser.AcTurnContext a -> {
                    if(visitExpression(a.expression) != Type.NUM) throw new TypeError("Expected number type in 'turn by' statement");
                }
                case AeroScriptParser.AcAscendContext a -> {
                    if(visitExpression(a.expression) != Type.NUM) throw new TypeError("Expected number type in 'ascend by' statement");
                }
                case AeroScriptParser.AcDescendeContext a -> {
                    if(visitExpression(a.expression) != Type.NUM) throw new TypeError("Expected number type in 'descend by' statement");
                }
            }
        }
        if(ctx.timeExp != null && visitExpression(ctx.timeExp) != Type.NUM) throw new TypeError("Expected number type in 'for ... seconds' statement");
        if(ctx.speedExp != null && visitExpression(ctx.speedExp) != Type.NUM) throw new TypeError("Expected number type in 'at speed' statement");

        return null;
    }

    @Override
    public Object visitExpression(AeroScriptParser.ExpressionContext ctx) {
        switch(ctx) {
            case AeroScriptParser.PlusExpContext pex -> visitPlusExp(pex);
            case AeroScriptParser.MinusExpContext pex -> visitMinusExp(pex);
            case AeroScriptParser.TimesExpContext pex -> visitTimesExp(pex);
            case AeroScriptParser.NegExpContext pex -> visitNegExp(pex);
            case AeroScriptParser.ParentExpContext pex -> visitParentExp(pex);
            case AeroScriptParser.NumExpContext pex -> visitNumExp(pex);
            case AeroScriptParser.RangeExpContext pex -> visitRangeExp(pex);
            case AeroScriptParser.PointExpContext pex -> visitPointExp(pex);
            default -> Type.NUM;
        }
    }

    @Override
    public Object visitPlusExp(AeroScriptParser.PlusExpContext ctx) {
        Type left = visit(ctx.left());
        Type right = visit(ctx.right());

        if(left == Type.RANGE || right == Type.RANGE) throw new TypeError("'" + left.toString() + " + " + right.toString() + "' is not defined");
        else if(left == Type.POINT || right == Type.POINT) {
            if(left == Type.NUM || right == Type.NUM) throw new TypeError("'" + left.toString() + " + " + right.toString() + "' is not defined");
            else return Type.POINT;
        }
        else return Type.NUM;
    }

    @Override
    public Object visitMinusExp(AeroScriptParser.MinusExpContext ctx) {
        Type left = visit(ctx.left());
        Type right = visit(ctx.right());

        if(left == Type.RANGE || right == Type.RANGE) throw new TypeError("'" + left.toString() + " - " + right.toString() + "' is not defined");
        else if(left == Type.POINT || right == Type.POINT) {
            if(left == Type.NUM || right == Type.NUM) throw new TypeError("'" + left.toString() + " - " + right.toString() + "' is not defined");
            else return Type.POINT;
        }
        else return Type.NUM;
    }

    @Override
    public Object visitTimesExp(AeroScriptParser.TimesExpContext ctx) {
        Type left = visit(ctx.left());
        Type right = visit(ctx.right());

        if(left == Type.RANGE || right == Type.RANGE) throw new TypeError("'" + left.toString() + " * " + right.toString() + "' is not defined");
        else if(left == Type.POINT || right == Type.POINT) {
            if(left == Type.POINT && right == Type.POINT) throw new TypeError("'" + left.toString() + " * " + right.toString() + "' is not defined");
            else return Type.POINT;
        }
        else return Type.NUM;
    }

    @Override
    public Object visitNegExp(AeroScriptParser.NegExpContext ctx) {
        Type exp = visit(ctx.expression);

        if(exp == Type.RANGE) throw new TypeError("'" + exp.toString() "' is not defined");
        else return exp;
    }

    @Override
    public Object visitParentExp(AeroScriptParser.ParentExpContext ctx) {
        return visit(ctx.expression());
    }

    @Overide
    public Object visitNumExp(AeroScriptParser.NumExpContext ctx) {
        return Type.NUM;
    }

    @Override
    public Object visitPointExp(AeroScriptParser.PointExpContext ctx) {
        return visit(ctx.point());
    }

    @Override
    public Object visitRangeExp(AeroScriptParser.RangeExpContext ctx) {
        return visit(ctx.range());
    }

    @Override
    public Object visitPoint(AeroScriptParser.PointContext ctx) {
        Type left = visit(ctx.left());
        Type right = visit(ctx.right());

        if(left != Type.NUM) throw new TypeError("Expected " + (Type.NUM).toString() + "as 1st paramater for point construction, but got " + left.toString());
        else if(right != Type.NUM) throw new TypeError("Expected " + (Type.NUM).toString() + "as 2nd paramater for point construction, but got " + right.toString());
        else return Type.POINT;
    }

    @Override
    public Object visitRange(AeroScriptParser.RangeContext ctx) {
        Type left = visit(ctx.left());
        Type right = visit(ctx.right());

        if(left != Type.NUM) throw new TypeError("Expected " + (Type.NUM).toString() + "as 1st paramater for range construction, but got " + left.toString());
        else if(right != Type.NUM) throw new TypeError("Expected " + (Type.NUM).toString() + "as 2nd paramater for range construction, but got " + right.toString());
        else return Type.RANGE;
    }
}
