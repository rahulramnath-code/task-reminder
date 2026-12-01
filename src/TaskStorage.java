import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Handles saving and loading tasks (including nudge schedule metadata) to disk.
 */
public class TaskStorage {
    private final Path filePath;

    public TaskStorage(String fileName) {
        this.filePath = Path.of(fileName);
    }

    /**
     * Writes all current tasks in "id|completed|started|nudgeMinutes|lastNudgedAt|title" format.
     */
    public void save(List<Task> tasks) throws IOException {
        List<String> lines = new ArrayList<>();
        for (Task task : tasks) {
            String safeTitle = task.getTitle().replace("|", "/");
            lines.add(String.join("|",
                    task.getId(),
                    String.valueOf(task.isCompleted()),
                    String.valueOf(task.isStarted()),
                    String.valueOf(task.getNudgeMinutes()),
                    task.getLastNudgedAt().toString(),
                    safeTitle));
        }
        Files.write(filePath, lines);
    }

    /**
     * Reads saved tasks from disk, supporting both MVP 3-field and extended 6-field records.
     */
    public List<Task> load() throws IOException {
        List<Task> loaded = new ArrayList<>();
        if (!Files.exists(filePath)) {
            return loaded;
        }
        for (String line : Files.readAllLines(filePath)) {
            String[] parts = line.split("\\|", 6);
            if (parts.length == 6) {
                String id = parts[0];
                boolean completed = Boolean.parseBoolean(parts[1]);
                boolean started = Boolean.parseBoolean(parts[2]);
                int nudgeMinutes = Integer.parseInt(parts[3]);
                LocalDateTime lastNudgedAt = LocalDateTime.parse(parts[4]);
                String title = parts[5];
                loaded.add(new Task(id, title, completed, started, nudgeMinutes, lastNudgedAt));
            } else {
                String[] legacy = line.split("\\|", 3);
                if (legacy.length == 3) {
                    loaded.add(new Task(legacy[0], legacy[2], Boolean.parseBoolean(legacy[1])));
                }
            }
        }
        return loaded;
    }
}
