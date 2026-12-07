import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

/**
 * Main demonstration class for PROG2004 Assessment 2: a theme park attraction
 * and visitor management system.
 * <p>
 * The {@link #main(String[])} method is split into eight logical sections,
 * one per assessment part:
 * <ol>
 *     <li>Part 1 — modelling the park's people (staff and visitors).</li>
 *     <li>Part 2 — modelling attractions (rides, shows) and inspectable
 *         facilities (toilets).</li>
 *     <li>Part 3 — the waiting line.</li>
 *     <li>Part 4 — the visit history and its two orderings.</li>
 *     <li>Part 5 — operating an attraction in cycles.</li>
 *     <li>Part 6 — managing the whole park.</li>
 *     <li>Part 7 — backing up and restoring the park to a file.</li>
 *     <li>Part 8 — running attractions concurrently.</li>
 * </ol>
 * Every method that changes the system prints a clear log message, so the whole
 * scripted simulation can be followed from the console output.
 * <p>
 * GenAI declarationI acknowledge that I have used Generative AI tools to complete this
assessment in accordance with the conditions outlined in the Assessment
Brief. I used [DeepSeek / ChatGPT] to research object-oriented design
ideas, clarify Java collection, file I/O and concurrency concepts, and
assist with debugging compilation and logic errors. All suggested code
was reviewed, tested and adapted by me, and I can explain and demonstrate
every part of the design and implementation.
 */
public class AssignmentTwo {

    /**
     * Entry point for the demonstration. Each part is exercised by its own
     * helper method so the eight sections stay independent.
     *
     * @param args command-line arguments (not used)
     */
    public static void main(String[] args) {
        System.out.println("=== PROG2004 Assessment 2: Theme Park Attraction & Visitor Management System ===");

        demonstratePart1People();
        demonstratePart2Attractions();
        demonstratePart3WaitingLine();
        demonstratePart4History();
        demonstratePart5Operating();
        demonstratePart6Park();
        demonstratePart7BackupRestore();
        demonstratePart8Concurrency();

        System.out.println();
        System.out.println("=== Demonstration complete ===");
    }

    // ==================================================================
    // Part 1: Modelling the park's people
    // ==================================================================

    /**
     * Creates staff and visitor objects, prints all their details, shows
     * visitors ordered by age, and demonstrates that two visitors with the
     * same ID are recognised as the same person.
     */
    private static void demonstratePart1People() {
        System.out.println();
        System.out.println("===== Part 1: Modelling the park's people =====");

        Staff s1 = new Staff(101, "Alex Carter", 34, "Senior Operator");
        Staff s2 = new Staff(102, "Bella Wu", 28);

        List<Visitor> visitors = new ArrayList<>();
        visitors.add(new Visitor(201, "Noah Smith", 10, "Child"));
        visitors.add(new Visitor(202, "Olivia Brown", 25, "Adult"));
        visitors.add(new Visitor(203, "Liam Wang", 7, "Child"));
        visitors.add(new Visitor(204, "Emma Johnson", 32, "Adult"));

        System.out.println("1. Staff members:");
        for (Staff staff : List.of(s1, s2)) {
            System.out.println("  " + staff);
        }

        System.out.println("2. Visitors (original order):");
        for (Visitor visitor : visitors) {
            System.out.println("  " + visitor);
        }

        System.out.println("3. Visitors ordered by age (natural ordering):");
        List<Visitor> sortedByAge = new ArrayList<>(visitors);
        Collections.sort(sortedByAge);
        for (Visitor visitor : sortedByAge) {
            System.out.println("  " + visitor);
        }

        Visitor recreated = new Visitor(201, "Noah Smith", 10, "Child");
        System.out.println("4. Equality check: visitor 201 equals the recreated visitor with ID 201? "
                + visitors.get(0).equals(recreated));
    }

    // ==================================================================
    // Part 2: Modelling the park's attractions
    // ==================================================================

    /**
     * Creates a ride, a show and a toilet; assigns and removes an operator;
     * and has a staff member inspect the ride and the toilet through the shared
     * {@link Inspectable} contract, showing the object is closed during the
     * inspection.
     */
    private static void demonstratePart2Attractions() {
        System.out.println();
        System.out.println("===== Part 2: Modelling the park's attractions =====");

        Staff inspector = new Staff(103, "Chris Lee", 40, "Safety Officer");
        Ride ride = new Ride(301, "Thunder Coaster", 2, "High");
        Show show = new Show(302, "Starlight Concert", 3, "Music");
        Toilet toilet = new Toilet(401, "Near Main Gate");

        System.out.println("1. Created attraction(s) and facility:");
        System.out.println("  " + ride);
        System.out.println("  " + show);
        System.out.println("  " + toilet);

        System.out.println("2. Assign and remove an operator:");
        ride.assignOperator(inspector);
        ride.removeOperator();

        System.out.println("3. Inspection through the shared Inspectable contract:");
        inspector.performInspection(ride);
        inspector.performInspection(toilet);
        // A Show does not implement Inspectable, so it cannot be passed to
        // performInspection — this restriction is enforced at compile time.

        System.out.println("4. Status after inspection:");
        System.out.println("  Ride closed? " + ride.isClosed() + " | Record: " + ride.getInspectionRecord());
        System.out.println("  Toilet closed? " + toilet.isClosed() + " | Record: "
                + toilet.getInspectionRecord());
    }

    // ==================================================================
    // Part 3: The waiting line
    // ==================================================================

    /**
     * Adds several visitors to an attraction's line, displays the line, removes
     * the next visitor to be served, and displays the line again.
     */
    private static void demonstratePart3WaitingLine() {
        System.out.println();
        System.out.println("===== Part 3: The waiting line =====");

        Staff operator = new Staff(104, "Diana Park", 30);
        Ride ride = new Ride(303, "Log Flume", 2, "Medium");
        ride.assignOperator(operator);

        Visitor[] visitors = {
                new Visitor(211, "Ethan Moore", 12, "Child"),
                new Visitor(212, "Ava Taylor", 22, "Adult"),
                new Visitor(213, "Mason Davis", 9, "Child"),
                new Visitor(214, "Sophia Wilson", 28, "Adult")
        };
        for (Visitor visitor : visitors) {
            ride.addToLine(visitor);
        }

        ride.displayWaitingLine();
        System.out.println("  -> Removing the next visitor to be served:");
        ride.pollNextVisitor();
        ride.displayWaitingLine();
    }

    // ==================================================================
    // Part 4: The visit history
    // ==================================================================

    /**
     * Records several visitors in a history, checks whether a visitor appears,
     * reports the count, and displays the history in service order, by age, and
     * by name then ticket type.
     */
    private static void demonstratePart4History() {
        System.out.println();
        System.out.println("===== Part 4: The visit history =====");

        Show show = new Show(304, "Comedy Hour", 3, "Comedy");

        Visitor v1 = new Visitor(221, "Lucas Anderson", 15, "Adult");
        Visitor v2 = new Visitor(222, "Mia Thomas", 6, "Child");
        Visitor v3 = new Visitor(223, "James Jackson", 41, "Adult");
        Visitor v4 = new Visitor(222, "Mia Thomas", 6, "Child"); // same person served again

        show.recordInHistory(v1);
        show.recordInHistory(v2);
        show.recordInHistory(v3);
        show.recordInHistory(v4);

        System.out.println("History contains visitor 221? " + show.historyContains(v1));
        System.out.println("History contains a visitor not served (ID 299)? "
                + show.historyContains(new Visitor(299, "Nobody", 30, "Adult")));
        System.out.println("Number of visitors recorded in history: " + show.historyCount());

        show.displayHistory();
        show.displayHistoryByAge();
        show.displayHistoryByNameThenTicket();
    }

    // ==================================================================
    // Part 5: Operating an attraction
    // ==================================================================

    /**
     * Runs cycles on a ride and a show. The ride correctly refuses to run when
     * it has no operator, when the line is empty, and when it is closed for
     * inspection; the show goes ahead even to an empty house. Waiting line,
     * history and cycle count are shown before and after.
     */
    private static void demonstratePart5Operating() {
        System.out.println();
        System.out.println("===== Part 5: Operating an attraction =====");

        Staff operator = new Staff(105, "Evan Chen", 26);

        Ride ride = new Ride(305, "Ghost Train", 2, "Medium");
        System.out.println("1. Ride with no operator - cycle refused:");
        ride.runCycle();

        ride.assignOperator(operator);
        System.out.println("2. Ride with operator but empty line - cycle refused:");
        ride.runCycle();

        ride.addToLine(new Visitor(231, "Harriet White", 19, "Adult"));
        ride.addToLine(new Visitor(232, "Oscar Harris", 11, "Child"));
        System.out.println("3. Ride closed for inspection - cycle refused:");
        ride.startInspection();
        ride.runCycle();
        ride.finishInspection("Passed");

        System.out.println("4. Ride runs a normal cycle:");
        System.out.println("   Before: waiting=" + ride.waitingLineSize()
                + ", served=" + ride.historyCount()
                + ", cycles=" + ride.getCycleCount());
        ride.runCycle();
        System.out.println("   After:  waiting=" + ride.waitingLineSize()
                + ", served=" + ride.historyCount()
                + ", cycles=" + ride.getCycleCount());

        Show show = new Show(306, "Magic Show", 3, "Drama");
        show.assignOperator(operator);
        System.out.println("5. Show runs to an empty house (still counts as a cycle):");
        System.out.println("   Before: waiting=" + show.waitingLineSize()
                + ", served=" + show.historyCount()
                + ", cycles=" + show.getCycleCount());
        show.runCycle();
        System.out.println("   After:  waiting=" + show.waitingLineSize()
                + ", served=" + show.historyCount()
                + ", cycles=" + show.getCycleCount());
    }

    // ==================================================================
    // Part 6: Managing the park
    // ==================================================================

    /**
     * Registers several attractions of different kinds, looks one up by ID,
     * reports each attraction's served seats, and reports the number of distinct
     * visitors admitted across the whole park.
     */
    private static void demonstratePart6Park() {
        System.out.println();
        System.out.println("===== Part 6: Managing the park =====");

        Park park = new Park();
        Staff op1 = new Staff(106, "Fiona Liu", 33);
        Staff op2 = new Staff(107, "George Zhao", 29);

        Ride r1 = new Ride(311, "Ferris Wheel", 2, "Low");
        Show s1 = new Show(312, "Jazz Night", 3, "Music");
        Ride r2 = new Ride(313, "Drop Tower", 2, "High");
        park.registerAttraction(r1);
        park.registerAttraction(s1);
        park.registerAttraction(r2);

        System.out.println("Lookup existing attraction ID 312:");
        park.findAttractionById(312);
        System.out.println("Lookup unknown attraction ID 999:");
        park.findAttractionById(999);

        Visitor v1 = new Visitor(241, "Ivy Moore", 24, "Adult");
        Visitor v2 = new Visitor(242, "Jack Taylor", 8, "Child");
        Visitor v3 = new Visitor(243, "Kelly Brown", 35, "Adult");

        r1.assignOperator(op1);
        s1.assignOperator(op2);
        r2.assignOperator(op1);

        r1.addToLine(v1);
        r1.addToLine(v2);
        s1.addToLine(v1); // the same visitor attends a second attraction
        s1.addToLine(v3);
        r2.addToLine(v2);

        park.runCycleAndTally(r1);
        park.runCycleAndTally(s1);
        park.runCycleAndTally(r2);

        park.reportAttractionLoad();
        park.reportDistinctVisitors();
    }

    // ==================================================================
    // Part 7: Backing up and restoring the park
    // ==================================================================

    /**
     * Builds a park with waiting and served visitors, saves it to a file,
     * loads it into a fresh park and compares the restored details. The
     * missing-file and corrupted-file cases are also exercised.
     */
    private static void demonstratePart7BackupRestore() {
        System.out.println();
        System.out.println("===== Part 7: Backing up and restoring the park =====");

        ParkFileHandler handler = new ParkFileHandler();

        Park source = new Park();
        Staff operator = new Staff(108, "Helen Xu", 31);
        Ride ride = new Ride(321, "Bumper Cars", 2, "Medium");
        Show show = new Show(322, "Folk Festival", 3, "Music");
        ride.assignOperator(operator);
        show.assignOperator(operator);
        source.registerAttraction(ride);
        source.registerAttraction(show);

        Visitor v1 = new Visitor(251, "Adam Scott", 20, "Adult");
        Visitor v2 = new Visitor(252, "Bella King", 9, "Child");
        Visitor v3 = new Visitor(253, "Carter Lee", 27, "Adult");
        ride.addToLine(v1);
        show.addToLine(v2);
        show.addToLine(v3);
        source.runCycleAndTally(show); // show serves v2 and v3 into its history

        String backupFile = "data/park_backup.txt";
        handler.savePark(source, backupFile);

        Park restored = handler.loadPark(backupFile);
        System.out.println("Restored park summary:");
        for (Attraction attraction : restored.getAttractions()) {
            System.out.println("  " + attraction);
        }

        System.out.println("Restore from a missing file:");
        handler.loadPark("data/no_such_backup.txt");

        System.out.println("Restore from a file with malformed lines:");
        writeCorruptedFile("data/corrupted_backup.txt");
        Park broken = handler.loadPark("data/corrupted_backup.txt");
        System.out.println("Attractions recovered from corrupted file: "
                + broken.getAttractions().size());
    }

    /**
     * Writes a test backup file containing one valid record and two malformed
     * records, to demonstrate that bad lines are skipped without losing the
     * recoverable data.
     *
     * @param fileName destination file path
     */
    private static void writeCorruptedFile(String fileName) {
        try (BufferedWriter writer = new BufferedWriter(
                new FileWriter(fileName, StandardCharsets.UTF_8))) {
            writer.write("ATTR,RIDE,331,Broken Coaster,2,1,108,Helen Xu,31,Operator,Medium");
            writer.newLine();
            writer.write("THIS IS NOT A VALID RECORD");
            writer.newLine();
            writer.write("ATTR,SHOW,abc,Bad Show,three,0,0,,,,");
            writer.newLine();
            writer.write("WAIT,331,261,Danielle White,17,Adult");
            writer.newLine();
        } catch (IOException e) {
            System.out.println("[WARNING] Could not create corrupted test file: " + e.getMessage());
        }
    }

    // ==================================================================
    // Part 8: Running the park concurrently
    // ==================================================================

    /**
     * Runs a ride and a show at the same time through a worker thread pool,
     * keeps a single park-wide total of visitors served in an atomic counter,
     * waits until every cycle has finished, and reports the final total with a
     * cross-check against the attraction histories.
     */
    private static void demonstratePart8Concurrency() {
        System.out.println();
        System.out.println("===== Part 8: Running the park concurrently =====");

        Park park = new Park();
        Staff op1 = new Staff(109, "Ian Ma", 27);
        Staff op2 = new Staff(110, "Julia He", 32);

        Ride ride = new Ride(341, "Dragon Swing", 2, "High");
        Show show = new Show(342, "Night Parade", 4, "Music");
        ride.assignOperator(op1);
        show.assignOperator(op2);
        park.registerAttraction(ride);
        park.registerAttraction(show);

        for (int i = 1; i <= 6; i++) {
            ride.addToLine(new Visitor(270 + i, "Rider " + i, 18 + i, "Adult"));
        }
        for (int i = 1; i <= 5; i++) {
            show.addToLine(new Visitor(280 + i, "Viewer " + i, 20 + i, "Adult"));
        }

        ExecutorService pool = Executors.newFixedThreadPool(2);

        pool.submit(new Runnable() {
            @Override
            public void run() {
                for (int cycle = 0; cycle < 3; cycle++) {
                    int served = ride.runCycle();
                    park.recordVisitorsServed(served);
                }
            }
        });

        pool.submit(new Runnable() {
            @Override
            public void run() {
                for (int cycle = 0; cycle < 2; cycle++) {
                    int served = show.runCycle();
                    park.recordVisitorsServed(served);
                }
            }
        });

        pool.shutdown();
        try {
            boolean finished = pool.awaitTermination(10, TimeUnit.SECONDS);
            System.out.println("All concurrent cycles finished? " + finished);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            System.out.println("[WARNING] Waiting for concurrent cycles was interrupted.");
        }

        System.out.println("Final park-wide total of visitors served: " + park.getTotalServed());
        int historyTotal = 0;
        for (Attraction attraction : park.getAttractions()) {
            historyTotal += attraction.historyCount();
        }
        System.out.println("Cross-check: total visitors " + historyTotal);
    }
}
    
    
    

        