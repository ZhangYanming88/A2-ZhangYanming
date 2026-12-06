/** A standalone facility that closes during safety inspections. */
public final class Toilet implements Inspectable {
    private final String name;
    private final InspectionState inspection = new InspectionState();

    public Toilet(String name) {
        this.name = TextFields.required(name, "Facility name");
    }

    /** Demonstrates whether a visitor can currently use the facility. */
    public synchronized boolean use() {
        if (inspection.isClosed()) {
            System.out.println(name + " is unavailable during the inspection.");
            return false;
        }
        System.out.println(name + " is available for use.");
        return true;
    }

    @Override
    public synchronized void beginInspection(Staff inspector) {
        inspection.begin(name, inspector);
    }

    @Override
    public synchronized void finishInspection(Staff inspector, String outcome) {
        inspection.finish(name, inspector, outcome);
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
