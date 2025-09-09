package no.uio.aeroscript.type;

public class Range {
    // Implement the class for the type Range
    private final float low;
    private final float high;

    public Range(float low, float high) {
        this.low = low;
        this.high = high;
    }

    public float low() { 
        return low; 
    }
    public float high() { 
        return high; 
    }

    @Override
    public String toString() {
        return "[" + low + ", " + high + "]";
    }
}
