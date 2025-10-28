package no.uio.aeroscript.ast.stmt;

import java.util.HashMap;

import no.uio.aeroscript.ast.expr.Expression;
import no.uio.aeroscript.runtime.RuntimeState;
import no.uio.aeroscript.type.Memory;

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
        float t = time != null ? (float) time.evaluate() : 0;   // time
        float s = speed != null ? (float) speed.evaluate() : 0; // speed
        float cost;

        if (toGround) {
            float a = state.getAltitude(); // gets current for battery calc
            cost = calcBatteryUsage(a, t, s);
            System.out.println("Descending to ground - Battery used: "+ cost);
            state.setAltitude(0f);
        } else {
            float a = (float) amount.evaluate(); // gets the specified amount for decending
            cost = calcBatteryUsage(a, t, s);
            System.out.println("Descending by " + a + " meters - Battery used: "+ cost);
            if (state.getAltitude() - a < 0) {
                state.setAltitude(0f); // clamp
            } else {
                state.setAltitude(state.getAltitude() - a); // current - specified amount
            }
        }

        state.consumeBattery(cost);
    }

    // both specified and toGround use same calculation
    private float calcBatteryUsage(float a, float t, float s) {
        return a * 0.2f + t * 0.1f + s * 1f;
    }
    
    @Override
    public void execute(RuntimeState state, HashMap<Memory, Object> heap) {
        super.execute(state, heap); // reuse heap sync logic
    }
}
