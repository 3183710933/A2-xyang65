/**
 * Represents a generic person in the theme park: either a member of staff or a
 * visitor.
 * <p>
 * This abstract class holds the information shared by every kind of person:
 * a numeric ID (numbers only), a name and an age. Shared validation and the
 * readable {@link #toString()} formatting are written once here so the
 * concrete subclasses do not duplicate them.
 * <p>
 * Design decisions:
 * <ul>
 *     <li>Fields are {@code private}: external code can read them through
 *         getters but cannot set them directly, so an object can never be put
 *         into an invalid state after construction (encapsulation).</li>
 *     <li>The class is {@code abstract}: a generic "plain person" with no
 *         role makes no sense, so it cannot be instantiated directly.</li>
 *     <li>Every argument is validated in the constructor before the fields
 *         are assigned.</li>
 * </ul>
 */
public abstract class Person {

    /** Numeric identifier unique to this person (numbers only, positive). */
    private final int id;

    /** Full name of the person. */
    private final String name;

    /** Age of the person in whole years. */
    private final int age;

    /**
     * Full constructor. Validates every argument before the object is created.
     *
     * @param id   unique numeric ID of the person (must be a positive number)
     * @param name full name of the person (must not be blank)
     * @param age  age of the person in years (must be between 0 and 120)
     * @throws IllegalArgumentException if any argument is missing or invalid
     */
    protected Person(int id, String name, int age) {
        if (id <= 0) {
            throw new IllegalArgumentException("Person ID must be a positive number.");
        }
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Person name must not be blank.");
        }
        if (age < 0 || age > 120) {
            throw new IllegalArgumentException("Person age must be between 0 and 120.");
        }
        this.id = id;
        this.name = name.trim();
        this.age = age;
    }

    /**
     * Returns the person's numeric ID.
     *
     * @return numeric ID
     */
    public int getId() {
        return id;
    }

    /**
     * Returns the person's full name.
     *
     * @return full name
     */
    public String getName() {
        return name;
    }

    /**
     * Returns the person's age.
     *
     * @return age in years
     */
    public int getAge() {
        return age;
    }

    /**
     * Returns the shared person details in a readable form. Subclasses call
     * this method and append their own role-specific information, so the
     * common formatting is written only once.
     *
     * @return readable summary of the shared person details
     */
    @Override
    public String toString() {
        return "ID: " + id
                + " | Name: " + name
                + " | Age: " + age;
    }
}
