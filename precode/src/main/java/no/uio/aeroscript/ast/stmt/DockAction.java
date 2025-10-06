package no.uio.aeroscript.ast.stmt; 
import no.uio.aeroscript.runtime.RuntimeState; 
import no.uio.aeroscript.type.Point; 

public class DockAction extends Statement { 
    @Override 
    public void execute(RuntimeState state) { 
        System.out.println("Returning to base..."); 
        state.setPosition(new Point(0, 0)); 
        
        float alt = state.getAltitude(); 
        float time = 0f; float speed = 0f; 
        float cost = alt + time * 0.1f + speed * 1f; 

        state.consumeBattery(cost); 
        state.setAltitude(0); 
        
        System.out.println("Dock complete. Final stats:"); 
        System.out.println("Distance travelled: " + state.getDistanceTravelled()); 
        System.out.println("Remaining battery: " + state.getBattery()); 
    } 
}