package no.uio.aeroscript.ast.expr;

import no.uio.aeroscript.type.Point;

public class OperationExpression extends Expression {
    private final String operation;
    private final Expression left;
    private final Expression right;

    public OperationExpression(String operation, Expression left, Expression right) {
        this.operation = operation;
        this.left = left;
        this.right = right;
    }

    @Override
    public void print(){
        System.out.print("OperationNode(");
        this.left.print();
        System.out.print(" " + this.operation + " ");
        this.right.print();
        System.out.print(")\n");
    }

    @Override
    public Object evaluate() {
        // Implement method to evaluate the various expressions
        // Added the code from assignment 1 to the precode since it used the calculator example 
        return switch (operation) {
            case "NEG" -> -(float)left.evaluate();
            case "PLUS" -> (float)left.evaluate() + (float)right.evaluate();
            case "MINUS" -> (float)left.evaluate() - (float)right.evaluate();
            case "TIMES" -> (float)left.evaluate() * (float)right.evaluate();
            case "RANDOM" -> {
                float low = (float) left.evaluate();
                float high = (float) right.evaluate();
                yield low + (float)(Math.random() * (high - low));
            }
            case "POINT" -> {
                float x = (float) left.evaluate();
                float y = (float) right.evaluate();
                yield new Point(x, y);
            }
            default -> throw new IllegalArgumentException("Invalid operation: " + operation);
        };
    }
}
