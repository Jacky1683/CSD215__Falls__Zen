import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Stores and manages a list of tasks in memory. */
public class TodoList {
    private final List<Task> tasks = new ArrayList<>();

    /** Returns an unmodifiable list of current tasks. */
    public List<Task> tasks() {
        return Collections.unmodifiableList(tasks);
    }

    /** Adds a new task with the given description. */
    public void add(String description) {
        tasks.add(new Task(description, false));
    }


    /** Marks the task at the given 1-based index complete. */
    public void complete(int oneBasedIndex) {
        int i = oneBasedIndex - 1;
        if (i < 0 || i >= tasks.size()) {
            throw new IndexOutOfBoundsException("No task at index " + oneBasedIndex);
        }
        Task t = tasks.get(i);
        tasks.set(i, t.complete());
    }

    /** Removes all completed tasks from the list. */
    public void removeCompleted() {
        for (int i = tasks.size() - 1; i >= 0; i--) { // reverse to avoid index shift
            if (tasks.get(i).isCompleted()) {
                tasks.remove(i);
            }
        }
    }

    /** Loads tasks from the given storage. */
    public void loadFrom(TodoStorage storage) {
        tasks.clear();
        tasks.addAll(storage.load());
    }

    /** Saves tasks to the given storage. */
    public void saveTo(TodoStorage storage) {
        storage.save(tasks);
    }

    /** Returns true if there are no tasks. */
    public boolean isEmpty() {
        return tasks.isEmpty();
    }
}
