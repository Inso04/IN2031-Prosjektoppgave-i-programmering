package no.uio.aeroscript.ast.expr;

import no.uio.aeroscript.type.Point;

public class OperationNode extends Node {
    private final String operation;
    private final Node left;
    private final Node right;

    public OperationNode(String operation, Node left, Node right) {
        this.operation = operation;
        this.left = left;
        this.right = right;
    }

    @Override
    public Object evaluate() {
        // Implement method to evaluate the various expressions
        return switch (operation) {
            case "NEG" -> -(float)left.evaluate();
            case "PLUS" -> (float)left.evaluate() + (float)right.evaluate();
            case "MINUS" -> (float)left.evaluate() - (float)right.evaluate();
            case "TIMES" -> (float)left.evaluate() * (float)right.evaluate();
            case "RANDOM" -> {
                if(left != null && right != null) {
                    float low = (float) left.evaluate();
                    float high = (float) right.evaluate();
                    yield low + Math.random() * (high - low);
                }
                else {
                    yield Math.random();
                }
            }
            case "POINT" -> {
                float x = (float) left.evaluate();
                float y = (float) right.evaluate();
                yield new Point(x, y);
            }
            default -> throw new IllegalArgumentException("Invalid operation" + operation);
        };

        // fra calculator eksempelet
        /*
        case "SUM" -> left.evaluate() + right.evaluate();
        case "SUB" -> left.evaluate() - right.evaluate();
        case "MUL" -> left.evaluate() * right.evaluate();
        case "DIV" -> left.evaluate() / right.evaluate();
        case "MOD" -> left.evaluate() % right.evaluate();
        default -> throw new IllegalArgumentException("Invalid operation: " + operation);
        */
    }
}
