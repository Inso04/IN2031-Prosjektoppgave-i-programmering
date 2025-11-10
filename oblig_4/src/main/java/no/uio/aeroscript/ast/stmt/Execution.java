package no.uio.aeroscript.ast.stmt;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import no.uio.aeroscript.runtime.RuntimeState;
import no.uio.aeroscript.type.Memory;

public class Execution {
    private final String name;
    private final boolean isStart;
    private final String nextExecution;
    private final List<Statement> statements;

    private final HashMap<String, Runnable> listeners = new HashMap<>();
    private final List<String> declare = new ArrayList<>();
    private final boolean toExec = false;

    public Execution(String name, boolean isStart, String nextExecution, List<Statement> statements) {
        this.name = name;
        this.isStart = isStart;             // '->' prefix
        this.nextExecution = nextExecution; // optional -> next execution
        this.statements = statements;
    }

    public String getName() { return name; }
    public boolean isStart() { return isStart; }
    public String getNextExecution() { return nextExecution; }
    public List<Statement> getStatements() { return statements; }

    public void addListener(String message, Runnable listener) {
        listeners.put(message, listener);
    }

    public List<String> getDeclare() {
        return declare;
    }

    public void addDeclare(String variable) {
        declare.add(variable);
    }

    public boolean getExec() {
        return toExec;
    }
    
    public String execute(RuntimeState state, HashMap<Memory, Object> heap) {
        for (Statement stmt : statements) {
            try {
                // THIS is where the execute(state, heap) method is used
                stmt.execute(state, heap);
            } catch (RuntimeException e) {
                throw e; // throw e so i wont get double low battery message
            }
        }
        state.writeMessage(this);
        return nextExecution;
    }
}