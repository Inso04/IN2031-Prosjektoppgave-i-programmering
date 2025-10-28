package no.uio.aeroscript.ast.stmt; 
import java.util.HashMap;

import no.uio.aeroscript.runtime.RuntimeState;
import no.uio.aeroscript.type.Memory;
import no.uio.aeroscript.type.Point; 

public class DockAction extends Statement { 
    @Override 
    public void execute(RuntimeState state) { 
        System.out.println("Returning to base..."); 
        state.setPosition(new Point(0, 0)); 
        // Antar at "base" er på punkt 0.0 og at man kan starte et mission utenfor basen
        
        float a = state.getAltitude();
        float t = 0f;
        float s = 0f; 
        float cost = a + t * 0.1f + s * 1f; 

        state.consumeBattery(cost); 
        state.setAltitude(0); 
    } 

    @Override
    public void execute(RuntimeState state, HashMap<Memory, Object> heap) {
        super.execute(state, heap); // reuse heap sync logic
    }
}