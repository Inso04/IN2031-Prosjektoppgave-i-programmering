package no.uio.aeroscript.ast.stmt;

public class DockAction extends Statement {
    @Override
    public void execute() {
        System.out.println("Returning to base...");
        //TODO: update runtime state (pos (0,0), battery usage, etc)
    }
}
