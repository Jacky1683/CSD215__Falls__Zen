import java.nio.file.Path;
import java.util.List;
import java.util.Scanner;

/** Entry point for the console-based To-Do application. */
public class Main {
    private static final String SEPARATOR = "-----------------------------------";

    /** Starts the interactive console loop for the app. */
    public static void main(String[] args) {
        Path path = Path.of("data", "tasks.txt");
        TodoStorage storage = new TodoStorage(path);

        TodoList list = new TodoList();
        list.loadFrom(storage);

        System.out.println("Welcome to the Java ToDo List App");
        System.out.println(SEPARATOR);

        Scanner sc = new Scanner(System.in);
        boolean running = true;

        while (running) {
            printTasks(list.tasks());
            System.out.println();
            System.out.println("What would you like to do?");
            System.out.println("a - add task");
            System.out.println("c - complete task");
            System.out.println("r - remove completed tasks");
            System.out.println("q - quit");
            System.out.print("> ");

            String choice = sc.nextLine().trim().toLowerCase();

            if (choice.equals("a")) {
                System.out.println();
                System.out.println("Enter task description");
                System.out.print("> ");
                String desc = sc.nextLine().trim();
                if (desc.isEmpty()) {
                    System.out.println("Description cannot be blank.");
                } else {
                    list.add(desc);
                    list.saveTo(storage); // creates data/ and tasks.txt on first save
                    System.out.println("Task added!");
                }
            } else if (choice.equals("c")) {
                if (list.isEmpty()) {
                    System.out.println("No tasks to complete.");
                } else {
                    System.out.println();
                    System.out.println("Enter the number of the task to complete");
                    System.out.print("> ");
                    String s = sc.nextLine().trim();
                    Integer idx = tryParseInt(s);
                    if (idx == null) {
                        System.out.println("Please enter a valid number.");
                    } else {
                        try {
                            list.complete(idx);
                            list.saveTo(storage);
                            System.out.println("Task completed!");
                        } catch (IndexOutOfBoundsException e) {
                            System.out.println("No task at that number.");
                        }
                    }
                }
            } else if (choice.equals("r")) {
                list.removeCompleted();
                list.saveTo(storage);
                System.out.println();
                System.out.println("Completed tasks removed!");
            } else if (choice.equals("q")) {
                System.out.println();
                System.out.println("Good bye!");
                running = false;
            } else {
                System.out.println("Please choose a, c, r, or q.");
            }

            System.out.println();
        }

        sc.close();
    }

    /** Prints the current tasks in a numbered list. */
    private static void printTasks(List<Task> tasks) {
        System.out.println("Your tasks:");
        if (tasks.isEmpty()) {
            System.out.println("(No tasks yet. Add one with 'a'.)");
            return;
        }
        for (int i = 0; i < tasks.size(); i++) {
            System.out.println((i + 1) + ". " + tasks.get(i));
        }
    }

    /** Safely parses an int or returns null if invalid. */
    private static Integer tryParseInt(String s) {
        try {
            return Integer.parseInt(s);
        } catch (NumberFormatException ex) {
            return null;
        }
    }
}

