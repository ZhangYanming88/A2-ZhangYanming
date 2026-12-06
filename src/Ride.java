/** An attraction whose cycles require a queue and an open inspection status. */
public final class Ride extends Attraction implements Inspectable {
    private final InspectionState inspection;

    public Ride(String id, String name, int capacity) {
        this(id, name, capacity, 0, false, null);
    }

    /** Recreates both the cycle count and the inspection state from a backup. */
    Ride(String id, String name, int capacity, int cycles, boolean closed, String lastResult) {
        super(id, name, capacity, cycles);
        inspection = new InspectionState(closed, lastResult);
    }

    @Override
    protected String cycleRefusalReason() {
        if (inspection.isClosed()) {
            return "closed for inspection";
        }
        return hasWaitingVisitors() ? null : "waiting line is empty";
    }

    @Override
    public synchronized void beginInspection(Staff inspector) {
        inspection.begin(getName(), inspector);
    }

    @Override
    public synchronized void finishInspection(Staff inspector, String outcome) {
        inspection.finish(getName(), inspector, outcome);
    }

    @Override
    public synchronized boolean isClosedForInspection() {
        return inspection.isClosed();
    }

    @Override
    public synchronized String getLastInspectionResult() {
        return inspection.getLastResult();
    }
}
