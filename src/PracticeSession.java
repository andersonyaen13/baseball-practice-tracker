import java.time.LocalDate;
import java.util.Locale;

/** One validated baseball practice record. */
public class PracticeSession {
    public static final String[] TYPES = {
        "hitting", "pitching", "fielding", "conditioning"
    };

    private final LocalDate date;
    private final String type;
    private final int minutes;
    private final String notes;

    public PracticeSession(LocalDate date, String type, int minutes, String notes) {
        if (date == null || type == null || notes == null) {
            throw new IllegalArgumentException("Date, type, and notes cannot be null.");
        }
        String normalized = type.trim().toLowerCase(Locale.ROOT);
        boolean known = false;
        for (int i = 0; i < TYPES.length; i++) {
            if (TYPES[i].equals(normalized)) {
                known = true;
            }
        }
        if (!known) {
            throw new IllegalArgumentException("Choose hitting, pitching, fielding, or conditioning.");
        }
        if (minutes <= 0) {
            throw new IllegalArgumentException("Minutes must be a positive whole number.");
        }
        // These characters would break the one-record-per-line storage format.
        if (notes.contains("|") || notes.contains("\n") || notes.contains("\r")) {
            throw new IllegalArgumentException("Notes cannot contain | or line breaks.");
        }
        this.date = date;
        this.type = normalized;
        this.minutes = minutes;
        this.notes = notes.trim();
    }

    public LocalDate getDate() {
        return date;
    }

    public String getType() {
        return type;
    }

    public int getMinutes() {
        return minutes;
    }

    public String getNotes() {
        return notes;
    }

    public String toFileLine() {
        return date + "|" + type + "|" + minutes + "|" + notes;
    }

    @Override
    public String toString() {
        String text = date + " | " + type + " | " + minutes + " min";
        if (!notes.isEmpty()) {
            text += " | " + notes;
        }
        return text;
    }
}
