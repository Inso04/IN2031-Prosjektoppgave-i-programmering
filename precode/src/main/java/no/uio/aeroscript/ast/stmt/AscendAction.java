package no.uio.aeroscript.ast.stmt;

import no.uio.aeroscript.ast.expr.Expression;
import no.uio.aeroscript.runtime.RuntimeState;

public class AscendAction extends Statement {
    private final Expression amount;
    private final Expression time;
    private final Expression speed;

    public AscendAction(Expression amount, Expression time, Expression speed) {
        this.amount = amount;
        this.time = time;
        this.speed = speed;
    }

    @Override
    public void execute(RuntimeState state) {
        float deltaZ = (float) amount.evaluate();
        float t = time != null ? (float) time.evaluate() : 0;
        float s = speed != null ? (float) speed.evaluate() : 0;
        float cost = deltaZ * 0.6f + t * 0.1f + s *1f;

        System.out.println("Ascending by "+ deltaZ +" meters.");
        state.setAltitude(state.getAltitude() + deltaZ);
        state.consumeBattery(cost);
    }
}