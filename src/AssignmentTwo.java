import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.ExecutionException;

/** Scripted console demonstration for all eight assessment parts. */
public final class AssignmentTwo {
    private static final Staff ALEX = new Staff("0101", "Alex Morgan", 31, "Ride operator");
    private static final Staff MAYA = new Staff("0102", "Maya Patel", 36, "Show operator");
    private static final Staff TAYLOR = new Staff("0103", "Taylor Quinn", 43, "Safety inspector");
    private static final Visitor JORDAN = new Visitor("2001", "Jordan Lee", 23, "Priority");
    private static final Visitor RILEY = new Visitor("2002", "Riley Chen", 12);
    private static final Visitor CASEY = new Visitor("2003", "Casey O'Connor", 45, "Season");
    private static final Visitor OTHER_JORDAN = new Visitor("2004", "Jordan Lee", 29);

    private AssignmentTwo() {
    }

    /** Runs eight independent demonstrations with their own attraction and park state. */
    public static void main(String[] args) throws IOException, InterruptedException, ExecutionException {
        // Part 1: People and natural ordering
        heading(1, "Modelling the park's people");
        demonstratePeople();

        // Part 2: Attractions, operators and safety inspections
        heading(2, "Modelling attractions and inspections");
        demonstrateInspection();

        // Part 3: Waiting line
        heading(3, "Managing a FIFO waiting line");
        demonstrateQueue();

        // Part 4: Visit history and alternative ordering
        heading(4, "Building and ordering visit history");
        demonstrateHistory();

        // Part 5: Attraction operating cycles
        heading(5, "Operating rides and shows");
        demonstrateCycles();

        // Part 6: Park management and admissions counts
        heading(6, "Managing the park");
        demonstratePark();

        // Part 7: Backup, restart, and error recovery
        heading(7, "Backing up and restoring the park");
        demonstrateBackup();

        // Part 8: Parallel jobs and a shared admissions count
        heading(8, "Running the park concurrently");
        demonstrateConcurrency();
    }

    private static void demonstratePeople() {
        System.out.println(ALEX);
        System.out.println(TAYLOR);
        System.out.println("Visitors before sorting:");
        List<Visitor> visitors = new ArrayList<>();
        Collections.addAll(visitors, JORDAN, CASEY, RILEY, OTHER_JORDAN);
        for (Visitor visitor : visitors) {
            System.out.println("  " + visitor);
        }
        Collections.sort(visitors);
        System.out.println("Visitors ordered by age:");
        for (Visitor visitor : visitors) {
            System.out.println("  " + visitor);
        }
        verify(visitors.get(0) == RILEY && visitors.get(3) == CASEY, "Visitors sort by age.");
    }

    private static void demonstrateInspection() {
        Ride ride = new Ride("R20", "River Rapids", 2);
        Show show = new Show("S20", "Lakeside Theatre", 3);
        Toilet toilet = new Toilet("East Gate Toilets");
        ride.assignOperator(ALEX);
        show.assignOperator(MAYA);
        show.removeOperator();
        verify(show.getOperator() == null, "The show operator was removed.");

        ride.joinQueue(RILEY);
        TAYLOR.beginInspection(ride);
        verify(ride.isClosedForInspection() && ride.runCycle() == -1, "The ride cannot run during inspection.");
        TAYLOR.finishInspection(ride, "Pass - harnesses and emergency stop checked");
        verify(!ride.isClosedForInspection() && ride.getLastInspectionResult() != null,
                "The ride reopened and retained its result.");

        TAYLOR.beginInspection(toilet);
        verify(toilet.isClosedForInspection() && !toilet.use(), "The toilets cannot be used during inspection.");
        TAYLOR.finishInspection(toilet, "Pass - water and locks checked");
        verify(!toilet.isClosedForInspection() && toilet.use() && toilet.getLastInspectionResult() != null,
                "The toilets reopened and retained their result.");
    }

    private static void demonstrateQueue() {
        Ride ride = new Ride("R30", "Mine Train", 2);
        ride.joinQueue(JORDAN);
        ride.joinQueue(RILEY);
        ride.joinQueue(CASEY);
        ride.printQueue();
        Visitor next = ride.pollNextVisitor();
        ride.printQueue();
        verify(next == JORDAN && ride.waitingSnapshot().get(0) == RILEY, "The next visitor comes from the front.");
    }

    private static void demonstrateHistory() {
        Show show = new Show("S40", "Seaside Storytellers", 5);
        show.recordVisit(JORDAN);
        show.recordVisit(CASEY);
        show.recordVisit(OTHER_JORDAN);
        show.recordVisit(JORDAN);
        verify(show.hasServed(jordanCopy()) && !show.hasServed(RILEY), "History membership uses visitor ID.");
        verify(show.reportSeatsServed() == 4, "A repeat visit contributes another seat.");
        show.printHistory();
        show.printHistoryByAge();
        show.printHistoryByNameAndTicket();
        verify(show.historySnapshot().get(0) == JORDAN, "Sorting displayed copies preserves service order.");
    }

    private static void demonstrateCycles() {
        Ride ride = new Ride("R50", "Mountain Coaster", 2);
        Show show = new Show("S50", "Afternoon Acrobats", 3);
        ride.joinQueue(JORDAN);
        ride.joinQueue(RILEY);
        ride.joinQueue(CASEY);
        verify(ride.runCycle() == -1 && ride.getCycleCount() == 0, "A ride requires an operator.");
        ride.assignOperator(ALEX);
        printState(ride);
        verify(ride.runCycle() == 2 && ride.waitingSnapshot().get(0) == CASEY,
                "The ride fills at most its capacity in arrival order.");
        TAYLOR.beginInspection(ride);
        verify(ride.runCycle() == -1 && ride.getCycleCount() == 1 && ride.waitingSnapshot().size() == 1,
                "Inspection blocks dispatch and preserves the queue.");
        TAYLOR.finishInspection(ride, "Pass - brake test complete");
        verify(ride.runCycle() == 1 && ride.runCycle() == -1 && ride.getCycleCount() == 2,
                "A ride serves a partial batch and refuses an empty cycle.");
        printState(ride);

        show.joinQueue(RILEY);
        verify(show.runCycle() == -1, "A show requires an operator.");
        show.assignOperator(MAYA);
        printState(show);
        verify(show.runCycle() == 1 && show.runCycle() == 0 && show.getCycleCount() == 2,
                "A show counts an empty performance as one cycle.");
        printState(show);
    }

    private static void demonstratePark() {
        Park park = new Park();
        Ride ride = new Ride("R60", "Sky Spinner", 2);
        Show show = new Show("S60", "Lake Parade", 4);
        Ride quietRide = new Ride("R61", "Garden Carousel", 6);
        park.register(ride);
        park.register(show);
        park.register(quietRide);
        verify(!park.register(new Show("R60", "Conflicting attraction", 4)), "Duplicate attraction IDs are refused.");
        verify(park.findAttraction("R60") == ride && park.findAttraction("X00") == null,
                "The park handles known and unknown attraction IDs.");
        ride.assignOperator(ALEX);
        show.assignOperator(MAYA);
        ride.joinQueue(JORDAN);
        ride.joinQueue(RILEY);
        ride.runCycle();
        ride.joinQueue(JORDAN);
        ride.runCycle();
        show.joinQueue(jordanCopy());
        show.joinQueue(CASEY);
        show.runCycle();

        park.reportSeatsByAttraction();
        int distinctVisitors = park.reportDistinctVisitors();
        System.out.println("Total seats across the park: " + park.getTotalSeatsServed());
        verify(distinctVisitors == 3 && park.getTotalSeatsServed() == 5,
                "Five admissions correspond to three distinct visitors.");
    }

    private static void demonstrateBackup() throws IOException {
        Park park = new Park();
        Ride ride = new Ride("R70", "Cliffside Drop", 1);
        Show show = new Show("S70", "Evening Lights", 1);
        park.register(ride);
        park.register(show);
        ride.assignOperator(ALEX);
        show.assignOperator(MAYA);
        ride.joinQueue(CASEY);
        ride.joinQueue(JORDAN);
        ride.joinQueue(RILEY);
        show.joinQueue(JORDAN);
        show.runCycle();
        show.joinQueue(jordanCopy());
        show.runCycle();
        show.joinQueue(OTHER_JORDAN);
        ride.runCycle();
        TAYLOR.beginInspection(ride);
        TAYLOR.finishInspection(ride, "Pass - completed restraint check");
        TAYLOR.beginInspection(ride);

        Path folder = Files.createTempDirectory("park-demo-");
        Path backup = folder.resolve("park.txt");
        Path corrupted = folder.resolve("park-corrupted.txt");
        try {
            verify(ParkBackup.save(park, backup), "The park was backed up.");
            Park restored = ParkBackup.load(backup);
            verify(restored != null && samePark(park, restored),
                    "Attractions, operators, ordered queues and histories match field for field.");
            verify(restored.getTotalSeatsServed() == 3, "Restored repeat admissions contribute to the live tally.");
            Attraction restoredRide = restored.findAttraction("R70");
            verify(restoredRide.runCycle() == -1, "The restored ride still honours the active inspection.");
            TAYLOR.finishInspection((Inspectable) restoredRide, "Pass - reopened after restart");
            verify(restoredRide.runCycle() == 1 && restored.getTotalSeatsServed() == 4,
                    "The restored park can resume operations and update the tally.");

            verify(ParkBackup.load(folder.resolve("missing.txt")) == null, "A missing backup is handled.");
            verify(ParkBackup.load(folder) == null, "An unreadable backup is handled.");
            List<String> lines = Files.readAllLines(backup, StandardCharsets.UTF_8);
            lines.add(2, "WAITING|R70|invalid|Bad Age|unknown|General");
            lines.add(3, "VISIT|UNKNOWN|2200|Orphan Record|25|General");
            lines.add(4, "BROKEN|row");
            Files.write(corrupted, lines, StandardCharsets.UTF_8);
            Park recovered = ParkBackup.load(corrupted);
            verify(recovered != null && samePark(park, recovered),
                    "Malformed records are reported and all valid records are recovered.");
        } finally {
            Files.deleteIfExists(corrupted);
            Files.deleteIfExists(backup);
            Files.deleteIfExists(folder);
        }
    }

    private static void demonstrateConcurrency() throws InterruptedException, ExecutionException {
        Park park = new Park();
        Ride firstRide = new Ride("R80", "Timber Run", 2);
        Show show = new Show("S80", "Moonlight Stage", 1);
        Ride secondRide = new Ride("R81", "River Boats", 1);
        park.register(firstRide);
        park.register(show);
        park.register(secondRide);
        firstRide.assignOperator(ALEX);
        show.assignOperator(MAYA);
        secondRide.assignOperator(new Staff("0104", "Kai Brooks", 27, "Ride operator"));
        firstRide.joinQueue(JORDAN);
        firstRide.joinQueue(RILEY);
        firstRide.joinQueue(CASEY);
        show.joinQueue(JORDAN);
        show.joinQueue(jordanCopy());
        secondRide.joinQueue(OTHER_JORDAN);
        secondRide.joinQueue(RILEY);

        ParkOperations.runConcurrently(park, 2);
        System.out.println("All attraction jobs have finished.");
        park.reportSeatsByAttraction();
        int historySeats = firstRide.historySnapshot().size() + show.historySnapshot().size()
                + secondRide.historySnapshot().size();
        System.out.println("Final park-wide seat total: " + park.getTotalSeatsServed());
        verify(park.getTotalSeatsServed() == 7 && historySeats == 7,
                "The shared counter agrees with all attraction histories and the expected total.");
    }

    private static boolean samePark(Park expected, Park restored) {
        List<Attraction> expectedAttractions = expected.attractionsSnapshot();
        List<Attraction> restoredAttractions = restored.attractionsSnapshot();
        if (expectedAttractions.size() != restoredAttractions.size()) {
            return false;
        }
        for (int index = 0; index < expectedAttractions.size(); index++) {
            if (!sameAttraction(expectedAttractions.get(index), restoredAttractions.get(index))) {
                return false;
            }
        }
        return expected.getTotalSeatsServed() == restored.getTotalSeatsServed();
    }

    private static boolean sameAttraction(Attraction expected, Attraction restored) {
        if (expected.getClass() != restored.getClass()
                || !expected.getId().equals(restored.getId())
                || !expected.getName().equals(restored.getName())
                || expected.getCapacity() != restored.getCapacity()
                || expected.getCycleCount() != restored.getCycleCount()
                || !sameOperator(expected.getOperator(), restored.getOperator())
                || !sameVisitors(expected.waitingSnapshot(), restored.waitingSnapshot())
                || !sameVisitors(expected.historySnapshot(), restored.historySnapshot())) {
            return false;
        }
        if (expected instanceof Inspectable) {
            Inspectable first = (Inspectable) expected;
            Inspectable second = (Inspectable) restored;
            return first.isClosedForInspection() == second.isClosedForInspection()
                    && Objects.equals(first.getLastInspectionResult(), second.getLastInspectionResult());
        }
        return true;
    }

    private static boolean sameOperator(Staff first, Staff second) {
        if (first == null || second == null) {
            return first == second;
        }
        return samePerson(first, second) && first.getRole().equals(second.getRole());
    }

    private static boolean sameVisitors(List<Visitor> expected, List<Visitor> restored) {
        if (expected.size() != restored.size()) {
            return false;
        }
        for (int index = 0; index < expected.size(); index++) {
            Visitor first = expected.get(index);
            Visitor second = restored.get(index);
            if (!samePerson(first, second) || !first.getTicketType().equals(second.getTicketType())) {
                return false;
            }
        }
        return true;
    }

    private static boolean samePerson(Person first, Person second) {
        return first.getId().equals(second.getId()) && first.getName().equals(second.getName())
                && first.getAge() == second.getAge();
    }

    private static Visitor jordanCopy() {
        return new Visitor(JORDAN.getId(), JORDAN.getName(), JORDAN.getAge(), JORDAN.getTicketType());
    }

    private static void printState(Attraction attraction) {
        System.out.println(attraction.getName() + " cycle count: " + attraction.getCycleCount());
        attraction.printQueue();
        attraction.printHistory();
    }

    private static void heading(int part, String title) {
        System.out.println("\n=== Part " + part + " - " + title + " ===");
    }

    private static void verify(boolean condition, String description) {
        if (!condition) {
            throw new IllegalStateException("Verification failed: " + description);
        }
        System.out.println("PASS - " + description);
    }
}
