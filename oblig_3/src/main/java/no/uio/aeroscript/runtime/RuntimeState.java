package no.uio.aeroscript.runtime;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

import no.uio.aeroscript.ast.stmt.Execution;
import no.uio.aeroscript.ast.stmt.Reaction;
import no.uio.aeroscript.ast.stmt.Statement;
import no.uio.aeroscript.type.Memory;
import no.uio.aeroscript.type.Point;

public class RuntimeState {
    private Point position;
    private float altitude;
    private float battery;
    private float distanceTravelled;

    private final HashMap<Memory, Object> heap;
    private final Map<String, Runnable> eventListeners = new HashMap<>();
    private Execution currentExecution;
    private final Map<String, Execution> executionTable = new HashMap<>();

    private boolean lowBatteryTriggered = false;
    private boolean executionChanged = false;

    public RuntimeState(Point start, float battery, HashMap<Memory, Object> heap) {
        this.position = new Point(start.getX(), start.getY());
        this.altitude = 0.0f;
        this.battery = battery;
        this.distanceTravelled = 0.0f;
        this.heap = heap;
    }

    public Point getPosition() { return position; }
    public void setPosition(Point p) { this.position = p; }

    public float getAltitude() { return altitude; }
    public void setAltitude(float altitude) { this.altitude = altitude; }

    public float getBattery() { return battery; }
    public void setBattery(float battery) { this.battery = battery; }

    public float getDistanceTravelled() { return distanceTravelled; }
    public void addDistance(float d) { this.distanceTravelled += d; }

    public Execution getCurrentExecution() { return currentExecution; }
    public void setCurrentExecution(Execution exec) { this.currentExecution = exec; }

    public boolean hasExecutionChanged() { return executionChanged; }
    public void clearExecutionChangedFlag() {executionChanged = false; }

    public Map<String, Runnable> getListeners() { return eventListeners; }

    public void addExecution(Execution exec) { executionTable.put(exec.getName(), exec); }

    public void consumeBattery(float cost) {
        battery -= cost;
        System.out.printf("[Battery] Remaining: %.2f%%\n\n", battery);

        if (battery <= 0) {
            altitude = 0;
            throw new RuntimeException("\n[CRITICAL] Battery depleted! Drone shutting down. - Current position: "+ getPosition());
        }

        if (battery < 20 && eventListeners.containsKey("low battery") && !lowBatteryTriggered) {
            System.out.printf("[EVENT] Low battery detected (%.2f%%)\n", battery);
            lowBatteryTriggered = true;
            System.out.println("[CRITICAL] Battery almost empty! Trying to land. - Current position: "+ getPosition());
            triggerEvent("low battery");
            throw new RuntimeException("Will stop reading further"); // stop program from reading

        }
    }

    public void registerListener(String event, Runnable handler) {
        eventListeners.put(event, handler);
        System.out.println("[Listener] Registered for event: " + event);
    }

    public void triggerEvent(String event) {
        Runnable listener = eventListeners.get(event);
        if (listener != null) {
            System.out.println("[Trigger] Event fired: " + event);
            listener.run(); // handler registered by Reaction.execute()
        } else {
            System.out.println("[Trigger] No listener for event: " + event);
        }
    }

    public void enterMode(String modeName) {
        Execution next = executionTable.get(modeName);
        if (next == null) {
            System.err.println("[ERROR] Tried to enter unknown mode: " + modeName);
            return;
        }

        System.out.println("\n==============================");
        System.out.println("[Transition] Switching to mode: " + modeName);
        System.out.println("==============================\n");
        
        // print available message triggers for this mode
        currentExecution = next;
                
        try {
            String nextMode;
            do {
                nextMode = currentExecution.execute(this, heap);
                if (nextMode != null) {
                    next = executionTable.get(nextMode);
                    if (next == null) {
                        System.err.println("[ERROR] Tried to enter unknown mode: "+ nextMode);
                        break;
                    }
                    System.out.println("\n==============================");
                    System.out.println("[Transition] Switching to mode: " + nextMode);
                    System.out.println("==============================\n");

                    // Print trigger for new mode 
                    currentExecution = next;
                    //writeMessage(currentExecution);
                }
            } while (nextMode != null);
        } catch (RuntimeException e) {
            System.err.println(e.getMessage()); // print only the critical message itself, don't want dupes
            System.err.println("[ABORTING EXECUTION]");
        }
    }

    public void writeMessage(Execution exec) {
        if (exec == null) return;

        ArrayList<String> messageIds = new ArrayList<>();
        
        for (Statement stmt : exec.getStatements()) {
            if (stmt instanceof Reaction reaction) {
                if ("message".equals(reaction.getEventType()) && reaction.getMessageId() != null)  {
                    messageIds.add(reaction.getMessageId());
                }
            }
        }
        if (!messageIds.isEmpty()) {
            String msgList = String.join("\" or \"", messageIds);
            System.out.println("Write '" + msgList + "' to continue\n");
        }
    }

    @Override
    public String toString() {
        return "Position: " + position +
                ", Altitude: " + altitude +
                ", Distance: " + distanceTravelled +
                ", Battery: " + battery;
    }
}
