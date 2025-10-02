package no.uio.aeroscript.ast.stmt;

import java.util.HashMap;

import no.uio.aeroscript.ast.expr.Expression;

public class DescendAction extends Statement {
    private final Expression amount;
    private final boolean toGround;
    private final HashMap<String, Object> heap;

    public DescendAction(Expression amount, HashMap<String, Object> heap) {
        this.amount = amount;
        this.toGround = false;
        this.heap = heap;

    }

    public DescendAction(boolean toGround, HashMap<String, Object> heap) {
        this.amount = null;
        this.toGround = toGround;
        this.heap = heap;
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
