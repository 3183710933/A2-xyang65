import java.util.ArrayList;
import java.util.List;

/**
 * A ride attraction, such as a roller coaster or a merry-go-round.
 * <p>
 * A ride only runs when there is someone to serve: it refuses to run when it
 * has no operator, when its waiting line is empty, or when it is closed for
 * inspection. A ride is also {@linkplain Inspectable inspectable} for
 * technical safety reasons.
 */
public class Ride extends Attraction implements Inspectable {

    /** Safety inspection outcome recorded after the most recent inspection. */
    private String inspectionRecord = "No inspection recorded yet.";

    /** Thrill level of the ride, for example "Low", "Medium" or "High". */
    private final String thrillLevel;

    /**
     * Full constructor.
     *
     * @param id         unique numeric ride ID (positive)
     * @param name       ride name (must not be blank)
     * @param batchSize  maximum visitors served per cycle (positive)
     * @param thrillLevel thrill level of the ride (must not be blank)
     */
    public Ride(int id, String name, int batchSize, String thrillLevel) {
        super(id, name, batchSize);
        if (thrillLevel == null || thrillLevel.isBlank()) {
            throw new IllegalArgumentException("Ride thrill level must not be blank.");
        }
        this.thrillLevel = thrillLevel.trim();
    }

    /**
     * Returns the ride's thrill level.
     *
     * @return thrill level
     */
    public String getThrillLevel() {
        return thrillLevel;
    }

    /**
     * A ride may run only when it has an operator, it is not closed for
     * inspection, and at least one visitor is waiting.
     *
     * @return true if a cycle may run
     */
    @Override
    protected boolean mayRun() {
        return getOperator() != null
                && !isClosedForInspection()
                && waitingLineSize() > 0;
    }

    /**
     * Builds a combined explanation of every condition that currently prevents
     * the ride from running.
     *
     * @return human-readable refusal reasons
     */
    @Override
    protected String refusalReason() {
        List<String> reasons = new ArrayList<>();
        if (getOperator() == null) {
            reasons.add("no operator assigned");
        }
        if (isClosedForInspection()) {
            reasons.add("closed for inspection");
        }
        if (waitingLineSize() == 0) {
            reasons.add("waiting line is empty");
        }
        return String.join("; ", reasons);
    }

    // ------------------------------------------------------------------
    // Inspectable contract
    // ------------------------------------------------------------------

    /**
     * Closes the ride while an inspection is under way. It cannot serve a
     * cycle until the inspection finishes.
     */
    @Override
    public void startInspection() {
        setClosedForInspection(true);
        System.out.println("[INSPECTION] " + getName() + " (ride) is now CLOSED for inspection.");
    }

    /**
     * Records the inspection outcome and reopens the ride.
     *
     * @param outcome recorded inspection result
     */
    @Override
    public void finishInspection(String outcome) {
        this.inspectionRecord = outcome == null ? "Unknown" : outcome.trim();
        setClosedForInspection(false);
        System.out.println("[INSPECTION] " + getName() + " (ride) inspection finished: "
                + inspectionRecord + ". Reopened for visitors.");
    }

    /**
     * Reports whether the ride is currently closed for inspection.
     *
     * @return true if closed
     */
    @Override
    public boolean isClosed() {
        return isClosedForInspection();
    }

    /**
     * Returns the recorded inspection outcome.
     *
     * @return inspection record
     */
    @Override
    public String getInspectionRecord() {
        return inspectionRecord;
    }

    /**
     * Returns the ride name used to identify it during inspection.
     *
     * @return inspectable name
     */
    @Override
    public String getInspectableName() {
        return getName() + " (ride)";
    }

    /**
     * Returns the ride's details in a readable form, appending the thrill
     * level and inspection state.
     *
     * @return readable summary of this ride
     */
    @Override
    public String toString() {
        return super.toString() + " | Thrill level: " + thrillLevel
                + " | Inspection: " + inspectionRecord
                + " | Closed: " + isClosedForInspection();
    }
}
