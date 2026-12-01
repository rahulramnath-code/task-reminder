import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Manages the in-memory collection of tasks, CRUD operations, and active nudge checks.
 */
public class TaskManager {
    private static final int CHECK_IN_MINUTES = 60;

    private final List<Task> tasks = new ArrayList<>();
    private int nextId = 1;

    public synchronized void loadTasks(List<Task> initialTasks) {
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

    public synchronized Task addTask(String title) {
        Task task = new Task(String.valueOf(nextId++), title.trim(), false);
        tasks.add(task);
        return task;
    }

    public synchronized List<Task> getAllTasks() {
        return new ArrayList<>(tasks);
    }

    public synchronized Optional<Task> findById(String id) {
        return tasks.stream()
                .filter(task -> task.getId().equals(id.trim()))
                .findFirst();
    }

    public synchronized boolean completeTask(String id) {
        Optional<Task> match = findById(id);
        if (match.isPresent()) {
            match.get().setCompleted(true);
            return true;
        }
        return false;
    }

    public synchronized boolean deleteTask(String id) {
        return tasks.removeIf(task -> task.getId().equals(id.trim()));
    }

    public synchronized boolean startTask(String id) {
        Optional<Task> match = findById(id);
        if (match.isPresent() && !match.get().isCompleted()) {
            match.get().startTask();
            return true;
        }
        return false;
    }

    public synchronized boolean updateNudgeInterval(String id, int minutes) {
        if (minutes <= 0) {
            return false;
        }
        Optional<Task> match = findById(id);
        if (match.isPresent() && !match.get().isCompleted()) {
            match.get().setNudgeMinutes(minutes);
            match.get().resetNudgeTimer();
            return true;
        }
        return false;
    }

    /**
     * Checks all incomplete tasks for due 15-minute start nudges or 60-minute check-ins.
     */
    public synchronized List<String> collectDueAlerts() {
        List<String> alerts = new ArrayList<>();
        LocalDateTime now = LocalDateTime.now();
        for (Task task : tasks) {
            if (task.isCompleted()) {
                continue;
            }
            long elapsedMinutes = Duration.between(task.getLastNudgedAt(), now).toMinutes();
            if (!task.isStarted() && elapsedMinutes >= task.getNudgeMinutes()) {
                task.resetNudgeTimer();
                alerts.add("[NUDGE] Task #" + task.getId() + " (\"" + task.getTitle() + "\") hasn't been started yet! Type 'start " + task.getId() + "' when you begin.");
            } else if (task.isStarted() && elapsedMinutes >= CHECK_IN_MINUTES) {
                task.resetNudgeTimer();
                alerts.add("[CHECK-IN] Have you finished Task #" + task.getId() + " (\"" + task.getTitle() + "\")? Type 'done " + task.getId() + "' if complete.");
            }
        }
        return alerts;
    }
}
