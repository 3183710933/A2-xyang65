/**
 * A show attraction, such as a live music, comedy or drama performance.
 * <p>
 * Unlike a ride, a show goes ahead whether or not anyone is waiting: a
 * performance runs even to an empty house, and an empty performance still
 * counts as a cycle. It still needs an operator. A show is not inspectable —
 * performers on a stage have no technical safety inspection of this kind.
 */
public class Show extends Attraction {

    /** Genre of the show, for example "Music", "Comedy" or "Drama". */
    private final String genre;

    /**
     * Full constructor.
     *
     * @param id        unique numeric show ID (positive)
     * @param name      show name (must not be blank)
     * @param batchSize maximum visitors admitted per cycle (positive)
     * @param genre     genre of the show (must not be blank)
     */
    public Show(int id, String name, int batchSize, String genre) {
        super(id, name, batchSize);
        if (genre == null || genre.isBlank()) {
            throw new IllegalArgumentException("Show genre must not be blank.");
        }
        this.genre = genre.trim();
    }

    /**
     * A show may run whenever it has an operator, regardless of how many (if
     * any) visitors are waiting.
     *
     * @return true if a cycle may run
     */
    @Override
    protected boolean mayRun() {
        return getOperator() != null;
    }

    /**
     * Returns the reason the show cannot run; the only requirement is an
     * operator.
     *
     * @return human-readable refusal reason
     */
    @Override
    protected String refusalReason() {
        if (getOperator() == null) {
            return "no operator assigned";
        }
        return "";
    }

    /**
     * Returns the show's genre.
     *
     * @return genre
     */
    public String getGenre() {
        return genre;
    }

    /**
     * Returns the show's details in a readable form, appending the genre.
     *
     * @return readable summary of this show
     */
    @Override
    public String toString() {
        return super.toString() + " | Genre: " + genre;
    }
}
