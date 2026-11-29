import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/** Reads and safely replaces the local practice file. */
public class SessionFile {
    public static ArrayList<PracticeSession> load(Path path) throws IOException {
        ArrayList<PracticeSession> sessions = new ArrayList<>();
        if (Files.notExists(path)) {
            return sessions;
        }
        try (BufferedReader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
            String line;
            int lineNumber = 0;
            while ((line = reader.readLine()) != null) {
                lineNumber++;
                // Keep an empty notes field at the end of a record.
                String[] fields = line.split("\\|", -1);
                try {
                    if (fields.length != 4) {
                        throw new IllegalArgumentException("Expected four fields.");
                    }
                    sessions.add(new PracticeSession(LocalDate.parse(fields[0]), fields[1],
                            Integer.parseInt(fields[2]), fields[3]));
                } catch (IllegalArgumentException | java.time.DateTimeException exception) {
                    throw new IOException("Invalid record on line " + lineNumber + ": "
                            + exception.getMessage(), exception);
                }
            }
        }
        return sessions;
    }

    public static void save(Path path, List<PracticeSession> sessions) throws IOException {
        Path destination = path.toAbsolutePath();
        Path parent = destination.getParent();
        Files.createDirectories(parent);
        Path temporary = Files.createTempFile(parent, "sessions-", ".tmp");
        try {
            try (BufferedWriter writer = Files.newBufferedWriter(temporary,
                    StandardCharsets.UTF_8)) {
                for (int i = 0; i < sessions.size(); i++) {
                    writer.write(sessions.get(i).toFileLine());
                    writer.newLine();
                }
            }
            // Finish writing before replacing the old file, so failed writes keep old data.
            try {
                Files.move(temporary, destination, StandardCopyOption.ATOMIC_MOVE,
                        StandardCopyOption.REPLACE_EXISTING);
            } catch (AtomicMoveNotSupportedException exception) {
                Files.move(temporary, destination, StandardCopyOption.REPLACE_EXISTING);
            }
        } finally {
            Files.deleteIfExists(temporary);
        }
    }
}
