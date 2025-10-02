package no.uio.aeroscript.ast.stmt;

import no.uio.aeroscript.ast.expr.Expression;

public class TurnAction extends Statement {
    private final String direction; // left or right
    private final Expression degrees;

    public TurnAction(String direction, Expression degrees) {
        this.direction = direction;
        this.degrees = degrees;
    }

    @Override
    public void execute() {
        float deg = (float) degrees.evaluate();
        System.out.println("Turning "+ direction +" by "+ deg +" degrees");
        //TODO: update drone heading in runtime state
    }
}
