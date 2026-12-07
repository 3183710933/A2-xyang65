/**
 * A park toilet facility.
 * <p>
 * A toilet is <em>not</em> an attraction, but like a ride it must be inspected
 * for safety from time to time. It therefore implements the same
 * {@link Inspectable} contract as a ride, even though the two types share no
 * common ancestor. Future facilities such as car parks or first-aid stations
 * can implement the same contract without changing this class.
 */
public class Toilet implements Inspectable {

    /** Numeric identifier of the facility. */
    private final int facilityId;

    /** Location / block description of the toilet. */
    private final String location;

    /** Whether the toilet is closed for inspection. */
    private boolean closed;

    /** Outcome recorded after the most recent inspection. */
    private String inspectionRecord = "No inspection recorded yet.";

    /**
     * Full constructor.
     *
     * @param facilityId numeric facility ID (positive)
     * @param location   location of the toilet (must not be blank)
     */
    public Toilet(int facilityId, String location) {
        if (facilityId <= 0) {
            throw new IllegalArgumentException("Facility ID must be a positive number.");
        }
        if (location == null || location.isBlank()) {
            throw new IllegalArgumentException("Facility location must not be blank.");
        }
        this.facilityId = facilityId;
        this.location = location.trim();
        this.closed = false;
    }

    /**
     * Closes the toilet while an inspection is under way.
     */
    @Override
    public void startInspection() {
        closed = true;
        System.out.println("[INSPECTION] Toilet " + facilityId + " (" + location
                + ") is now CLOSED for inspection.");
    }

    /**
     * Records the inspection outcome and reopens the toilet.
     *
     * @param outcome recorded inspection result
     */
    @Override
    public void finishInspection(String outcome) {
        this.inspectionRecord = outcome == null ? "Unknown" : outcome.trim();
        closed = false;
        System.out.println("[INSPECTION] Toilet " + facilityId + " (" + location
                + ") inspection finished: " + inspectionRecord + ". Reopened.");
    }

    /**
     * Reports whether the toilet is currently closed.
     *
     * @return true if closed
     */
    @Override
    public boolean isClosed() {
        return closed;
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
     * Returns the toilet name used to identify it during inspection.
     *
     * @return inspectable name
     */
    @Override
    public String getInspectableName() {
        return "Toilet " + facilityId + " (" + location + ")";
    }

    /**
     * Returns the toilet's details in a readable form.
     *
     * @return readable summary of this toilet
     */
    @Override
    public String toString() {
        return "Toilet { ID: " + facilityId
                + " | Location: " + location
                + " | Inspection: " + inspectionRecord
                + " | Closed: " + closed + " }";
    }
}