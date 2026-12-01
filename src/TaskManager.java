import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Manages the in-memory collection of tasks and core CRUD operations.
 */
public class TaskManager {
    private final List<Task> tasks = new ArrayList<>();
    private int nextId = 1;

    /**
     * Replaces in-memory tasks with loaded tasks and updates the next available ID.
     */
    public void loadTasks(List<Task> initialTasks) {
        tasks.clear();
        tasks.addAll(initialTasks);
        int maxId = 0;
        for (Task task : tasks) {
            try {
                maxId = Math.max(maxId, Integer.parseInt(task.getId()));
            } catch (NumberFormatException ignored) {
            }
        }
        nextId = maxId + 1;
    }

    /**
     * Creates and adds a new incomplete task with an auto-incremented ID.
     */
    public Task addTask(String title) {
        Task task = new Task(String.valueOf(nextId++), title.trim(), false);
        tasks.add(task);
        return task;
    }

    public List<Task> getAllTasks() {
        return new ArrayList<>(tasks);
    }

    public Optional<Task> findById(String id) {
        return tasks.stream()
                .filter(task -> task.getId().equals(id.trim()))
                .findFirst();
    }

    public boolean completeTask(String id) {
        Optional<Task> match = findById(id);
        if (match.isPresent()) {
            match.get().setCompleted(true);
            return true;
        }
        return false;
    }

    public boolean deleteTask(String id) {
        return tasks.removeIf(task -> task.getId().equals(id.trim()));
    }
}
