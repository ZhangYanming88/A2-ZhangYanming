/** Shared inspection behaviour, accessed under the owning item's monitor. */
final class InspectionState {
    private boolean closed;
    private String lastResult;

    InspectionState() {
        this(false, null);
    }

    InspectionState(boolean closed, String lastResult) {
        this.closed = closed;
        this.lastResult = lastResult == null ? null : TextFields.required(lastResult, "Inspection result");
    }

    void begin(String itemName, Staff inspector) {
        if (inspector == null) {
            throw new IllegalArgumentException("An inspection requires a staff member.");
        }
        if (closed) {
            System.out.println(itemName + " is already closed for inspection.");
            return;
        }
        closed = true;
        System.out.println(inspector.getName() + " closed " + itemName + " for inspection.");
    }

    void finish(String itemName, Staff inspector, String outcome) {
        if (inspector == null) {
            throw new IllegalArgumentException("An inspection requires a staff member.");
        }
        if (!closed) {
            System.out.println(itemName + " has no open inspection.");
            return;
        }
        lastResult = TextFields.required(outcome, "Inspection result");
        closed = false;
        System.out.println(inspector.getName() + " reopened " + itemName + ". Result: " + lastResult);
    }

    boolean isClosed() {
        return closed;
    }

    String getLastResult() {
        return lastResult;
    }
}
