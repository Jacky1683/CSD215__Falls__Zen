/** Represents a single to-do item with a description and status. */
public class Task {
    private final String description;
    private final boolean completed;

    /** Creates a task with a non-blank description and status flag. */
    public Task(String description, boolean completed) {
        if (description == null || description.trim().isEmpty()) {
            throw new IllegalArgumentException("Description cannot be blank.");
        }
        this.description = description.trim();
        this.completed = completed;
    }

    /** Returns the task description. */
    public String getDescription() {
        return description;
    }


    /** Returns true if the task is completed. */
    public boolean isCompleted() {
        return completed;
    }

    /** Returns a completed version of this task. */
    public Task complete() {
        if (completed) return this;
        return new Task(description, true);
    }

    /** Returns a user-friendly display string for the task. */
    @Override
    public String toString() {
        return (completed ? "[✓] " : "[ ] ") + description;
    }
}
