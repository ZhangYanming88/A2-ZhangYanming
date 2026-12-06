/** An attraction that performs even when the audience is empty. */
public final class Show extends Attraction {
    public Show(String id, String name, int capacity) {
        this(id, name, capacity, 0);
    }

    /** Recreates a show with its previous cycle count from a backup. */
    Show(String id, String name, int capacity, int cycles) {
        super(id, name, capacity, cycles);
    }

    @Override
    protected String cycleRefusalReason() {
        return null;
    }
}
