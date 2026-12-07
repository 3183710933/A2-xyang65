import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedList;
import java.util.List;
import java.util.Queue;

/**
 * Common superclass for every attraction in the park: a ride or a show.
 * <p>
 * Every attraction shares the same core machinery — a numeric identifier, a
 * name, a waiting line, a record of visitors already served, an assigned
 * operator, the maximum number of visitors served per cycle, and a running
 * count of cycles. All of this shared state and behaviour lives here once, so
 * the concrete subtypes do not duplicate it.
 * <p>
 * The two kinds of attraction decide whether a cycle may run in different
 * ways, so that rule is left abstract: each subtype supplies its own
 * {@link #mayRun()} and {@link #refusalReason()}, while the cycle itself is
 * driven by the shared template method {@link #runCycle()}.
 * <p>
 * Collections chosen:
 * <ul>
 *     <li>{@link LinkedList} as the waiting line: visitors are served in the
 *         exact order they arrived (FIFO) and there is no fixed cap on the
 *         queue length.</li>
 *     <li>{@link ArrayList} as the visit history: the history grows over the
 *         day, is traversed for display and may legitimately contain the same
 *         visitor more than once (served on several cycles).</li>
 * </ul>
 */
public abstract class Attraction {

    /** Numeric identifier unique to this attraction. */
    private final int id;

    /** Name of the attraction. */
    private final String name;

    /** Maximum number of visitors served in one cycle. */
    private final int batchSize;

    /** Staff member currently operating the attraction; null when unassigned. */
    private Staff operator;

    /** Visitors currently waiting, in arrival order (FIFO). */
    private final Queue<Visitor> waitingLine;

    /** Visitors already served, in service order (repeats allowed). */
    private final List<Visitor> history;

    /** Number of cycles run so far today. */
    private int cycleCount;

    /** Visitors served in the most recent cycle (empty when none served yet). */
    private List<Visitor> lastCycleServed;

    /** Whether the attraction is closed because an inspection is under way. */
    private boolean closedForInspection;

    /**
     * Full constructor.
     *
     * @param id        unique numeric attraction ID (positive)
     * @param name      attraction name (must not be blank)
     * @param batchSize maximum visitors served per cycle (must be positive)
     * @throws IllegalArgumentException if any argument is missing or invalid
     */
    protected Attraction(int id, String name, int batchSize) {
        if (id <= 0) {
            throw new IllegalArgumentException("Attraction ID must be a positive number.");
        }
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Attraction name must not be blank.");
        }
        if (batchSize <= 0) {
            throw new IllegalArgumentException("Batch size must be a positive number.");
        }
        this.id = id;
        this.name = name.trim();
        this.batchSize = batchSize;
        this.waitingLine = new LinkedList<>();
        this.history = new ArrayList<>();
        this.lastCycleServed = new ArrayList<>();
        this.cycleCount = 0;
        this.closedForInspection = false;
    }

    // ------------------------------------------------------------------
    // Operator management
    // ------------------------------------------------------------------

    /**
     * Assigns a staff member to operate this attraction.
     *
     * @param staff the staff member to assign (must not be null)
     */
    public void assignOperator(Staff staff) {
        if (staff == null) {
            System.out.println("[WARNING] Cannot assign a null operator to " + name + ".");
            return;
        }
        this.operator = staff;
        System.out.println("[OPERATOR] " + staff.getName() + " (staff ID " + staff.getId()
                + ") is now operating " + name + ".");
    }

    /**
     * Removes the current operator. The attraction cannot serve a cycle until
     * another operator is assigned.
     */
    public void removeOperator() {
        if (operator == null) {
            System.out.println("[WARNING] " + name + " has no operator to remove.");
            return;
        }
        System.out.println("[OPERATOR] " + operator.getName() + " has left " + name + ".");
        this.operator = null;
    }

    // ------------------------------------------------------------------
    // Part 3: waiting line
    // ------------------------------------------------------------------

    /**
     * Adds a visitor to the end of the waiting line.
     *
     * @param visitor the visitor joining the line (must not be null)
     */
    public void addToLine(Visitor visitor) {
        if (visitor == null) {
            System.out.println("[WARNING] Cannot add a null visitor to " + name + "'s line.");
            return;
        }
        waitingLine.offer(visitor);
        System.out.println("[QUEUE] " + visitor.getName() + " (visitor ID " + visitor.getId()
                + ") joined the waiting line of " + name + " (" + waitingLine.size()
                + " waiting).");
    }

    /**
     * Removes and returns the visitor at the front of the line — the next
     * visitor to be served.
     *
     * @return the next waiting visitor, or null when the line is empty
     */
    public Visitor pollNextVisitor() {
        Visitor visitor = waitingLine.poll();
        if (visitor == null) {
            System.out.println("[WARNING] " + name + "'s waiting line is empty; nobody to serve.");
            return null;
        }
        System.out.println("[QUEUE] " + visitor.getName() + " (visitor ID " + visitor.getId()
                + ") is next to be served at " + name + ".");
        return visitor;
    }

    /**
     * Displays all waiting visitors in arrival order, or a message when the
     * line is empty.
     */
    public void displayWaitingLine() {
        System.out.println("--- Waiting line of " + name + " (" + waitingLine.size()
                + " waiting) ---");
        if (waitingLine.isEmpty()) {
            System.out.println("  (empty)");
            return;
        }
        int position = 1;
        for (Visitor visitor : waitingLine) {
            System.out.println("  " + position + ". " + visitor);
            position++;
        }
    }

    // ------------------------------------------------------------------
    // Part 4: visit history
    // ------------------------------------------------------------------

    /**
     * Records a visitor as having been served by this attraction.
     *
     * @param visitor the served visitor (must not be null)
     */
    public void recordInHistory(Visitor visitor) {
        if (visitor == null) {
            System.out.println("[WARNING] Cannot record a null visitor in " + name + "'s history.");
            return;
        }
        history.add(visitor);
        System.out.println("[HISTORY] " + visitor.getName() + " (visitor ID " + visitor.getId()
                + ") recorded as served by " + name + " (history size " + history.size() + ").");
    }

    /**
     * Checks whether a particular visitor already appears in the history.
     * Comparison uses {@link Visitor#equals(Object)}, which is based on the
     * visitor ID.
     *
     * @param visitor the visitor to look for
     * @return true if the visitor appears in the history
     */
    public boolean historyContains(Visitor visitor) {
        return visitor != null && history.contains(visitor);
    }

    /**
     * Returns how many visitors are recorded in the history. A visitor served
     * on several cycles counts once per cycle.
     *
     * @return number of recorded visits
     */
    public int historyCount() {
        return history.size();
    }

    /**
     * Displays the history in service order.
     */
    public void displayHistory() {
        System.out.println("--- Visit history of " + name + " (" + history.size()
                + " served) ---");
        if (history.isEmpty()) {
            System.out.println("  (no visitors served yet)");
            return;
        }
        for (Visitor visitor : history) {
            System.out.println("  " + visitor);
        }
    }

    /**
     * Displays the history ordered by visitor age, using the natural ordering
     * defined by {@link Visitor#compareTo(Visitor)}. A copy of the history is
     * sorted so the stored service order is untouched.
     */
    public void displayHistoryByAge() {
        List<Visitor> sorted = new ArrayList<>(history);
        Collections.sort(sorted);
        System.out.println("--- History of " + name + " ordered by age ---");
        if (sorted.isEmpty()) {
            System.out.println("  (no visitors served yet)");
            return;
        }
        for (Visitor visitor : sorted) {
            System.out.println("  " + visitor);
        }
    }

    /**
     * Displays the history ordered first by name, then by ticket type for
     * visitors who share a name, with ID as the final tie-breaker. This
     * ordering uses a {@link Comparator}, independent of the age-based natural
     * ordering.
     */
    public void displayHistoryByNameThenTicket() {
        List<Visitor> sorted = new ArrayList<>(history);
        Comparator<Visitor> byNameThenTicket = new Comparator<Visitor>() {
            @Override
            public int compare(Visitor a, Visitor b) {
                int byName = a.getName().compareTo(b.getName());
                if (byName != 0) {
                    return byName;
                }
                int byTicket = a.getTicketType().compareTo(b.getTicketType());
                if (byTicket != 0) {
                    return byTicket;
                }
                return Integer.compare(a.getId(), b.getId());
            }
        };
        Collections.sort(sorted, byNameThenTicket);
        System.out.println("--- History of " + name + " ordered by name, then ticket type ---");
        if (sorted.isEmpty()) {
            System.out.println("  (no visitors served yet)");
            return;
        }
        for (Visitor visitor : sorted) {
            System.out.println("  " + visitor);
        }
    }

    // ------------------------------------------------------------------
    // Part 5: operating a cycle (template method)
    // ------------------------------------------------------------------

    /**
     * Reports whether this attraction may run a cycle right now. Each subtype
     * supplies its own rule.
     *
     * @return true if a cycle is allowed to start
     */
    protected abstract boolean mayRun();

    /**
     * Returns a human-readable explanation of why the attraction cannot run a
     * cycle, used in the refusal message.
     *
     * @return refusal reason, or an empty string when a cycle may run
     */
    protected abstract String refusalReason();

    /**
     * Runs one cycle: takes up to {@link #batchSize} visitors from the front
     * of the waiting line, moves them into the history, and records that
     * another cycle has run.
     * <p>
     * The shared cycle machinery lives here; only the run/no-run rule is
     * supplied by the subtype through {@link #mayRun()}.
     *
     * @return the number of visitors served in this cycle (0 if refused)
     */
    public final int runCycle() {
        if (!mayRun()) {
            System.out.println("[REFUSED] " + name + " did not run a cycle: "
                    + refusalReason() + ".");
            return 0;
        }

        int limit = Math.min(batchSize, waitingLine.size());
        List<Visitor> servedThisCycle = new ArrayList<>();
        for (int i = 0; i < limit; i++) {
            Visitor visitor = waitingLine.poll();
            if (visitor == null) {
                break;
            }
            recordInHistory(visitor);
            servedThisCycle.add(visitor);
        }
        cycleCount++;
        this.lastCycleServed = servedThisCycle;

        StringBuilder names = new StringBuilder();
        for (Visitor visitor : servedThisCycle) {
            if (names.length() > 0) {
                names.append(", ");
            }
            names.append(visitor.getName());
        }
        System.out.println("[CYCLE] " + name + " completed cycle #" + cycleCount
                + ", served " + servedThisCycle.size() + " visitor(s): " + names + ".");
        return servedThisCycle.size();
    }

    // ------------------------------------------------------------------
    // Shared accessors used by subclasses, the park and the file handler
    // ------------------------------------------------------------------

    /**
     * Returns the attraction's numeric ID.
     *
     * @return attraction ID
     */
    public int getId() {
        return id;
    }

    /**
     * Returns the attraction's name.
     *
     * @return attraction name
     */
    public String getName() {
        return name;
    }

    /**
     * Returns the maximum visitors served per cycle.
     *
     * @return batch size
     */
    public int getBatchSize() {
        return batchSize;
    }

    /**
     * Returns the current operator, or null when unassigned.
     *
     * @return current operator
     */
    public Staff getOperator() {
        return operator;
    }

    /**
     * Returns the number of cycles run today.
     *
     * @return cycle count
     */
    public int getCycleCount() {
        return cycleCount;
    }

    /**
     * Returns the number of visitors currently waiting.
     *
     * @return waiting line size
     */
    public int waitingLineSize() {
        return waitingLine.size();
    }

    /**
     * Returns the history list as a read-style view for reporting and backup.
     *
     * @return unmodifiable view of the served history
     */
    public List<Visitor> getHistory() {
        return Collections.unmodifiableList(history);
    }

    /**
     * Returns the waiting line as a read-style view for backup.
     *
     * @return unmodifiable view of the waiting line
     */
    public List<Visitor> getWaitingLine() {
        return new ArrayList<>(waitingLine);
    }

    /**
     * Returns the visitors served in the most recent cycle.
     *
     * @return visitors served in the last cycle
     */
    public List<Visitor> getLastCycleServed() {
        return Collections.unmodifiableList(lastCycleServed);
    }

    /**
     * Reports whether the attraction is closed for inspection.
     *
     * @return true if closed
     */
    public boolean isClosedForInspection() {
        return closedForInspection;
    }

    /**
     * Sets the inspection closure state. Used by the inspectable implementation
     * of a ride.
     *
     * @param closed true to close the attraction, false to reopen it
     */
    protected void setClosedForInspection(boolean closed) {
        this.closedForInspection = closed;
    }

    /**
     * Restores the cycle count after loading from backup.
     *
     * @param cycleCount restored cycle count (must not be negative)
     */
    public void setCycleCount(int cycleCount) {
        if (cycleCount >= 0) {
            this.cycleCount = cycleCount;
        }
    }

    /**
     * Restores an operator after loading from backup.
     *
     * @param operator restored operator
     */
    public void setOperator(Staff operator) {
        this.operator = operator;
    }

    /**
     * Restores a waiting visitor after loading from backup, preserving order.
     *
     * @param visitor restored waiting visitor
     */
    public void restoreWaitingVisitor(Visitor visitor) {
        if (visitor != null) {
            waitingLine.offer(visitor);
        }
    }

    /**
     * Restores a served visitor after loading from backup.
     *
     * @param visitor restored served visitor
     */
    public void restoreHistoryVisitor(Visitor visitor) {
        if (visitor != null) {
            history.add(visitor);
        }
    }

    /**
     * Returns the attraction's details in a readable form.
     *
     * @return readable summary of this attraction
     */
    @Override
    public String toString() {
        String operatorName = operator == null ? "unassigned" : operator.getName();
        return getClass().getSimpleName() + " { ID: " + id
                + " | Name: " + name
                + " | Batch size: " + batchSize
                + " | Operator: " + operatorName
                + " | Waiting: " + waitingLine.size()
                + " | Served: " + history.size()
                + " | Cycles: " + cycleCount + " }";
    }
}
