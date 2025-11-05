import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.ArrayList;
import java.util.List;

/** Handles reading and writing tasks to a text file. */
public class TodoStorage {
    private final Path file;

    /** Creates a storage manager for the given file path. */
    public TodoStorage(Path file) {
        this.file = file;
    }


    /** Loads all tasks from the file. */
    public List<Task> load() {
        List<Task> result = new ArrayList<>();
        if (!Files.exists(file)) {
            return result;
        }
        try (BufferedReader r = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
            String line;
            while ((line = r.readLine()) != null) {
                if (line.trim().isEmpty()) continue;
                int tab = line.indexOf('\t');
                if (tab <= 0) continue; // skip malformed lines
                String flag = line.substring(0, tab);
                String desc = line.substring(tab + 1);
                boolean completed = "1".equals(flag);
                result.add(new Task(unescape(desc), completed));
            }
        } catch (IOException e) {
            // ignore read errors and return what we have
        }
        return result;
    }

    /** Saves all tasks to the file. */
    public void save(List<Task> tasks) {
        try {
            if (file.getParent() != null) {
                Files.createDirectories(file.getParent());
            }
            try (BufferedWriter w = Files.newBufferedWriter(file, StandardCharsets.UTF_8,
                    StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING)) {
                for (Task t : tasks) {
                    String line = (t.isCompleted() ? "1" : "0") + "\t" + escape(t.getDescription());
                    w.write(line);
                    w.newLine();
                }
            }
        } catch (IOException e) {
            throw new RuntimeException("Failed to save tasks: " + e.getMessage(), e);
        }
    }

    /** Escapes special characters for safe storage. */
    private static String escape(String s) {
        return s.replace("\\", "\\\\").replace("\t", "\\t").replace("\n", "\\n").trim();
    }

    /** Unescapes stored text back to normal characters. */
    private static String unescape(String s) {
        StringBuilder out = new StringBuilder();
        boolean esc = false;
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (!esc) {
                if (c == '\\') esc = true;
                else out.append(c);
            } else {
                if (c == 't') out.append('\t');
                else if (c == 'n') out.append('\n');
                else if (c == '\\') out.append('\\');
                else { out.append('\\'); out.append(c); }
                esc = false;
            }
        }
        if (esc) out.append('\\');
        return out.toString();
    }
}
