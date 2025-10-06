package no.uio.aeroscript.runtime;

import no.uio.aeroscript.type.Point;

public class RuntimeState {
    private Point position;
    private float altitude;
    private float battery;
    private float distanceTravelled;

    public RuntimeState(Point start, float battery) {
        this.position = new Point(start.getX(), start.getY());
        this.altitude = 0.0f;
        this.battery = battery;
        this.distanceTravelled = 0.0f;
    }

    public Point getPosition() { return position; }
    public void setPosition(Point p) { this.position = p; }

    public float getAltitude() { return altitude; }
    public void setAltitude(float altitude) { this.altitude = altitude; }

    public float getBattery() { return battery; }
    public void setBattery(float battery) { this.battery = battery; }

    public float getDistanceTravelled() { return distanceTravelled; }
    public void addDistance(float d) { this.distanceTravelled += d; }

    public void consumeBattery(float cost) {
        battery -= cost;
        if (battery <= 0) {
            throw new RuntimeException("Battery depleted! Drone shutting down.");
        }
    }

    /**
     * Helper: calculates the Euclidean distance between the current position
     * and a target point.
     */
    public float distanceTo(Point target) {
        float dx = target.getX() - position.getX();
        float dy = target.getY() - position.getY();
        return (float) Math.sqrt(dx*dx + dy*dy);
    }

    @Override
    public String toString() {
        return "Position: " + position +
                ", Altitude: " + altitude +
                ", Distance: " + distanceTravelled +
                ", Battery: " + battery;
    }
}
