/** Immutable details shared by staff and visitors. */
public abstract class Person {
    private final String id;
    private final String name;
    private final int age;

    protected Person(String id, String name, int age) {
        if (id == null || !id.matches("[0-9]+")) {
            throw new IllegalArgumentException("Person ID must contain digits only.");
        }
        if (age < 0) {
            throw new IllegalArgumentException("Age cannot be negative.");
        }
        this.id = id;
        this.name = TextFields.required(name, "Name");
        this.age = age;
    }

    public final String getId() {
        return id;
    }

    public final String getName() {
        return name;
    }

    public final int getAge() {
        return age;
    }

    @Override
    public String toString() {
        return name + " [ID " + id + ", age " + age + "]";
    }
}
