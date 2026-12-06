import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** Registry and admissions reports for one day of park operations. */
public final class Park {
    private final Map<String, Attraction> attractions = new LinkedHashMap<>();
    private final SeatCounter seats = new SeatCounter();

    /** Registers a new ID and includes the attraction's existing history in the total. */
    public synchronized boolean register(Attraction attraction) {
        if (attraction == null) {
            throw new IllegalArgumentException("An attraction is required.");
        }
        String id = attraction.getId();
        if (attractions.containsKey(id)) {
            System.out.println("Registration refused: duplicate attraction ID " + id + ".");
            return false;
        }
        if (!attraction.attachCounter(seats)) {
            System.out.println("Registration refused: " + id + " already belongs to a park.");
            return false;
        }

        attractions.put(id, attraction);
        System.out.println("Registered " + id + ": " + attraction.getName());
        return true;
    }

    /** Looks up an attraction directly by ID and reports the result. */
    public Attraction findAttraction(String id) {
        Attraction attraction = attractionForId(id);
        if (attraction == null) {
            System.out.println("Lookup " + id + ": unknown attraction.");
        } else {
            System.out.println("Lookup " + id + ": " + attraction.getName());
        }
        return attraction;
    }

    /** Looks up a related record during restore without logging each visitor lookup. */
    synchronized Attraction attractionForId(String id) {
        return attractions.get(id);
    }

    /** Returns a copy of the registry values in registration order. */
    public synchronized List<Attraction> attractionsSnapshot() {
        return new ArrayList<>(attractions.values());
    }

    /** Prints the number of seats served at each attraction. */
    public void reportSeatsByAttraction() {
        for (Attraction attraction : attractionsSnapshot()) {
            attraction.reportSeatsServed();
        }
    }

    /** Uses visitor identity to count each person once across all histories. */
    public int reportDistinctVisitors() {
        Set<Visitor> visitors = new HashSet<>();
        for (Attraction attraction : attractionsSnapshot()) {
            visitors.addAll(attraction.historySnapshot());
        }
        System.out.println("Distinct visitors across the park: " + visitors.size());
        return visitors.size();
    }

    /** Returns the live count of admissions, including repeat visits. */
    public long getTotalSeatsServed() {
        return seats.get();
    }
}
