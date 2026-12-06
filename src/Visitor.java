import java.util.Comparator;

/** A park visitor. Identity is based on the visitor's numeric ID. */
public final class Visitor extends Person implements Comparable<Visitor> {
    /** Orders visitors by name, then by ticket type for matching names. */
    public static final Comparator<Visitor> BY_NAME_THEN_TICKET = new Comparator<Visitor>() {
        @Override
        public int compare(Visitor first, Visitor second) {
            int byName = first.getName().compareToIgnoreCase(second.getName());
            return byName != 0 ? byName : first.getTicketType().compareToIgnoreCase(second.getTicketType());
        }
    };

    private final String ticketType;

    public Visitor(String id, String name, int age) {
        this(id, name, age, "General");
    }

    public Visitor(String id, String name, int age, String ticketType) {
        super(id, name, age);
        this.ticketType = TextFields.required(ticketType, "Ticket type");
    }

    public String getTicketType() {
        return ticketType;
    }

    /**
     * Orders visitors by age for display. Equality uses ID, so this ordering
     * can group different people at the same age and is intended for list sorting.
     */
    @Override
    public int compareTo(Visitor other) {
        return Integer.compare(getAge(), other.getAge());
    }

    @Override
    public boolean equals(Object other) {
        if (!(other instanceof Visitor)) {
            return false;
        }
        Visitor visitor = (Visitor) other;
        return getId().equals(visitor.getId());
    }

    @Override
    public int hashCode() {
        return getId().hashCode();
    }

    @Override
    public String toString() {
        return super.toString() + ", ticket " + ticketType;
    }
}
