/**
 * Represents a visitor admitted to the theme park.
 * <p>
 * Beyond the shared {@link Person} details, a visitor holds a ticket type.
 * The class implements {@link Comparable} so visitors can be ordered directly
 * by age, and it overrides {@link #equals(Object)} and {@link #hashCode()} so
 * two references to the same person (same ID) are recognised as equal by the
 * collections used elsewhere in the system.
 */
public class Visitor extends Person implements Comparable<Visitor> {

    /** Ticket type used by the convenience constructor. */
    private static final String DEFAULT_TICKET_TYPE = "Adult";

    /** Ticket type held by this visitor, for example "Adult", "Child" or "Concession". */
    private final String ticketType;

    /**
     * Full constructor.
     *
     * @param id         unique numeric visitor ID (positive)
     * @param name       full name of the visitor
     * @param age        age of the visitor in years
     * @param ticketType ticket type (must not be blank)
     * @throws IllegalArgumentException if any argument is missing or invalid
     */
    public Visitor(int id, String name, int age, String ticketType) {
        super(id, name, age);
        if (ticketType == null || ticketType.isBlank()) {
            throw new IllegalArgumentException("Visitor ticket type must not be blank.");
        }
        this.ticketType = ticketType.trim();
    }

    /**
     * Convenience constructor that defaults the ticket type to "Adult".
     *
     * @param id   unique numeric visitor ID (positive)
     * @param name full name of the visitor
     * @param age  age of the visitor in years
     */
    public Visitor(int id, String name, int age) {
        this(id, name, age, DEFAULT_TICKET_TYPE);
    }

    /**
     * Returns the visitor's ticket type.
     *
     * @return ticket type
     */
    public String getTicketType() {
        return ticketType;
    }

    /**
     * Two visitors are considered the same person when they share the same ID.
     * {@code hashCode()} is overridden together with {@code equals()} so the
     * equality contract holds in hash-based collections such as a
     * {@code HashSet}.
     *
     * @param o object to compare against
     * @return true if the visitors have the same ID
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Visitor)) {
            return false;
        }
        Visitor other = (Visitor) o;
        return getId() == other.getId();
    }

    @Override
    public int hashCode() {
        return Integer.hashCode(getId());
    }

    /**
     * Orders visitors by age (youngest first). For visitors of the same age,
     * the ID is used as a tie-breaker so the ordering is consistent.
     *
     * @param other the visitor to compare against
     * @return a negative integer, zero, or a positive integer as this visitor
     *         is younger than, the same age as, or older than the other visitor
     */
    @Override
    public int compareTo(Visitor other) {
        int byAge = Integer.compare(getAge(), other.getAge());
        if (byAge != 0) {
            return byAge;
        }
        return Integer.compare(getId(), other.getId());
    }

    /**
     * Returns the visitor's details in a readable form, appending the ticket
     * type to the shared person details.
     *
     * @return readable summary of this visitor
     */
    @Override
    public String toString() {
        return "Visitor { " + super.toString() + " | Ticket: " + ticketType + " }";
    }
}
a