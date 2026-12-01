# Task Reminder — Active Nudge CLI Application

A Java command-line task manager built for **CS 19300 (Final Project)** that actively nudges users to start unstarted tasks and checks in on progress once a task is underway.

## Problem & Solution
Standard to-do lists make it easy to add tasks and forget about them. **Task Reminder** solves this by pairing persistent task management with a background nudge scheduler:
- **Active Start Nudges:** Unstarted tasks trigger periodic reminders (default every **15 minutes**, customizable per task) until you mark them as started.
- **60-Minute Progress Check-In:** Once a task is started (`[~]`), active start nudges pause and a **60-minute** completion check-in reminds you to wrap up or mark it done.
- **Local Persistence:** Tasks, completion states, start status, and nudge timestamps automatically save to `tasks.txt` across sessions.

## Tech Stack
- **Language:** Java (JDK 17+)
- **Concurrency & Time:** `java.util.concurrent.ScheduledExecutorService`, `java.time.LocalDateTime`
- **Storage:** Local pipe-delimited file persistence (`java.nio.file`)

## How to Build & Run

1. **Clone the repository:**
   ```bash
   git clone [https://github.com/rahulramnath-code/task-reminder.git](https://github.com/rahulramnath-code/task-reminder.git)
   cd task-reminder
   ```

2. **Compile the source files:**
   ```bash
   javac src/*.java
   ```

3. **Run the application:**
   ```bash
   java -cp src Main
   ```

## Available Commands

| Command | Description | Example |
| :--- | :--- | :--- |
| `add <title>` | Add a new task with a default 15-minute start nudge | `add Study for MA 351` |
| `list` | Display all tasks with status (`[ ]`, `[~]`, `[x]`) and timer info | `list` |
| `start <id>` | Mark a task as started (`[~]`) and switch to a 60-minute check-in | `start 1` |
| `nudge <id> <mins>` | Customize the start-nudge interval (in minutes) for a task | `nudge 1 10` |
| `done <id>` | Mark a task as completed (`[x]`) | `done 1` |
| `delete <id>` | Permanently remove a task | `delete 1` |
| `help` | Show the list of available commands | `help` |
| `exit` | Shut down the background scheduler and exit | `exit` |

## Project Structure
- `src/Task.java` — Domain model storing task ID, title, completion state, started flag, nudge interval, and last-nudged timestamp.
- `src/TaskManager.java` — Thread-safe CRUD operations and due-reminder evaluation (`collectDueAlerts`).
- `src/TaskStorage.java` — Pipe-delimited disk persistence (`tasks.txt`) with backwards-compatible loading.
- `src/Main.java` — Interactive CLI loop and daemon `ScheduledExecutorService` background reminder thread.
