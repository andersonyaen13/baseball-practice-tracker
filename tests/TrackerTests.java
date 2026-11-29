import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/** Dependency-free regression checks; run with the commands in the README. */
public class TrackerTests {
    private static int checks;

    public static void main(String[] args) throws IOException {
        LocalDate end = LocalDate.of(2026, 11, 29);
        PracticeSession first = new PracticeSession(end.minusDays(6), "HITTING", 30, "");
        check(first.getType().equals("hitting"), "Normalize type");
        check(first.toFileLine().endsWith("|"), "Keep empty notes");
        rejects(() -> new PracticeSession(end, "running", 10, ""));
        rejects(() -> new PracticeSession(end, "hitting", 0, ""));
        rejects(() -> new PracticeSession(end, "hitting", -1, ""));
        rejects(() -> new PracticeSession(end, "hitting", 10, "a|b"));
        rejects(() -> new PracticeSession(end, "hitting", 10, "a\nb"));

        PracticeTracker tracker = new PracticeTracker(List.of(
                new PracticeSession(end.plusDays(1), "fielding", 90, "outside"),
                new PracticeSession(end, "pitching", 20, "end boundary"), first,
                new PracticeSession(end.minusDays(7), "conditioning", 60, "outside")));
        ArrayList<PracticeSession> week = tracker.lastSevenDays(end);
        check(week.size() == 2, "Both boundaries included; outside dates excluded");
        check(PracticeTracker.totalMinutes(week) == 50, "Weekly total");
        check(PracticeTracker.totalMinutes(tracker.getSessions()) == 200, "All-time total");
        check(PracticeTracker.summary(week).contains("pitching: 20 min"), "Type summary");
        check(tracker.getSessions().get(0).getDate().equals(end.minusDays(7)), "Date order");
        ArrayList<PracticeSession> copy = tracker.getSessions();
        copy.clear();
        check(tracker.getSessions().size() == 4, "Returned list is independent");
        check(new PracticeTracker(List.of()).lastSevenDays(end).isEmpty(), "Empty week");

        Path folder = Files.createTempDirectory("baseball-tests-");
        Path file = folder.resolve("nested/sessions.txt");
        check(SessionFile.load(file).isEmpty(), "Missing file starts empty");
        SessionFile.save(file, week);
        ArrayList<PracticeSession> loaded = SessionFile.load(file);
        check(loaded.size() == 2 && loaded.get(0).getNotes().isEmpty(), "Round trip");
        check(loaded.get(1).toFileLine().equals(week.get(1).toFileLine()), "All fields persist");
        loaded.remove(0);
        SessionFile.save(file, loaded);
        tracker.replaceSessions(loaded);
        check(SessionFile.load(file).size() == 1, "Deletion persists");
        check(tracker.getSessions().size() == 1, "Deletion updates memory");
        SessionFile.save(file, List.of());
        check(SessionFile.load(file).isEmpty(), "Deleting final record leaves valid empty file");

        String broken = "2026-02-30|hitting|20|invalid date\n";
        Files.writeString(file, broken);
        try {
            SessionFile.load(file);
            throw new AssertionError("Malformed data accepted");
        } catch (IOException expected) {
            check(expected.getMessage().contains("line 1"), "Malformed record reports line");
        }
        check(Files.readString(file).equals(broken), "Load error preserves file");
        Path blocked = folder.resolve("not-a-directory");
        Files.writeString(blocked, "keep this");
        try {
            SessionFile.save(blocked.resolve("sessions.txt"), week);
            throw new AssertionError("Impossible save accepted");
        } catch (IOException expected) {
            check(Files.readString(blocked).equals("keep this"), "Failed save preserves data");
        }
        System.out.println("Passed " + checks + " checks.");
    }

    private static void check(boolean condition, String description) {
        if (!condition) {
            throw new AssertionError(description);
        }
        checks++;
    }

    private static void rejects(Runnable action) {
        try {
            action.run();
            throw new AssertionError("Invalid session accepted");
        } catch (IllegalArgumentException expected) {
            checks++;
        }
    }
}
