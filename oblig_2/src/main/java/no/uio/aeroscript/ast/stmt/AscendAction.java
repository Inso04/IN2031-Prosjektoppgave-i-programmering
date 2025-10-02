package no.uio.aeroscript.ast.stmt;

import no.uio.aeroscript.ast.expr.Expression;
import java.util.HashMap;

public class AscendAction extends Statement {
    private final Expression amount;
    private final HashMap<String, Object> heap;

    public AscendAction(Expression amount, HashMap<String, Object> heap) {
        this.amount = amount;
        this.heap = heap;
    }

    @Override
    public void execute() {
        float delta_z = (float) amount.evaluate();
        System.out.println("Ascending by " + delta_z);


        heap.put("z", (Float)heap.get("z") + delta_z); 
        // TODO: update altitude in runtime state
    }
}
