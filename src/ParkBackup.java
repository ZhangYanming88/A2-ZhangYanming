import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

/** Saves and restores one park as UTF-8, pipe-delimited text. */
public final class ParkBackup {
    private static final String HEADER = "PARK|1";

    private ParkBackup() {
    }

    /**
     * Writes a complete temporary file before replacing the previous backup.
     * For one park-wide instant, save after all operating jobs have finished.
     */
    public static boolean save(Park park, Path path) {
        Path temporary = null;
        try {
            Path target = path.toAbsolutePath();
            temporary = Files.createTempFile(target.getParent(), "park-", ".tmp");
            try (BufferedWriter writer = Files.newBufferedWriter(temporary, StandardCharsets.UTF_8)) {
                writeLine(writer, HEADER);
                for (Attraction attraction : park.attractionsSnapshot()) {
                    writeAttraction(writer, attraction);
                }
            }

            try {
                Files.move(temporary, target, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
            } catch (AtomicMoveNotSupportedException exception) {
                Files.move(temporary, target, StandardCopyOption.REPLACE_EXISTING);
            }
            System.out.println("Backup saved to " + path + ".");
            return true;
        } catch (IOException exception) {
            System.out.println("Backup could not be saved to " + path + ": " + exception.getMessage());
            return false;
        } finally {
            if (temporary != null) {
                try {
                    Files.deleteIfExists(temporary);
                } catch (IOException exception) {
                    System.out.println("Could not remove temporary backup: " + exception.getMessage());
                }
            }
        }
    }

    /**
     * Restores a new park, skipping individual bad records and reporting line numbers.
     * @return the restored park, or null when the file cannot be opened or read as a backup
     */
    public static Park load(Path path) {
        Park restored = new Park();
        int skipped = 0;
        try (BufferedReader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
            if (!HEADER.equals(reader.readLine())) {
                System.out.println("Restore refused for " + path + ": missing or unsupported backup header.");
                return null;
            }
            int lineNumber = 1;
            String line = reader.readLine();
            while (line != null) {
                lineNumber++;
                try {
                    restoreRecord(restored, line.split("\\|", -1));
                } catch (IllegalArgumentException exception) {
                    skipped++;
                    System.out.println("Skipped backup line " + lineNumber + ": " + exception.getMessage());
                }
                line = reader.readLine();
            }
        } catch (NoSuchFileException exception) {
            System.out.println("Restore could not start: backup file is missing at " + path + ".");
            return null;
        } catch (IOException exception) {
            System.out.println("Backup could not be read at " + path + ": " + exception.getMessage());
            return null;
        }

        System.out.println("Backup restored from " + path + ". Attractions: "
                + restored.attractionsSnapshot().size() + ", malformed records skipped: " + skipped + ".");
        return restored;
    }

    private static void writeAttraction(BufferedWriter writer, Attraction attraction) throws IOException {
        // The cycle, operator and inspection values are copied under the same monitor.
        synchronized (attraction) {
            String kind;
            String closed = "";
            String result = "";
            if (attraction instanceof Ride) {
                Ride ride = (Ride) attraction;
                kind = "RIDE";
                closed = Boolean.toString(ride.isClosedForInspection());
                if (ride.getLastInspectionResult() != null) {
                    result = ride.getLastInspectionResult();
                }
            } else if (attraction instanceof Show) {
                kind = "SHOW";
            } else {
                throw new IOException("Unsupported attraction type for " + attraction.getId());
            }

            String id = attraction.getId();
            writeLine(writer, String.join("|", "ATTRACTION", id, kind, attraction.getName(),
                    Integer.toString(attraction.getCapacity()), Integer.toString(attraction.getCycleCount()),
                    closed, result));

            Staff staff = attraction.getOperator();
            if (staff != null) {
                writeLine(writer, personLine("OPERATOR", id, staff, staff.getRole()));
            }
            for (Visitor visitor : attraction.waitingSnapshot()) {
                writeLine(writer, personLine("WAITING", id, visitor, visitor.getTicketType()));
            }
            for (Visitor visitor : attraction.historySnapshot()) {
                writeLine(writer, personLine("VISIT", id, visitor, visitor.getTicketType()));
            }
        }
    }

    private static String personLine(String kind, String attractionId, Person person, String detail) {
        return String.join("|", kind, attractionId, person.getId(), person.getName(),
                Integer.toString(person.getAge()), detail);
    }

    private static void writeLine(BufferedWriter writer, String line) throws IOException {
        writer.write(line);
        writer.newLine();
    }

    private static void restoreRecord(Park park, String[] fields) {
        switch (fields[0]) {
            case "ATTRACTION":
                restoreAttraction(park, fields);
                break;
            case "OPERATOR":
            case "WAITING":
            case "VISIT":
                restorePerson(park, fields);
                break;
            default:
                throw new IllegalArgumentException("Unknown record type '" + fields[0] + "'.");
        }
    }

    private static void restoreAttraction(Park park, String[] fields) {
        requireFieldCount(fields, 8);
        int capacity = Integer.parseInt(fields[4]);
        int cycles = Integer.parseInt(fields[5]);
        Attraction attraction;
        if (fields[2].equals("RIDE")) {
            if (!fields[6].equals("true") && !fields[6].equals("false")) {
                throw new IllegalArgumentException("Expected a true or false ride inspection status.");
            }
            String result = fields[7].isEmpty() ? null : fields[7];
            attraction = new Ride(fields[1], fields[3], capacity, cycles, Boolean.parseBoolean(fields[6]), result);
        } else if (fields[2].equals("SHOW")) {
            if (!fields[6].isEmpty() || !fields[7].isEmpty()) {
                throw new IllegalArgumentException("A show has no inspection fields.");
            }
            attraction = new Show(fields[1], fields[3], capacity, cycles);
        } else {
            throw new IllegalArgumentException("Unknown attraction type '" + fields[2] + "'.");
        }

        if (!park.register(attraction)) {
            throw new IllegalArgumentException("Duplicate attraction ID '" + attraction.getId() + "'.");
        }
    }

    private static void restorePerson(Park park, String[] fields) {
        requireFieldCount(fields, 6);
        Attraction attraction = park.attractionForId(fields[1]);
        if (attraction == null) {
            throw new IllegalArgumentException("No registered attraction with ID '" + fields[1] + "'.");
        }
        int age = Integer.parseInt(fields[4]);
        if (fields[0].equals("OPERATOR")) {
            if (attraction.getOperator() != null) {
                throw new IllegalArgumentException("Operator already restored for '" + fields[1] + "'.");
            }
            attraction.assignOperator(new Staff(fields[2], fields[3], age, fields[5]));
        } else {
            Visitor visitor = new Visitor(fields[2], fields[3], age, fields[5]);
            if (fields[0].equals("WAITING")) {
                attraction.joinQueue(visitor);
            } else {
                attraction.recordVisit(visitor);
            }
        }
    }

    private static void requireFieldCount(String[] fields, int expected) {
        if (fields.length != expected) {
            throw new IllegalArgumentException("Expected " + expected + " fields, found " + fields.length + ".");
        }
    }
}
