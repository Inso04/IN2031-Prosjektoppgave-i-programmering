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
    private ArrayList<Statement> statements; // not used due to statements being stored in Execution obj
    //private HashMap<String, ArrayList<Statement>> methodTable = new HashMap<>();
    private HashMap<String, Execution> executionTable = new HashMap<>();
    private Execution startExecution;
    private Execution firstExecution;

    public Interpreter(HashMap<Memory, Object> heap, ArrayList<Statement> statements) {
        this.heap = heap;
        this.statements = statements;

        if(!heap.containsKey(Memory.VARIABLES)) {
            heap.put(Memory.VARIABLES, new HashMap<String, Object>());
        }

        @SuppressWarnings("unchecked")
        HashMap<String, Object> vars = (HashMap<String, Object>) heap.getOrDefault(Memory.VARIABLES, new HashMap<>());

        vars.putIfAbsent("initial position", new Point(0.0f, 0.0f));
        vars.putIfAbsent("current position", new Point(0.0f, 0.0f));
        vars.putIfAbsent("battery level", 100.0f);
        vars.putIfAbsent("initial battery level", 100.0f);
        vars.putIfAbsent("distance travelled", 0.0f);
        vars.putIfAbsent("altitude", 0.0f);
        vars.putIfAbsent("current mode", null);

    }

    // START ADDED TO OBLIG3
    public void setFirstExecution(Execution firstExecution) {
        // Implement for Oblig3
        this.firstExecution = firstExecution;
    }

    public Map<String, Runnable> getListeners(RuntimeState state) {
        // Implement for Oblig3
        return state.getListeners();
    }

    public Execution getFirstExecution() {
        // Implement for Oblig3
        return firstExecution;
    }
// END ADDED TO OBLIG3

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
        // handle both Action and Reaction
        if (ctx.action() != null)  return visitAction(ctx.action());
        if (ctx.reaction() != null) return (Reaction) visitReaction(ctx.reaction());
        return null;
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

    // Reaction
    @Override
    public Object visitReaction(AeroScriptParser.ReactionContext ctx) {
        String eventType;           
        String eventName = null;

        if (ctx.event().getText().startsWith("message[")) {
            eventType = "message";
            eventName = ctx.event().getChild(2).getText();
        } else if (ctx.event().getText().equals("obstacle") || ctx.event().getText().equals("low battery")) {
            eventType = ctx.event().getText();
        } else {
            throw new RuntimeException("Unknown event type in reaction");
        }

        String targetMode = ctx.ID().getText(); // Id after '->'
        return new Reaction(eventType, eventName, targetMode);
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
        return new OperationExpression("PLUS",left, right);
    }
    @Override
    public Expression visitMinusExp(AeroScriptParser.MinusExpContext ctx){
        Expression left = visitExpression(ctx.left);
        Expression right = visitExpression(ctx.right);
        return new OperationExpression("MINUS",left, right);
    }
    @Override
    public Expression visitTimesExp(AeroScriptParser.TimesExpContext ctx){
        Expression left = visitExpression(ctx.left);
        Expression right = visitExpression(ctx.right);
        return new OperationExpression("TIMES",left, right);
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
        if(ctx.range() != null) {
            Expression left = visitExpression(ctx.range().left);
            Expression right = visitExpression(ctx.range().right);
            return new RangeExpression(left, right);
        }
        else {
            Expression left = new NumberExpression((float) 0);
            Expression right = new NumberExpression((float) 1);
            return new RangeExpression(left, right);
        }
    }

    // helper methods
    public Execution getStartExecution() {
        return startExecution;
    }

    public Execution getExecution(String name) {
        return executionTable.get(name);
    }

    public HashMap<Memory, Object> getHeap() {
        return heap;
    }
}
