import java.io.IOException;
import java.util.List;
import java.util.Scanner;

/**
 * Command-line entrypoint for the Task Reminder MVP application.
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

        Scanner scanner = new Scanner(System.in);
        System.out.println("=== Task Reminder MVP ===");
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
        System.out.println("Commands: add <title> | list | done <id> | delete <id> | help | exit");
    }
}
