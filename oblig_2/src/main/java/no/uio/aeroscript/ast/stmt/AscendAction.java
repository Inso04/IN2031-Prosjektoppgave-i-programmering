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


        heap.put("battery", (Float)heap.get("battery") - calcBatteryUsage(delta_z));
        //TODO: Change name to something unlikely
        heap.put("z", (Float)heap.get("z") + delta_z); 
        // TODO: update altitude in runtime state
    }


    private Float calcBatteryUsage(Float z) { 

        Float time = 0f;
        Float speed = 0f;
        if(heap.containsKey("time")) { time = (Float)heap.get("time"); }
        if(heap.containsKey("speed")) { speed = (Float)heap.get("speed"); }
        
        return z * 0.6f + time * 0.1f + speed * 1;
    }
}