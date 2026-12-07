import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

/**
 * Backs up and restores the park's data to a plain text file.
 * <p>
 * One record is stored per line, with individual values separated by commas.
 * Record types:
 * <ul>
 *     <li>{@code ATTR} — an attraction: type, ID, name, batch size, cycle
 *         count, operator details and the subtype-specific field.</li>
 *     <li>{@code WAIT} — a visitor waiting in an attraction's line.</li>
 *     <li>{@code HIST} — a visitor already recorded in an attraction's
 *         history.</li>
 * </ul>
 * Error handling: a missing or unreadable file is reported clearly and does
 * not crash the program; a malformed line is skipped with a warning so one
 * bad line cannot cost the rest of the park's data. File resources are closed
 * automatically through try-with-resources.
 */
public class ParkFileHandler {

    /** Delimiter separating values on a record line. */
    private static final String DELIMITER = ",";

    /**
     * Writes all attractions, their operators, waiting visitors and served
     * visitors to the given file.
     *
     * @param park     the park to back up
     * @param fileName destination file path
     */
    public void savePark(Park park, String fileName) {
        System.out.println("[BACKUP] Saving park data to " + fileName + "...");
        try (BufferedWriter writer = new BufferedWriter(
                new FileWriter(fileName, StandardCharsets.UTF_8))) {

            for (Attraction attraction : park.getAttractions()) {
                writeAttraction(writer, attraction);
                for (Visitor visitor : attraction.getWaitingLine()) {
                    writeVisitorRecord(writer, "WAIT", attraction.getId(), visitor);
                }
                for (Visitor visitor : attraction.getHistory()) {
                    writeVisitorRecord(writer, "HIST", attraction.getId(), visitor);
                }
            }
            System.out.println("[BACKUP] Backup completed: " + park.getAttractions().size()
                    + " attraction(s) saved.");
        } catch (IOException e) {
            System.out.println("[BACKUP FAILED] Could not write backup file '" + fileName
                    + "': " + e.getMessage());
        }
    }

    /**
     * Loads a park from the given file. A fresh {@link Park} is created and
     * attractions, operators, waiting lines and histories are restored into it.
     * Problems are reported line by line; recovery continues after a bad line.
     *
     * @param fileName source backup file path
     * @return the restored park (empty if the file is missing or unreadable)
     */
    public Park loadPark(String fileName) {
        Park park = new Park();
        Map<Integer, Staff> staffCache = new HashMap<>();
        Map<Integer, Visitor> visitorCache = new HashMap<>();
        Map<Integer, Attraction> attractionCache = new HashMap<>();

        System.out.println("[RESTORE] Loading park data from " + fileName + "...");
        try (BufferedReader reader = new BufferedReader(
                new FileReader(fileName, StandardCharsets.UTF_8))) {

            String line;
            int lineNumber = 0;
            while ((line = reader.readLine()) != null) {
                lineNumber++;
                if (line.isBlank()) {
                    continue;
                }
                String[] parts = line.split(DELIMITER, -1);
                try {
                    restoreLine(parts, park, staffCache, visitorCache, attractionCache);
                } catch (IllegalArgumentException e) {
                    System.out.println("[RESTORE WARNING] Skipping malformed line "
                            + lineNumber + ": " + e.getMessage());
                }
            }
            System.out.println("[RESTORE] Restore finished: " + park.getAttractions().size()
                    + " attraction(s) loaded.");
        } catch (java.io.FileNotFoundException e) {
            System.out.println("[RESTORE FAILED] Backup file not found: '" + fileName
                    + "'. Starting from an empty park.");
        } catch (IOException e) {
            System.out.println("[RESTORE FAILED] Could not read backup file '" + fileName
                    + "': " + e.getMessage());
        }
        return park;
    }

    /**
     * Restores a single record line and routes it to the matching handler.
     *
     * @param parts          values split from the line
     * @param park           park being restored
     * @param staffCache     reused staff objects keyed by ID
     * @param visitorCache   reused visitor objects keyed by ID
     * @param attractionCache restored attractions keyed by ID
     * @throws IllegalArgumentException if the line is malformed
     */
    private void restoreLine(String[] parts, Park park, Map<Integer, Staff> staffCache,
                             Map<Integer, Visitor> visitorCache,
                             Map<Integer, Attraction> attractionCache) {
        String recordType = parts[0];
        switch (recordType) {
            case "ATTR" -> restoreAttraction(parts, park, staffCache, attractionCache);
            case "WAIT" -> restoreVisitor(parts, attractionCache, visitorCache, true);
            case "HIST" -> restoreVisitor(parts, attractionCache, visitorCache, false);
            default -> throw new IllegalArgumentException("unknown record type '" + recordType + "'");
        }
    }

    /**
     * Restores an attraction record, including its operator and cycle count.
     *
     * @param parts          split line values
     * @param park           park being restored
     * @param staffCache     reused staff objects keyed by ID
     * @param attractionCache restored attractions keyed by ID
     */
    private void restoreAttraction(String[] parts, Park park, Map<Integer, Staff> staffCache,
                                   Map<Integer, Attraction> attractionCache) {
        expectFields(parts, 11, "ATTR");
        String type = parts[1];
        int id = parseInt(parts[2], "attraction ID");
        String name = parts[3];
        int batchSize = parseInt(parts[4], "batch size");
        int cycleCount = parseInt(parts[5], "cycle count");
        int operatorId = parseInt(parts[6], "operator ID");
        String operatorName = parts[7];
        int operatorAge = parseInt(parts[8], "operator age");
        String operatorRole = parts[9];
        String subtypeField = parts[10];

        Attraction attraction;
        switch (type) {
            case "RIDE" -> attraction = new Ride(id, name, batchSize, subtypeField);
            case "SHOW" -> attraction = new Show(id, name, batchSize, subtypeField);
            default -> throw new IllegalArgumentException("unknown attraction type '" + type + "'");
        }

        if (operatorId > 0) {
            Staff operator = staffCache.computeIfAbsent(operatorId,
                    key -> new Staff(operatorId, operatorName, operatorAge, operatorRole));
            attraction.setOperator(operator);
        }
        attraction.setCycleCount(cycleCount);
        park.registerAttraction(attraction);
        attractionCache.put(id, attraction);
    }

    /**
     * Restores a visitor record into an attraction's waiting line or history.
     *
     * @param parts           split line values
     * @param attractionCache restored attractions keyed by ID
     * @param visitorCache   reused visitor objects keyed by ID
     * @param waiting        true for the waiting line, false for the history
     */
    private void restoreVisitor(String[] parts, Map<Integer, Attraction> attractionCache,
                                Map<Integer, Visitor> visitorCache, boolean waiting) {
        expectFields(parts, 6, waiting ? "WAIT" : "HIST");
        int attractionId = parseInt(parts[1], "attraction ID");
        int visitorId = parseInt(parts[2], "visitor ID");
        String visitorName = parts[3];
        int visitorAge = parseInt(parts[4], "visitor age");
        String ticketType = parts[5];

        Attraction attraction = attractionCache.get(attractionId);
        if (attraction == null) {
            throw new IllegalArgumentException("attraction ID " + attractionId + " not restored yet");
        }
        Visitor visitor = visitorCache.computeIfAbsent(visitorId,
                key -> new Visitor(visitorId, visitorName, visitorAge, ticketType));
        if (waiting) {
            attraction.restoreWaitingVisitor(visitor);
        } else {
            attraction.restoreHistoryVisitor(visitor);
        }
    }

    /**
     * Writes an attraction record line.
     *
     * @param writer     destination writer
     * @param attraction attraction to write
     * @throws IOException if the write fails
     */
    private void writeAttraction(BufferedWriter writer, Attraction attraction) throws IOException {
        Staff operator = attraction.getOperator();
        int operatorId = operator == null ? 0 : operator.getId();
        String operatorName = operator == null ? "" : operator.getName();
        int operatorAge = operator == null ? 0 : operator.getAge();
        String operatorRole = operator == null ? "" : operator.getRole();

        String type;
        String subtypeField;
        if (attraction instanceof Ride ride) {
            type = "RIDE";
            subtypeField = ride.getThrillLevel();
        } else if (attraction instanceof Show show) {
            type = "SHOW";
            subtypeField = show.getGenre();
        } else {
            type = "UNKNOWN";
            subtypeField = "";
        }

        writer.write(String.join(DELIMITER,
                "ATTR", type,
                String.valueOf(attraction.getId()),
                attraction.getName(),
                String.valueOf(attraction.getBatchSize()),
                String.valueOf(attraction.getCycleCount()),
                String.valueOf(operatorId),
                operatorName,
                String.valueOf(operatorAge),
                operatorRole,
                subtypeField));
        writer.newLine();
    }

    /**
     * Writes a WAIT or HIST visitor record line.
     *
     * @param writer       destination writer
     * @param recordType   "WAIT" or "HIST"
     * @param attractionId owning attraction ID
     * @param visitor      visitor to write
     * @throws IOException if the write fails
     */
    private void writeVisitorRecord(BufferedWriter writer, String recordType,
                                     int attractionId, Visitor visitor) throws IOException {
        writer.write(String.join(DELIMITER,
                recordType,
                String.valueOf(attractionId),
                String.valueOf(visitor.getId()),
                visitor.getName(),
                String.valueOf(visitor.getAge()),
                visitor.getTicketType()));
        writer.newLine();
    }

    /**
     * Checks that the split line has at least the expected number of values.
     *
     * @param parts      split line values
     * @param expected   expected number of values
     * @param recordType record type for the warning message
     */
    private void expectFields(String[] parts, int expected, String recordType) {
        if (parts.length < expected) {
            throw new IllegalArgumentException(recordType + " record needs " + expected
                    + " fields, found " + parts.length);
        }
    }

    /**
     * Parses an integer field, giving a clear message on failure.
     *
     * @param value     text to parse
     * @param fieldName field name for the warning message
     * @return parsed integer
     */
    private int parseInt(String value, String fieldName) {
        try {
            return Integer.parseInt(value.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(fieldName + " is not a number: '" + value + "'");
        }
    }
}
