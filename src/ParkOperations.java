import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

/** Schedules each attraction's cycles as a job in a shared worker pool. */
public final class ParkOperations {
    private ParkOperations() {
    }

    /**
     * Runs one job per registered attraction and waits for every job to finish.
     * Each attraction remains responsible for admitting visitors and updating the live tally.
     */
    public static void runConcurrently(Park park, int cyclesPerAttraction)
            throws InterruptedException, ExecutionException {
        if (cyclesPerAttraction < 1) {
            throw new IllegalArgumentException("At least one cycle must be scheduled per attraction.");
        }
        List<Callable<Void>> jobs = new ArrayList<>();
        for (Attraction attraction : park.attractionsSnapshot()) {
            jobs.add(() -> {
                String worker = Thread.currentThread().getName();
                System.out.println(worker + " starting " + attraction.getId() + ".");
                for (int cycle = 0; cycle < cyclesPerAttraction; cycle++) {
                    if (Thread.currentThread().isInterrupted()) {
                        throw new InterruptedException("Attraction job interrupted.");
                    }
                    attraction.runCycle();
                }
                System.out.println(worker + " finished " + attraction.getId() + ".");
                return null;
            });
        }
        if (jobs.isEmpty()) {
            System.out.println("There are no attractions to run.");
            return;
        }

        ExecutorService pool = Executors.newFixedThreadPool(Math.min(4, jobs.size()));
        try {
            List<Future<Void>> results = pool.invokeAll(jobs);
            for (Future<Void> result : results) {
                result.get();
            }
        } finally {
            pool.shutdown();
        }
    }
}
