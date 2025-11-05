import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

/** Unit tests for the TodoList and TodoStorage classes. */
class TodoListTest {


    /** Tests adding tasks. */
    @Test
    void addAndList() {
        TodoList list = new TodoList();
        list.add("Finish Lab 1");
        list.add("Review JUnit");
        assertEquals(2, list.tasks().size());
        assertEquals("Finish Lab 1", list.tasks().get(0).getDescription());
        assertFalse(list.tasks().get(0).isCompleted());
    }

    /** Tests marking a task complete. */
    @Test
    void completeMarksDone() {
        TodoList list = new TodoList();
        list.add("A");
        list.add("B");
        list.complete(2);
        assertTrue(list.tasks().get(1).isCompleted());
        assertFalse(list.tasks().get(0).isCompleted());
    }

    /** Tests invalid index handling. */
    @Test
    void invalidIndexThrows() {
        TodoList list = new TodoList();
        list.add("Only one");
        assertThrows(IndexOutOfBoundsException.class, () -> list.complete(2));
    }

    /** Tests removing completed tasks. */
    @Test
    void removeCompletedOnlyRemovesCompleted() {
        TodoList list = new TodoList();
        list.add("A");
        list.add("B");
        list.complete(1);
        list.removeCompleted();
        assertEquals(1, list.tasks().size());
        assertEquals("B", list.tasks().get(0).getDescription());
    }

    /** Tests saving and loading tasks. */
    @Test
    void saveThenLoadRoundTrip(@TempDir Path tmp) {
        Path file = tmp.resolve("tasks.txt");
        TodoStorage storage = new TodoStorage(file);

        TodoList list = new TodoList();
        list.add("Finish Lab 1");
        list.add("Review JUnit testing");
        list.complete(2);
        list.saveTo(storage);

        TodoList list2 = new TodoList();
        list2.loadFrom(storage);

        assertEquals(2, list2.tasks().size());
        assertEquals("Finish Lab 1", list2.tasks().get(0).getDescription());
        assertFalse(list2.tasks().get(0).isCompleted());
        assertEquals("Review JUnit testing", list2.tasks().get(1).getDescription());
        assertTrue(list2.tasks().get(1).isCompleted());
    }

    /** Tests blank description validation. */
    @Test
    void blankDescription_throws() {
        assertThrows(IllegalArgumentException.class, () -> new Task("   ", false));
    }

    /** Tests completing a task twice safely. */
    @Test
    void completeTwice_isSafe() {
        TodoList list = new TodoList();
        list.add("A");
        list.complete(1);
        list.complete(1);
        assertTrue(list.tasks().get(0).isCompleted());
    }

    /** Tests that tabs/newlines are preserved via storage. */
    @Test
    void storage_preservesTabsAndNewlines(@TempDir Path tmp) {
        TodoStorage storage = new TodoStorage(tmp.resolve("tasks.txt"));
        TodoList list = new TodoList();
        list.add("Line1\nLine2\tTabbed");
        list.saveTo(storage);

        TodoList list2 = new TodoList();
        list2.loadFrom(storage);

        assertEquals(1, list2.tasks().size());
        assertEquals("Line1\nLine2\tTabbed", list2.tasks().get(0).getDescription());
    }
}
