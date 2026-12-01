import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * Handles saving and loading tasks to a local pipe-delimited text file.
 */
public class TaskStorage {
    private final Path filePath;

    public TaskStorage(String fileName) {
        this.filePath = Path.of(fileName);
    }

    /**
     * Writes all current tasks to disk in "id|completed|title" format.
     */
    public void save(List<Task> tasks) throws IOException {
        List<String> lines = new ArrayList<>();
        for (Task task : tasks) {
            String safeTitle = task.getTitle().replace("|", "/");
            lines.add(task.getId() + "|" + task.isCompleted() + "|" + safeTitle);
        }
        Files.write(filePath, lines);
    }

    /**
     * Reads saved tasks from disk, returning an empty list if none exist yet.
     */
    public List<Task> load() throws IOException {
        List<Task> loaded = new ArrayList<>();
        if (!Files.exists(filePath)) {
            return loaded;
        }
        for (String line : Files.readAllLines(filePath)) {
            String[] parts = line.split("\\|", 3);
            if (parts.length == 3) {
                String id = parts[0];
                boolean completed = Boolean.parseBoolean(parts[1]);
                String title = parts[2];
                loaded.add(new Task(id, title, completed));
            }
        }
        return loaded;
    }
}
