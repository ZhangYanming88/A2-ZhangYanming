/** A staff member who can operate an attraction or inspect an inspectable item. */
public final class Staff extends Person {
    private final String role;

    public Staff(String id, String name, int age, String role) {
        super(id, name, age);
        this.role = TextFields.required(role, "Role");
    }

    public String getRole() {
        return role;
    }

    /** Starts an inspection so attempted use can be observed while the item is closed. */
    public void beginInspection(Inspectable item) {
        item.beginInspection(this);
    }

    /** Records the inspection's result and reopens the item. */
    public void finishInspection(Inspectable item, String outcome) {
        item.finishInspection(this, outcome);
    }

    @Override
    public String toString() {
        return super.toString() + ", role " + role;
    }
}
