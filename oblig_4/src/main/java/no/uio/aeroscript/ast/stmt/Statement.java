package no.uio.aeroscript.ast.stmt;

import java.util.HashMap;

import no.uio.aeroscript.runtime.RuntimeState;
import no.uio.aeroscript.type.Memory;

public abstract class Statement {
    public abstract void execute(RuntimeState state);

    public void execute(RuntimeState state, HashMap<Memory, Object> heap) {
        execute(state);
        if (heap != null && heap.containsKey(Memory.VARIABLES)) {
            @SuppressWarnings("unchecked")
            HashMap<String, Object> vars = (HashMap<String, Object>) heap.get(Memory.VARIABLES);
            vars.put("current position", state.getPosition());
            vars.put("altitude", state.getAltitude());
            vars.put("battery level", state.getBattery());
            vars.put("distance travelled", state.getDistanceTravelled());
        }
    }
}
