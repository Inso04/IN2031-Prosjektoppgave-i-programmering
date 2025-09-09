package no.uio.aeroscript.type;

public class Point {
    // Implement the class for the type Point
    private final float x;
    private final float y;

    public Point(float x, float y) {
        this.x = x;
        this.y = y;
    }

    public float getX() { 
        return x; 
    }
    
    public float getY() { 
        return y; 
    }

    @Override
    public String toString() {
        return "(" + x + ", " + y + ")";
    }
}
