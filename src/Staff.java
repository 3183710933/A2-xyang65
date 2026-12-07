/**
 * Represents a member of park staff who operates attractions and carries out
 * safety inspections.
 * <p>
 * Beyond the shared {@link Person} details, a staff member has a role
 * (position) within the park. The inspection behaviour is delegated to the
 * {@link Inspectable} object itself: this class only coordinates the
 * inspection lifecycle (start, record outcome, finish) through the shared
 * {@code Inspectable} contract, so the same method works for a ride and for a
 * toilet even though those types share no common ancestor.
 */
public class Staff extends Person {

    /** Default role used by the convenience constructor. */
    private static final String DEFAULT_ROLE = "Operator";

    /** Role / position of this staff member, for example "Senior Operator". */
    private final String role;

    /**
     * Full constructor.
     *
     * @param id   unique numeric staff ID (positive)
     * @param name full name of the staff member
     * @param age  age of the staff member in years
     * @param role role / position within the park (must not be blank)
     * @throws IllegalArgumentException if any argument is missing or invalid
     */
    public Staff(int id, String name, int age, String role) {
        super(id, name, age);
        if (role == null || role.isBlank()) {
            throw new IllegalArgumentException("Staff role must not be blank.");
        }
        this.role = role.trim();
    }

    /**
     * Convenience constructor that defaults the role to "Operator". It chains
     * to the full constructor so shared validation is not duplicated.
     *
     * @param id   unique numeric staff ID (positive)
     * @param name full name of the staff member
     * @param age  age of the staff member in years
     */
    public Staff(int id, String name, int age) {
        this(id, name, age, DEFAULT_ROLE);
    }

    /**
     * Returns the staff member's role.
     *
     * @return role / position
     */
    public String getRole() {
        return role;
    }

    /**
     * Carries out a safety inspection on anything that is
     * {@linkplain Inspectable inspectable}.
     * <p>
     * The item is closed while the inspection is under way, the outcome is
     * recorded, and the item is reopened afterwards. Every step prints a clear
     * message because the console output is the only window into the running
     * system.
     *
     * @param item the inspectable ride, toilet or other facility
     */
    public void performInspection(Inspectable item) {
        if (item == null) {
            System.out.println("[WARNING] No inspectable item was supplied for inspection.");
            return;
        }

        System.out.println("[INSPECTION] " + getName() + " (staff ID " + getId()
                + ") begins inspecting " + item.getInspectableName() + ".");
        item.startInspection();

        // The inspection passes in this simulation; the outcome is recorded
        // on the item through the shared contract.
        String outcome = "Passed";
        item.finishInspection(outcome);
        System.out.println("[INSPECTION] " + getName() + " finished inspecting "
                + item.getInspectableName() + ": " + outcome + ".");
    }

    /**
     * Returns the staff member's details in a readable form, appending the
     * role to the shared person details.
     *
     * @return readable summary of this staff member
     */
    @Override
    public String toString() {
        return "Staff { " + super.toString() + " | Role: " + role + " }";
    }
}
