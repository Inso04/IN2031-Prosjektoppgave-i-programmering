package no.uio.aeroscript.ast.stmt;

import java.util.HashMap;
import no.uio.aeroscript.ast.expr.Expression;
import no.uio.aeroscript.runtime.RuntimeState;
import no.uio.aeroscript.type.Memory;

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
        float a = (float) amount.evaluate();                    // getting altitude
        float t = time != null ? (float) time.evaluate() : 0;   // getting time
        float s = speed != null ? (float) speed.evaluate() : 0; // getting speed
        float cost = a * 0.6f + t * 0.1f + s *1f;               // battery usage formula

        System.out.println("Ascending by "+ a +" meters - Battery used: "+ cost);
        state.setAltitude(state.getAltitude() + a); // old altitude + new
        state.consumeBattery(cost);
    }

    @Override
    public void execute(RuntimeState state, HashMap<Memory, Object> heap) {
        super.execute(state, heap); // reuse heap sync logic
    }
}