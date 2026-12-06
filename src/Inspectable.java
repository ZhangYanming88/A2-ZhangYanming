/** Common safety inspection contract for attractions and standalone facilities. */
public interface Inspectable {
    /** Closes the item until its inspection has finished. */
    void beginInspection(Staff inspector);

    /** Records the outcome and reopens the item. */
    void finishInspection(Staff inspector, String outcome);

    /** Returns whether an inspection currently prevents use. */
    boolean isClosedForInspection();

    /** Returns the latest completed result, or null if no inspection has finished. */
    String getLastInspectionResult();
}
