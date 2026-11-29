import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/** Stores sessions and calculates practice-time summaries. */
public class PracticeTracker {
    private final ArrayList<PracticeSession> sessions;

    public PracticeTracker(List<PracticeSession> initial) {
        sessions = new ArrayList<>(initial);
    }

    public void add(PracticeSession session) {
        sessions.add(session);
    }

    /** Replaces memory only after the caller has saved the proposed change. */
    public void replaceSessions(List<PracticeSession> updated) {
        sessions.clear();
        sessions.addAll(updated);
    }

    /** Returns a copy so callers cannot accidentally change the stored list. */
    public ArrayList<PracticeSession> getSessions() {
        ArrayList<PracticeSession> sorted = new ArrayList<>(sessions);
        sorted.sort(Comparator.comparing(PracticeSession::getDate));
        return sorted;
    }

    public static long totalMinutes(List<PracticeSession> records) {
        long total = 0;
        for (int i = 0; i < records.size(); i++) {
            total += records.get(i).getMinutes();
        }
        return total;
    }

    /** Includes the end date and the six preceding dates. */
    public ArrayList<PracticeSession> lastSevenDays(LocalDate end) {
        LocalDate start = end.minusDays(6);
        ArrayList<PracticeSession> selected = new ArrayList<>();
        ArrayList<PracticeSession> sorted = getSessions();
        for (int i = 0; i < sorted.size(); i++) {
            PracticeSession session = sorted.get(i);
            if (!session.getDate().isBefore(start) && !session.getDate().isAfter(end)) {
                selected.add(session);
            }
        }
        return selected;
    }

    public static String summary(List<PracticeSession> records) {
        StringBuilder text = new StringBuilder();
        text.append("Sessions: ").append(records.size()).append('\n');
        text.append("Total minutes: ").append(totalMinutes(records)).append('\n');
        for (int i = 0; i < PracticeSession.TYPES.length; i++) {
            String type = PracticeSession.TYPES[i];
            long minutes = 0;
            for (int j = 0; j < records.size(); j++) {
                if (records.get(j).getType().equals(type)) {
                    minutes += records.get(j).getMinutes();
                }
            }
            text.append(type).append(": ").append(minutes).append(" min\n");
        }
        return text.toString();
    }
}
