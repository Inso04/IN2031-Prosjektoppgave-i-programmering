package no.uio.aeroscript.ast.stmt;

import java.util.HashMap;

public class DockAction extends Statement {
    private final HashMap<String, Object> heap;

    public DockAction(HashMap<String, Object> heap) {
        this.heap = heap;
    }

    @Override
    public void execute() {
        System.out.println("Returning to base...");
        //TODO: update runtime state (pos (0,0), battery usage, etc)
    }
}
