import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Manages the whole collection of attractions for the day and the visitors
 * admitted across the park.
 * <p>
 * Collections chosen:
 * <ul>
 *     <li>A {@link HashMap} associates each attraction's ID with the attraction
 *         itself, so any attraction can be retrieved directly by its identifier
 *         in a single lookup instead of scanning every attraction.</li>
 *     <li>A {@link HashSet} holds every distinct visitor admitted today. The
 *         set removes duplicates automatically; because {@link Visitor}
 *         overrides {@code equals()} and {@code hashCode()} by ID, the same
 *         visitor attending several attractions is counted only once. This
 *         differs from an attraction's history, where the same visitor may
 *         legitimately appear more than once.</li>
 *     <li>An {@link AtomicInteger} holds the park-wide running total of visitors
 *         served. It is updated by every attraction as cycles run, so concurrent
 *         updates cannot lose a count.</li>
 * </ul>
 */
public class Park {

    /** Attractions registered in the park, keyed by attraction ID. */
    private final Map<Integer, Attraction> attractions;

    /** Distinct visitors admitted to any attraction today. */
    private final Set<Visitor> admittedVisitors;

    /** Park-wide total of visitors served, kept safe for concurrent updates. */
    private final AtomicInteger totalServed;

    /**
     * Creates an empty park.
     */
    public Park() {
        this.attractions = new HashMap<>();
        this.admittedVisitors = new HashSet<>();
        this.totalServed = new AtomicInteger(0);
    }

    /**
     * Registers an attraction in the park. An attraction with a duplicate ID
     * is rejected.
     *
     * @param attraction the attraction to register
     */
    public void registerAttraction(Attraction attraction) {
        if (attraction == null) {
            System.out.println("[WARNING] Cannot register a null attraction.");
            return;
        }
        if (attractions.containsKey(attraction.getId())) {
            System.out.println("[WARNING] Attraction ID " + attraction.getId()
                    + " is already registered; rejected " + attraction.getName() + ".");
            return;
        }
        attractions.put(attraction.getId(), attraction);
        System.out.println("[PARK] Registered " + attraction + ".");
    }

    /**
     * Retrieves an attraction directly by its identifier.
     *
     * @param id attraction ID to look up
     * @return the matching attraction, or null if no attraction has that ID
     */
    public Attraction findAttractionById(int id) {
        Attraction attraction = attractions.get(id);
        if (attraction == null) {
            System.out.println("[PARK] No attraction found with ID " + id + ".");
        } else {
            System.out.println("[PARK] Lookup by ID " + id + " -> " + attraction.getName() + ".");
        }
        return attraction;
    }

    /**
     * Records a visitor as admitted to the park. The set keeps only distinct
     * visitors.
     *
     * @param visitor the admitted visitor
     */
    public void admitVisitor(Visitor visitor) {
        if (visitor != null) {
            admittedVisitors.add(visitor);
        }
    }

    /**
     * Returns the number of distinct visitors admitted across the whole park.
     *
     * @return distinct visitor count
     */
    public int distinctVisitorCount() {
        return admittedVisitors.size();
    }

    /**
     * Runs one cycle on the attraction and tallies the visitors served: each
     * served visitor is recorded in the distinct-visitor set and the park-wide
     * total is increased.
     *
     * @param attraction the attraction to operate
     * @return number of visitors served in the cycle
     */
    public int runCycleAndTally(Attraction attraction) {
        if (attraction == null) {
            return 0;
        }
        int served = attraction.runCycle();
        if (served > 0) {
            for (Visitor visitor : attraction.getLastCycleServed()) {
                admitVisitor(visitor);
            }
            totalServed.addAndGet(served);
        }
        return served;
    }

    /**
     * Adds a number of served visitors to the park-wide total directly. Used
     * by the concurrent demonstration where each attraction reports its own
     * count after its cycle.
     *
     * @param count number of visitors served
     */
    public void recordVisitorsServed(int count) {
        if (count > 0) {
            totalServed.addAndGet(count);
        }
    }

    /**
     * Returns the park-wide running total of visitors served.
     *
     * @return total served count
     */
    public int getTotalServed() {
        return totalServed.get();
    }

    /**
     * Returns all registered attractions as a collection, used for park-wide
     * reporting and backup.
     *
     * @return collection of registered attractions
     */
    public Collection<Attraction> getAttractions() {
        return attractions.values();
    }

    /**
     * Reports how busy every attraction has been: waiting visitors, "seats"
     * served so far (the same visitor attending multiple times counts multiple
     * seats) and cycles run.
     */
    public void reportAttractionLoad() {
        System.out.println("--- Park attraction load report ---");
        if (attractions.isEmpty()) {
            System.out.println("  (no attractions registered)");
            return;
        }
        for (Attraction attraction : attractions.values()) {
            System.out.println("  * " + attraction.getName()
                    + " (ID " + attraction.getId() + ")"
                    + " | Waiting: " + attraction.waitingLineSize()
                    + " | Seats served: " + attraction.historyCount()
                    + " | Cycles: " + attraction.getCycleCount());
        }
    }

    /**
     * Reports the number of distinct visitors admitted across the park.
     */
    public void reportDistinctVisitors() {
        System.out.println("--- Park distinct visitors ---");
        System.out.println("  Distinct visitors admitted today: " + distinctVisitorCount());
    }
}
