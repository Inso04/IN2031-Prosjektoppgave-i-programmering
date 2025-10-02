package no.uio.aeroscript.ast.stmt;

import no.uio.aeroscript.ast.expr.Expression;

public class DescendAction extends Statement {
    private final Expression amount;
    private final boolean toGround;

    public DescendAction(Expression amount) {
        this.amount = amount;
        this.toGround = false;
    }

    public DescendAction(boolean toGround) {
        this.amount = null;
        this.toGround = toGround;
    }

    @Override
    public void execute() {
        if (toGround) {
            System.out.println("Descending to ground");
            //TODO: set altitude = 0
        } else {
            float z = (float) amount.evaluate();
            System.out.println("Descending by "+ z);
            //TODO: decrease altitiude
        }
    }
}
