package no.uio.aeroscript.ast.stmt;

import java.util.HashMap;

import no.uio.aeroscript.ast.expr.Expression;
import no.uio.aeroscript.runtime.RuntimeState;
import no.uio.aeroscript.type.Memory;
import no.uio.aeroscript.type.Point;

public class MoveAction extends Statement {
    private final Expression x;
    private final Expression y;
    private final Expression distance;
    private final boolean isToPoint;
    private final Expression time;
    private final Expression speed;

    public MoveAction(Expression x, Expression y, Expression distance, boolean isToPoint,
                      Expression time, Expression speed) {
        this.x = x;
        this.y = y;
        this.distance = distance;
        this.isToPoint = isToPoint;
        this.time = time;
        this.speed = speed;
    }

    @Override
    public void execute(RuntimeState state) {
        Point current = state.getPosition();
        float t = time != null ? (float) time.evaluate() : 0;   // time
        float s = speed != null ? (float) speed.evaluate() : 0; // speed
        float cost;

        if (isToPoint) {
            float newX = (float) x.evaluate();                  // target x
            float newY = (float) y.evaluate();                  // target y
            float dx = newX - current.getX();                   // current x
            float dy = newY - current.getY();                   // current y
            float dist = (float) Math.sqrt(dx * dx + dy * dy);  // Euclidean distance

            cost = dist * 0.7f + t * 0.1f + s * 1f;
            state.setPosition(new Point(newX, newY));
            state.addDistance(dist);

            System.out.println("Moved to point (" + newX + ", " + newY + ") - Battery used: "+ cost);
        } else {
            float d = (float) distance.evaluate();
            Point newPos = new Point(current.getX() + d, current.getY()); // adding distance to x
            state.setPosition(newPos);
            state.addDistance(d);

            cost = d * 0.5f + t * 0.1f + s * 1f;
            System.out.println("Moved forward by " + d + " meters - Battery used: "+ cost);
        }

        state.consumeBattery(cost);
    }

    @Override
    public void execute(RuntimeState state, HashMap<Memory, Object> heap) {
        super.execute(state, heap); // reuse heap sync logic
    }
}
