package no.uio.aeroscript.ast.stmt;

import java.util.HashMap;

import no.uio.aeroscript.ast.expr.Expression;
import no.uio.aeroscript.runtime.RuntimeState;
import no.uio.aeroscript.type.Memory;

public class TurnAction extends Statement {
    private final String direction;
    private final Expression angle;
    private final Expression time;
    private final Expression speed;

    public TurnAction(String direction, Expression angle, Expression time, Expression speed) {
        this.direction = direction != null ? direction : "RIGHT"; // default is right
        this.angle = angle;
        this.time = time;
        this.speed = speed;
    }

    @Override
    public void execute(RuntimeState state) {
        float a = (float) angle.evaluate();                     
        float t = time != null ? (float) time.evaluate() : 0;   // time
        float s = speed != null ? (float) speed.evaluate() : 0; // speed
        float cost = a * 0.3f + t * 0.1f + s * 1f;

        System.out.println("Turning " + direction + " by " + a + " degrees - Battery used: "+ cost);
        state.consumeBattery(cost);
    }

    @Override
    public void execute(RuntimeState state, HashMap<Memory, Object> heap) {
        super.execute(state, heap); // reuse heap sync logic
    }
}
