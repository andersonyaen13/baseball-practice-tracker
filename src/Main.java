import java.io.IOException;
import java.nio.file.Path;
import java.time.DateTimeException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Scanner;

/** Command-line entry point for the Baseball Practice Tracker. */
public class Main {
    public static void main(String[] args) {
        if (args.length > 1) {
            System.out.println("Usage: java -cp out Main [data-file]");
            return;
        }
        Path path = Path.of(args.length == 1 ? args[0] : "data/sessions.txt");
        PracticeTracker tracker;
        try {
            tracker = new PracticeTracker(SessionFile.load(path));
        } catch (IOException exception) {
            System.out.println("Cannot load practice records: " + exception.getMessage());
            System.out.println("No changes were made. Fix the file before restarting.");
            return;
        }
        System.out.println("Baseball Practice Tracker");
        System.out.println("Data file: " + path);
        try (Scanner scanner = new Scanner(System.in)) {
            while (true) {
                System.out.println("\n1. Add session\n2. View sessions\n3. View progress"
                        + "\n4. Seven-day summary\n5. Delete session\n0. Exit");
                String choice = read(scanner, "Choose an option: ");
                if (choice == null || choice.equals("0")) {
                    System.out.println("Goodbye!");
                    return;
                }
                try {
                    switch (choice) {
                        case "1":
                            addSession(scanner, tracker, path);
                            break;
                        case "2":
                            showSessions(tracker.getSessions());
                            break;
                        case "3":
                            System.out.print(PracticeTracker.summary(tracker.getSessions()));
                            break;
                        case "4":
                            LocalDate end = readDate(scanner, "End date (YYYY-MM-DD): ");
                            if (end == null) {
                                return;
                            }
                            System.out.println("Range: " + end.minusDays(6) + " through " + end);
                            System.out.print(PracticeTracker.summary(tracker.lastSevenDays(end)));
                            break;
                        case "5":
                            deleteSession(scanner, tracker, path);
                            break;
                        default:
                            System.out.println("Choose a listed menu option.");
                    }
                } catch (DateTimeException exception) {
                    System.out.println("Enter a real date in YYYY-MM-DD format.");
                } catch (IllegalArgumentException exception) {
                    System.out.println("Invalid input: " + exception.getMessage());
                } catch (IOException exception) {
                    System.out.println("Save failed. No changes were applied: "
                            + exception.getMessage());
                }
            }
        }
    }

    private static String read(Scanner scanner, String prompt) {
        System.out.print(prompt);
        if (!scanner.hasNextLine()) {
            return null;
        }
        return scanner.nextLine().trim();
    }

    private static void addSession(Scanner scanner, PracticeTracker tracker, Path path)
            throws IOException {
        LocalDate date = readDate(scanner, "Date (YYYY-MM-DD): ");
        if (date == null) {
            return;
        }
        String type = readType(scanner);
        if (type == null) {
            return;
        }
        Integer minutes = readMinutes(scanner);
        if (minutes == null) {
            return;
        }
        String notes = read(scanner, "Notes (optional): ");
        if (notes == null) {
            return;
        }
        PracticeSession session = new PracticeSession(date, type, minutes, notes);
        ArrayList<PracticeSession> updated = tracker.getSessions();
        updated.add(session);
        SessionFile.save(path, updated);
        // Only change memory after saving succeeds, so the file and tracker agree.
        tracker.add(session);
        System.out.println("Session saved.");
    }

    private static LocalDate readDate(Scanner scanner, String prompt) {
        while (true) {
            String input = read(scanner, prompt);
            if (input == null) {
                return null;
            }
            try {
                return LocalDate.parse(input);
            } catch (DateTimeException exception) {
                System.out.println("Enter a real date in YYYY-MM-DD format.");
            }
        }
    }

    private static String readType(Scanner scanner) {
        while (true) {
            String input = read(scanner, "Type (hitting/pitching/fielding/conditioning): ");
            if (input == null) {
                return null;
            }
            for (int i = 0; i < PracticeSession.TYPES.length; i++) {
                if (PracticeSession.TYPES[i].equalsIgnoreCase(input)) {
                    return PracticeSession.TYPES[i];
                }
            }
            System.out.println("Choose hitting, pitching, fielding, or conditioning.");
        }
    }

    private static Integer readMinutes(Scanner scanner) {
        while (true) {
            String input = read(scanner, "Minutes: ");
            if (input == null) {
                return null;
            }
            try {
                int minutes = Integer.parseInt(input);
                if (minutes > 0) {
                    return minutes;
                }
            } catch (NumberFormatException exception) {
                // Invalid numbers and nonpositive values both need the same prompt.
            }
            System.out.println("Minutes must be a positive whole number.");
        }
    }

    private static void showSessions(ArrayList<PracticeSession> sessions) {
        if (sessions.isEmpty()) {
            System.out.println("No sessions recorded.");
        }
        for (int i = 0; i < sessions.size(); i++) {
            System.out.println((i + 1) + ". " + sessions.get(i));
        }
    }

    private static void deleteSession(Scanner scanner, PracticeTracker tracker, Path path)
            throws IOException {
        ArrayList<PracticeSession> updated = tracker.getSessions();
        showSessions(updated);
        if (updated.isEmpty()) {
            return;
        }
        String number = read(scanner, "Session number to delete (0 cancels): ");
        if (number == null) {
            return;
        }
        int index = Integer.parseInt(number) - 1;
        if (index == -1) {
            System.out.println("Deletion cancelled.");
            return;
        }
        if (index < 0 || index >= updated.size()) {
            System.out.println("Choose a session number from the displayed list.");
            return;
        }
        String confirmation = read(scanner, "Delete " + updated.get(index) + "? (yes/no): ");
        if (!"yes".equalsIgnoreCase(confirmation)) {
            System.out.println("Deletion cancelled.");
            return;
        }
        updated.remove(index);
        SessionFile.save(path, updated);
        tracker.replaceSessions(updated);
        System.out.println("Session deleted and saved.");
    }
}
