package no.uio.aeroscript.ast.stmt;

import java.util.List;

import no.uio.aeroscript.runtime.RuntimeState;

public class Execution {
    private final String name;
    private final boolean isStart;
    private final String nextExecution;
    private final List<Statement> statements;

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

    public String execute(RuntimeState state) {
        for (Statement stmt : statements) {
            stmt.execute(state);
        }
        return nextExecution;
    }
}

// abstraher action klasser (AcDock, AcTurn ...)