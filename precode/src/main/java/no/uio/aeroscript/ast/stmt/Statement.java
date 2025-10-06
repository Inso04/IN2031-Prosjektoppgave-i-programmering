package no.uio.aeroscript.ast.stmt;

import no.uio.aeroscript.runtime.RuntimeState;

public abstract class Statement {
    public abstract void execute(RuntimeState state);
}
