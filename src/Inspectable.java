/**
 * A contract for anything in the park that staff must inspect for safety from
 * time to time.
 * <p>
 * Rides and toilets implement this interface even though they share no common
 * ancestor: a ride is an attraction, a toilet is a facility. The contract
 * deliberately contains only inspection-related behaviour — opening and
 * closing the item while an inspection is under way, recording the outcome and
 * reporting the current status. Nothing specific to running an attraction
 * belongs here, because a toilet must honour the same contract as a ride.
 */
public interface Inspectable {

    /**
     * Marks the item as closed so it cannot be used while the inspection is
     * under way.
     */
    void startInspection();

    /**
     * Records the outcome of the finished inspection and reopens the item so
     * it can be used again.
     *
     * @param outcome the recorded inspection result, for example "Passed"
     */
    void finishInspection(String outcome);

    /**
     * Reports whether the item is currently closed for inspection.
     *
     * @return true if the item cannot be used at the moment
     */
    boolean isClosed();

    /**
     * Returns the recorded inspection outcome, or a message saying no
     * inspection has been recorded yet.
     *
     * @return inspection record
     */
    String getInspectionRecord();

    /**
     * Returns a readable name identifying the item to inspect.
     *
     * @return inspectable item name
     */
    String getInspectableName();
}


