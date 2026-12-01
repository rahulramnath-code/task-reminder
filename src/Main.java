import java.io.IOException;
import java.util.List;
import java.util.Scanner;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

/**
 * Command-line entrypoint for the Task Reminder application with active nudge timers.
 */
public class Main {
    private static final String DATA_FILE = "tasks.txt";

    public static void main(String[] args) {
        TaskManager manager = new TaskManager();
        TaskStorage storage = new TaskStorage(DATA_FILE);

        try {
            manager.loadTasks(storage.load());
        } catch (IOException e) {
            System.out.println("Warning: Could not load saved tasks (" + e.getMessage() + ")");
        }

        ScheduledExecutorService scheduler = Executors.newSingleThreadScheduledExecutor(r -> {
            Thread t = new Thread(r, "nudge-scheduler");
            t.setDaemon(true);
            return t;
        });

        scheduler.scheduleAtFixedRate(() -> {
            List<String> alerts = manager.collectDueAlerts();
            if (!alerts.isEmpty()) {
                System.out.println();
                for (String alert : alerts) {
                    System.out.println(alert);
                }
                saveQuietly(storage, manager);
                System.out.print("> ");
            }
        }, 15, 15, TimeUnit.SECONDS);

        Scanner scanner = new Scanner(System.in);
        System.out.println("=== Task Reminder (Active Nudge Edition) ===");
        printHelp();

        while (true) {
            System.out.print("\n> ");
            if (!scanner.hasNextLine()) {
                break;
            }
            String input = scanner.nextLine().trim();
            if (input.isEmpty()) {
                continue;
            }

            String[] parts = input.split("\\s+", 2);
            String command = parts[0].toLowerCase();
            String argument = parts.length > 1 ? parts[1].trim() : "";

            switch (command) {
                case "add":
                    if (argument.isEmpty()) {
                        System.out.println("Usage: add <task title>");
                    } else {
                        Task created = manager.addTask(argument);
                        saveQuietly(storage, manager);
                        System.out.println("Added: " + created);
                    }
                    break;
                case "list":
                    List<Task> all = manager.getAllTasks();
                    if (all.isEmpty()) {
                        System.out.println("No tasks yet. Use 'add <title>' to create one.");
                    } else {
                        for (Task t : all) {
                            System.out.println("  " + t);
                        }
                    }
                    break;
                case "start":
                    if (argument.isEmpty()) {
                        System.out.println("Usage: start <task id>");
                    } else if (manager.startTask(argument)) {
                        saveQuietly(storage, manager);
                        System.out.println("Started task " + argument + ". Active nudges paused; 60m completion check-in scheduled.");
                    } else {
                        System.out.println("Unable to start task (not found or already completed): " + argument);
                    }
                    break;
                case "nudge":
                    String[] nudgeArgs = argument.split("\\s+");
                    if (nudgeArgs.length != 2) {
                        System.out.println("Usage: nudge <task id> <minutes>");
                    } else {
                        try {
                            int mins = Integer.parseInt(nudgeArgs[1]);
                            if (manager.updateNudgeInterval(nudgeArgs[0], mins)) {
                                saveQuietly(storage, manager);
                                System.out.println("Updated nudge interval for task " + nudgeArgs[0] + " to " + mins + " minute(s).");
                            } else {
                                System.out.println("Invalid task ID or interval.");
                            }
                        } catch (NumberFormatException e) {
                            System.out.println("Minutes must be a positive integer.");
                        }
                    }
                    break;
                case "done":
                    if (argument.isEmpty()) {
                        System.out.println("Usage: done <task id>");
                    } else if (manager.completeTask(argument)) {
                        saveQuietly(storage, manager);
                        System.out.println("Marked task " + argument + " as complete.");
                    } else {
                        System.out.println("Task ID not found: " + argument);
                    }
                    break;
                case "delete":
                    if (argument.isEmpty()) {
                        System.out.println("Usage: delete <task id>");
                    } else if (manager.deleteTask(argument)) {
                        saveQuietly(storage, manager);
                        System.out.println("Deleted task " + argument + ".");
                    } else {
                        System.out.println("Task ID not found: " + argument);
                    }
                    break;
                case "help":
                    printHelp();
                    break;
                case "exit":
                case "quit":
                    scheduler.shutdownNow();
                    System.out.println("Goodbye!");
                    return;
                default:
                    System.out.println("Unknown command. Type 'help' for available commands.");
            }
        }
    }

    private static void saveQuietly(TaskStorage storage, TaskManager manager) {
        try {
            storage.save(manager.getAllTasks());
        } catch (IOException e) {
            System.out.println("Warning: Failed to save tasks (" + e.getMessage() + ")");
        }
    }

    private static void printHelp() {
        System.out.println("Commands: add <title> | list | start <id> | nudge <id> <mins> | done <id> | delete <id> | help | exit");
    }
}
