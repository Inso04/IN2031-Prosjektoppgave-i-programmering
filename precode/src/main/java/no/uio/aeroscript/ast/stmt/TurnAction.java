package no.uio.aeroscript.ast.stmt;

import no.uio.aeroscript.ast.expr.Expression;
import no.uio.aeroscript.runtime.RuntimeState;

public class TurnAction extends Statement {
    private final String direction;
    private final Expression angle;
    private final Expression time;
    private final Expression speed;

    public TurnAction(String direction, Expression angle, Expression time, Expression speed) {
        this.direction = direction;
        this.angle = angle;
        this.time = time;
        this.speed = speed;
    }

    @Override
    public void execute(RuntimeState state) {
        float a = (float) angle.evaluate();
        float t = time != null ? (float) time.evaluate() : 0;
        float s = speed != null ? (float) speed.evaluate() : 0;
        float cost = a * 0.3f + t * 0.1f + s * 1f;

        System.out.println("Turning " + direction + " by " + a + " degrees.");
        state.consumeBattery(cost);
    }
}
