import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedList;
import java.util.List;
import java.util.Queue;

/** Shared queue, visit history and operating cycle for all attractions. */
public abstract class Attraction {
    private final String id;
    private final String name;
    private final int capacity;
    private final Queue<Visitor> waiting = new LinkedList<>();
    private final List<Visitor> history = new ArrayList<>();
    private int cycles;
    private Staff operator;
    private SeatCounter parkCounter;

    protected Attraction(String id, String name, int capacity, int cycles) {
        this.id = TextFields.required(id, "Attraction ID");
        this.name = TextFields.required(name, "Attraction name");
        if (capacity < 1 || cycles < 0) {
            throw new IllegalArgumentException("Capacity must be positive and cycle count cannot be negative.");
        }
        this.capacity = capacity;
        this.cycles = cycles;
    }

    public final String getId() {
        return id;
    }

    public final String getName() {
        return name;
    }

    public final int getCapacity() {
        return capacity;
    }

    public final synchronized Staff getOperator() {
        return operator;
    }

    public final synchronized int getCycleCount() {
        return cycles;
    }

    /** Assigns or replaces the member of staff operating this attraction. */
    public final synchronized void assignOperator(Staff staff) {
        if (staff == null) {
            throw new IllegalArgumentException("Use removeOperator to clear an operator.");
        }
        operator = staff;
        log("Operator assigned: " + staff);
    }

    /** Clears the current operator, if any. */
    public final synchronized void removeOperator() {
        if (operator == null) {
            log("There is no operator to remove.");
            return;
        }
        log("Operator removed: " + operator.getName());
        operator = null;
    }

    /** Adds a visitor to the back of the waiting line. */
    public final synchronized void joinQueue(Visitor visitor) {
        requireVisitor(visitor);
        waiting.offer(visitor);
        log("Joined the waiting line: " + visitor);
    }

    /** Takes the next visitor from the front of the line, or returns null if empty. */
    public final synchronized Visitor pollNextVisitor() {
        Visitor visitor = waiting.poll();
        if (visitor == null) {
            log("Nobody is waiting.");
        } else {
            log("Called from the waiting line: " + visitor);
        }
        return visitor;
    }

    /** Returns a copy in arrival order, protecting the live queue from callers. */
    public final synchronized List<Visitor> waitingSnapshot() {
        return new ArrayList<>(waiting);
    }

    /** Prints the waiting visitors in arrival order. */
    public final void printQueue() {
        printVisitors("Waiting line", waitingSnapshot());
    }

    /** Records one admission, including repeat admissions of the same visitor. */
    public final synchronized void recordVisit(Visitor visitor) {
        requireVisitor(visitor);
        history.add(visitor);
        if (parkCounter != null) {
            parkCounter.add(1);
        }
        log("Visit recorded: " + visitor);
    }

    /** Checks whether this visitor ID appears in the visit history. */
    public final synchronized boolean hasServed(Visitor visitor) {
        requireVisitor(visitor);
        boolean served = history.contains(visitor);
        log("Visitor ID " + visitor.getId() + " appears in history: " + served);
        return served;
    }

    /** Reports and returns the total admissions for this attraction. */
    public final synchronized int reportSeatsServed() {
        log("Seats served: " + history.size());
        return history.size();
    }

    /** Returns a copy in service order, including every repeat visit. */
    public final synchronized List<Visitor> historySnapshot() {
        return new ArrayList<>(history);
    }

    /** Prints the visit history in service order. */
    public final void printHistory() {
        printVisitors("Visit history in service order", historySnapshot());
    }

    /** Prints a sorted copy of the history using the visitor's natural ordering. */
    public final void printHistoryByAge() {
        List<Visitor> sorted = historySnapshot();
        Collections.sort(sorted);
        printVisitors("Visit history by age", sorted);
    }

    /** Prints a sorted copy of the history using name, then ticket type. */
    public final void printHistoryByNameAndTicket() {
        List<Visitor> sorted = historySnapshot();
        Collections.sort(sorted, Visitor.BY_NAME_THEN_TICKET);
        printVisitors("Visit history by name and ticket type", sorted);
    }

    /**
     * Runs one cycle with the current operator and the concrete attraction's rules.
     * @return admissions for the completed cycle, or -1 if the cycle was refused
     */
    public final synchronized int runCycle() {
        if (operator == null) {
            log("Cycle refused: no operator.");
            return -1;
        }
        String reason = cycleRefusalReason();
        if (reason != null) {
            log("Cycle refused: " + reason + ".");
            return -1;
        }

        int admitted = Math.min(capacity, waiting.size());
        for (int index = 0; index < admitted; index++) {
            recordVisit(pollNextVisitor());
        }
        cycles++;
        log("Cycle " + cycles + " completed by " + operator.getName() + ", seats served: " + admitted);
        return admitted;
    }

    /** Gives each kind of attraction a chance to refuse a cycle. Null permits it. */
    protected abstract String cycleRefusalReason();

    /** Called from the concrete cycle rule while runCycle holds this object's monitor. */
    protected final boolean hasWaitingVisitors() {
        return !waiting.isEmpty();
    }

    /** Connects an attraction to exactly one park and counts its existing admissions. */
    final synchronized boolean attachCounter(SeatCounter counter) {
        if (parkCounter != null) {
            return false;
        }
        parkCounter = counter;
        parkCounter.add(history.size());
        return true;
    }

    private void printVisitors(String description, List<Visitor> visitors) {
        log(description + " (" + visitors.size() + "):");
        for (Visitor visitor : visitors) {
            System.out.println("  " + visitor);
        }
    }

    private void requireVisitor(Visitor visitor) {
        if (visitor == null) {
            throw new IllegalArgumentException("A visitor is required.");
        }
    }

    private void log(String message) {
        System.out.println("[" + id + " " + name + "] " + message);
    }
}
