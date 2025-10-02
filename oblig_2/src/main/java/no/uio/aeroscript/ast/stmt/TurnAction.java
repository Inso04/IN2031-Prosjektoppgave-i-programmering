package no.uio.aeroscript.ast.stmt;

import java.util.HashMap;

import no.uio.aeroscript.ast.expr.Expression;

public class TurnAction extends Statement {
    private final String direction; // left or right
    private final Expression degrees;
    private final HashMap<String, Object> heap;

    public TurnAction(String direction, Expression degrees, HashMap<String, Object> heap) {
        this.direction = direction;
        this.degrees = degrees;
        this.heap = heap;
    }

    @Override
    public void execute() {
        float deg = (float) degrees.evaluate();
        System.out.println("Turning "+ direction +" by "+ deg +" degrees");
        //TODO: update drone heading in runtime state
    }
}
