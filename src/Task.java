import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Represents a single to-do item with completion state, active status, and reminder timing.
 */
public class Task {
    private static final DateTimeFormatter DISPLAY_FMT = DateTimeFormatter.ofPattern("HH:mm");

    private final String id;
    private final String title;
    private boolean completed;
    private boolean started;
    private int nudgeMinutes;
    private LocalDateTime lastNudgedAt;

    public Task(String id, String title, boolean completed) {
        this(id, title, completed, false, 15, LocalDateTime.now());
    }

    public Task(String id, String title, boolean completed, boolean started, int nudgeMinutes, LocalDateTime lastNudgedAt) {
        this.id = id;
        this.title = title;
        this.completed = completed;
        this.started = started;
        this.nudgeMinutes = nudgeMinutes;
        this.lastNudgedAt = lastNudgedAt != null ? lastNudgedAt : LocalDateTime.now();
    }

    public String getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public boolean isCompleted() {
        return completed;
    }

    public void setCompleted(boolean completed) {
        this.completed = completed;
    }

    public boolean isStarted() {
        return started;
    }

    public void startTask() {
        this.started = true;
        this.lastNudgedAt = LocalDateTime.now();
    }

    public int getNudgeMinutes() {
        return nudgeMinutes;
    }

    public void setNudgeMinutes(int nudgeMinutes) {
        this.nudgeMinutes = nudgeMinutes;
    }

    public LocalDateTime getLastNudgedAt() {
        return lastNudgedAt;
    }

    public void resetNudgeTimer() {
        this.lastNudgedAt = LocalDateTime.now();
    }

    @Override
    public String toString() {
        String status = completed ? "[x]" : (started ? "[~]" : "[ ]");
        String timerInfo = completed
                ? " (done)"
                : (started ? " (in progress, 60m check-in)" : " (nudge every " + nudgeMinutes + "m since " + lastNudgedAt.format(DISPLAY_FMT) + ")");
        return status + " " + id + ": " + title + timerInfo;
    }
}
