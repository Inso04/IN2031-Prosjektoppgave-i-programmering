package no.uio.aeroscript.ast.stmt;

import no.uio.aeroscript.ast.expr.Expression;

public class MoveAction extends Statement {
    private final Expression x;
    private final Expression y;
    private final Expression distance;
    private final boolean toPoint;

    public MoveAction(Expression x, Expression y) {
        this.x = x;
        this.y = y;
        this.distance = null;
        this.toPoint = true;
    }

    public MoveAction(Expression distance) {
        this.distance = distance;
        this.x = null;
        this.y = null;
        this.toPoint = false;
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
