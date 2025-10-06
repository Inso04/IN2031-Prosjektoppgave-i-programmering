package no.uio.aeroscript.ast.stmt;

import no.uio.aeroscript.ast.expr.Expression;
import no.uio.aeroscript.runtime.RuntimeState;
import no.uio.aeroscript.type.Point;

public class MoveAction extends Statement {
    private final Expression x;
    private final Expression y;
    private final Expression distance;
    private final boolean moveToPoint;
    private final Expression time;
    private final Expression speed;

    public MoveAction(Expression x, Expression y, Expression distance, boolean moveToPoint,
                      Expression time, Expression speed) {
        this.x = x;
        this.y = y;
        this.distance = distance;
        this.moveToPoint = moveToPoint;
        this.time = time;
        this.speed = speed;
    }

    @Override
    public void execute(RuntimeState state) {
        float t = time != null ? (float) time.evaluate() : 0;
        float s = speed != null ? (float) speed.evaluate() : 0;
        float cost;

        if (moveToPoint) {
            float newX = (float) x.evaluate();
            float newY = (float) y.evaluate();
            Point current = state.getPosition();
            float dx = newX - current.getX();
            float dy = newY - current.getY();
            float dist = (float) Math.sqrt(dx * dx + dy * dy);

            cost = dist * 0.7f + t * 0.1f + s * 1f;
            state.setPosition(new Point(newX, newY));
            state.addDistance(dist);

            System.out.println("Moved to point (" + newX + ", " + newY + ").");
        } else {
            float d = (float) distance.evaluate();
            Point current = state.getPosition();
            Point newPos = new Point(current.getX() + d, current.getY());
            state.setPosition(newPos);
            state.addDistance(d);

            cost = d * 0.5f + t * 0.1f + s * 1f;
            System.out.println("Moved forward by " + d + " meters.");
        }

        state.consumeBattery(cost);
    }
}
