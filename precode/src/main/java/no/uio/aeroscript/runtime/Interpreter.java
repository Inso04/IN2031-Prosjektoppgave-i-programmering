package no.uio.aeroscript.runtime;

import no.uio.aeroscript.antlr.AeroScriptBaseVisitor;
import no.uio.aeroscript.antlr.AeroScriptParser;
import no.uio.aeroscript.ast.expr.*;
import no.uio.aeroscript.ast.stmt.*;
import no.uio.aeroscript.type.*;

import java.util.*;

/* For now, let us just ignore interrupts, will need to build
 * an interrupt lookup table and introduce a message queue later... */
public class Interpreter extends AeroScriptBaseVisitor<Object> {
    private HashMap<Memory, Object> heap;
    //private Stack<Statement> stack;
    private ArrayList<Statement> statements;
    //private HashMap<String, ArrayList<Statement>> methodTable = new HashMap<>();
    private HashMap<String, Execution> executionTable = new HashMap<>();
    private Execution startExecution;

    public Interpreter(HashMap<Memory, Object> heap, ArrayList<Statement> statements) {
        this.heap = heap;
        this.statements = statements;
    }

    @Override
    public Object visitPoint(AeroScriptParser.PointContext ctx) {
        Expression xNode = (Expression) visit(ctx.expression(0));
        Expression yNode = (Expression) visit(ctx.expression(1));
        float x = Float.parseFloat(xNode.evaluate().toString());
        float y = Float.parseFloat(yNode.evaluate().toString());
        return new Point(x, y);
    }

    @Override
    public Object visitRange(AeroScriptParser.RangeContext ctx) {
        Expression startNode = (Expression) visit(ctx.expression(0));
        Expression endNode = (Expression) visit(ctx.expression(1));
        float start = Float.parseFloat(startNode.evaluate().toString());
        float end = Float.parseFloat(endNode.evaluate().toString());
        return new Range(start, end);
    }

    /* Program = list of executions */
    @Override
    public ArrayList<Execution> visitProgram(AeroScriptParser.ProgramContext ctx) {
        ArrayList<Execution> executions = new ArrayList<>();
        for (AeroScriptParser.ExecutionContext ectx : ctx.execution()) {
            Execution exec = (Execution) visit(ectx);
            executions.add(exec);
            executionTable.put(exec.getName(), exec);
            if (exec.isStart()) startExecution = exec;
        }
        return executions;
    }

    @Override
    public Object visitExecution(AeroScriptParser.ExecutionContext ctx) {
        String name = ctx.ID().get(0).getText();
        boolean isStart = ctx.getText().startsWith("->");
        String nextExecution = ctx.ID().size() > 1 ? ctx.ID().get(1).getText() : null;

        ArrayList<Statement> stmts = new ArrayList<>();
        for (AeroScriptParser.StatementContext sctx : ctx.statement()) {
            Statement stmt = (Statement) visit(sctx);
            stmts.add(stmt);
        }

        return new Execution(name, isStart, nextExecution, stmts);
    }

    @Override
    public Statement visitStatement(AeroScriptParser.StatementContext ctx) {
        return visitAction(ctx.action());
    }

    @Override
    public Statement visitAction(AeroScriptParser.ActionContext ctx) {
        Expression time = null;
        Expression speed = null;

        // optional time/speed expressions
        if (ctx.timeExp != null)
            time = visitExpression(ctx.timeExp);
        if (ctx.speedExp != null)
            speed = visitExpression(ctx.speedExp);

        // ---- Dock ----
        if (ctx.acDock() != null) {
            return new DockAction();
        }

        // ---- Move ----
        if (ctx.acMove() != null) {
            AeroScriptParser.AcMoveContext mctx = ctx.acMove();
            if (mctx.point() != null) {
                Expression x = visitExpression(mctx.point().left);
                Expression y = visitExpression(mctx.point().right);
                return new MoveAction(x, y, null, true, time, speed);
            } else if (mctx.NUMBER() != null) {
                Expression dist = new NumberExpression(Float.parseFloat(mctx.NUMBER().getText()));
                return new MoveAction(null, null, dist, false, time, speed);
            }
        }

        // ---- Turn ----
        if (ctx.acTurn() != null) {
            AeroScriptParser.AcTurnContext tctx = ctx.acTurn();
            Expression angle = visitExpression(tctx.expression());
            String dir = tctx.getText().contains("left") ? "LEFT" : "RIGHT";
            return new TurnAction(dir, angle, time, speed);
        }

        // ---- Ascend ----
        if (ctx.acAscend() != null) {
            AeroScriptParser.AcAscendContext actx = ctx.acAscend();
            Expression amount = visitExpression(actx.expression());
            return new AscendAction(amount, time, speed);
        }

        // ---- Descend ----
        if (ctx.acDecend() != null) {
            AeroScriptParser.AcDecendContext dctx = ctx.acDecend();
            if (dctx.expression() != null) {
                Expression amount = visitExpression(dctx.expression());
                return new DescendAction(amount, false, time, speed);
            } else {
                return new DescendAction(null, true, time, speed);
            }
        }
        return null; // should never happen
    }

    /* Expressions */
    public Expression visitExpression(AeroScriptParser.ExpressionContext ctx) {
        return switch (ctx) {
            case AeroScriptParser.PlusExpContext pex -> visitPlusExp(pex);
            case AeroScriptParser.MinusExpContext pex -> visitMinusExp(pex);
            case AeroScriptParser.TimesExpContext pex -> visitTimesExp(pex);
            case AeroScriptParser.NumExpContext pex -> visitNumExp(pex);
            case AeroScriptParser.NegExpContext pex -> visitNegExp(pex);
            case AeroScriptParser.ParentExpContext pex -> visitParentExp(pex);
            case AeroScriptParser.RangeExpContext pex -> visitRangeExp(pex);
            case AeroScriptParser.PointExpContext pex -> visitPointExp(pex);
            default -> new NumberExpression((float) 0) ;
        };
    }

    @Override
    public Expression visitPlusExp(AeroScriptParser.PlusExpContext ctx){
        Expression left = visitExpression(ctx.left);
        Expression right = visitExpression(ctx.right);
        return new OperationExpression("SUM",left, right);
    }
    @Override
    public Expression visitMinusExp(AeroScriptParser.MinusExpContext ctx){
        Expression left = visitExpression(ctx.left);
        Expression right = visitExpression(ctx.right);
        return new OperationExpression("SUB",left, right);
    }
    @Override
    public Expression visitTimesExp(AeroScriptParser.TimesExpContext ctx){
        Expression left = visitExpression(ctx.left);
        Expression right = visitExpression(ctx.right);
        return new OperationExpression("MUL",left, right);
    }
    @Override
    public Expression visitNumExp(AeroScriptParser.NumExpContext ctx){
        return new NumberExpression(Float.parseFloat(ctx.NUMBER().getText()));
    }
    @Override
    public Expression visitNegExp(AeroScriptParser.NegExpContext ctx){
        return new NegNumberExpression(visitExpression(ctx.expression())) ;
    }
    @Override
    public Expression visitParentExp(AeroScriptParser.ParentExpContext ctx){
        return visitExpression(ctx.expression());
    }
    @Override
    public Expression visitPointExp(AeroScriptParser.PointExpContext ctx){
        Expression left = visitExpression(ctx.point().left);
        Expression right = visitExpression(ctx.point().right);
        return new PointExpression(left, right);
    }
    @Override
    public Expression visitRangeExp(AeroScriptParser.RangeExpContext ctx){
        Expression left = visitExpression(ctx.range().left);
        Expression right = visitExpression(ctx.range().right);
        return new RangeExpression(left, right);
    }

    // helper methods
    public Execution getStartExecution() {
        return startExecution;
    }

    public Execution getExecution(String name) {
        return executionTable.get(name);
    }
}
