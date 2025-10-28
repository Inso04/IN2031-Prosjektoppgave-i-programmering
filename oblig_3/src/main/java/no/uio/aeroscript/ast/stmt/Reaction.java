package no.uio.aeroscript.ast.stmt;

import no.uio.aeroscript.runtime.RuntimeState;

public class Reaction extends Statement {
    private final String eventType; // "obstacle", "low_battery", "message"
    private final String messageId; // for message events like "launch"
    private final String targetMode; // ex.: "TakeOff"

    public Reaction(String eventType, String messageId, String targetMode) {
        this.eventType = eventType; // "low battery" or "message"
        this.messageId = messageId; // ex.: "start" (for message)
        this.targetMode = targetMode; // ex.: "takeoff"
    }

    public String getEventType() { return eventType; }
    public String getMessageId() { return messageId; }
    public String getTargetMode() { return targetMode; }

    public void register(RuntimeState state) {
        String eventKey = (eventType.equals("message") && messageId != null)
                ? "message[" + messageId + "]"
                : eventType;

        if (!state.getListeners().containsKey(eventKey)) {
            state.registerListener(eventKey, () -> {
                System.out.println("[Reaction triggered] " + eventKey + " -> " + targetMode);
                state.enterMode(targetMode);
            });
            System.out.println("[Reaction registered] " + eventKey + " -> " + targetMode + "\n");
        }
    }

    @Override
    public void execute(RuntimeState state) {
        // originally had the code in register(),
        // but it caused duplication registration and prints which just was confusing to read
    }

    @Override
    public String toString() {
        if ("message".equals(eventType))
            return "on message [" + messageId + "] -> " + targetMode;
        return "on " + eventType + " -> " + targetMode;
    }
}
