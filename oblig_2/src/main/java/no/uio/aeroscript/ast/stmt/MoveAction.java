package no.uio.aeroscript.ast.stmt;

import java.util.HashMap;

import no.uio.aeroscript.ast.expr.Expression;

public class MoveAction extends Statement {
    private final Expression x;
    private final Expression y;
    private final Expression distance;
    private final boolean toPoint;
    private final HashMap<String, Object> heap;

    public MoveAction(Expression x, Expression y, HashMap<String, Object> heap) {
        this.x = x;
        this.y = y;
        this.distance = null;
        this.toPoint = true;
        this.heap = heap;
    }

    public MoveAction(Expression distance, HashMap<String, Object> heap) {
        this.distance = distance;
        this.x = null;
        this.y = null;
        this.toPoint = false;
        this.heap = heap;
    }

    @Override
    public void execute() {
        if (toPoint) {
            float newX = (float) x.evaluate();
            float newY = (float) y.evaluate();
            System.out.println("Moving to point (" + newX + ", " + newY + ")");
            //TODO: update runtime state (distance travelled, battery, etc)
        } else {
            float d = (float) distance.evaluate();
            System.out.println("Moving forward by " + d);
            //TODO: update runtime state (pos change, battery cost)
        }
    }
    
}
