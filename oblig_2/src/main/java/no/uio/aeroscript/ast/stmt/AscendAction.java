package no.uio.aeroscript.ast.stmt;

import no.uio.aeroscript.ast.expr.Expression;

public class AscendAction extends Statement {
    private final Expression amount;

    public AscendAction(Expression amount) {
        this.amount = amount;
    }

    @Override
    public void execute() {
        float z = (float) amount.evaluate();
        System.out.println("Ascending by " + z);
        // TODO: update altitude in runtime state
    }
}
