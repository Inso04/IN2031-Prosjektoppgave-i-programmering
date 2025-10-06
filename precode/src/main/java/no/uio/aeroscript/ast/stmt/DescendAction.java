package no.uio.aeroscript.ast.stmt;

import no.uio.aeroscript.ast.expr.Expression;
import no.uio.aeroscript.runtime.RuntimeState;

public class DescendAction extends Statement {
    private final Expression amount;
    private final boolean toGround;
    private final Expression time;
    private final Expression speed;

    public DescendAction(Expression amount, boolean toGround, Expression time, Expression speed) {
        this.amount = amount;
        this.toGround = toGround;
        this.time = time;
        this.speed = speed;
    }

    @Override
    public void execute(RuntimeState state) {
        float t = time != null ? (float) time.evaluate() : 0;
        float s = speed != null ? (float) speed.evaluate() : 0;
        float cost;

        if (toGround) {
            float alt = state.getAltitude();
            cost = alt * 0.2f + t * 0.1f + s * 1f;
            System.out.println("Descending to ground.");
            state.setAltitude(0f);
        } else {
            float deltaZ = (float) amount.evaluate();
            cost = deltaZ * 0.2f + t * 0.1f + s * 1f;
            System.out.println("Descending by " + deltaZ + " meters.");
            state.setAltitude(Math.max(0, state.getAltitude() - deltaZ));
        }

        state.consumeBattery(cost);
    }
}
