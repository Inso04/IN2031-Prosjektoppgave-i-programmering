package no.uio.aeroscript.ast.expr;

public class NumberNode extends Node {
    // Implement the NumberNode class to handle numbers
    private final Float number;

    public NumberNode(Float number) {
        this.number = number;
    }

    @Override
    public Float evaluate() {
        return number;
    }
}

