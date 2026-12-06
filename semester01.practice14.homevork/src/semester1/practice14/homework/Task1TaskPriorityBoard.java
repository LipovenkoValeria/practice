package semester1.practice14.homework;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.Iterator;
import java.util.Map;

enum Priority {
    LOW, MEDIUM, HIGH, CRITICAL
}

public class Task1TaskPriorityBoard {

    public static int removeCompletedTasks(
            EnumMap<Priority, ArrayList<String>> board) {

        int removed = 0;

        for (Map.Entry<Priority, ArrayList<String>> entry
                : board.entrySet()) {

            Priority priority = entry.getKey();
            ArrayList<String> tasks = entry.getValue();

            Iterator<String> it = tasks.iterator();

            while (it.hasNext()) {
                String task = it.next();

                if (task.contains("[DONE]")) {
                    System.out.println(
                            "Видалено [" + priority + "]: " + task
                    );

                    it.remove();
                    removed++;
                }
            }
        }

        return removed;
    }

    public static void printBoard(
            EnumMap<Priority, ArrayList<String>> board) {

        int total = 0;

        for (Priority priority : Priority.values()) {
            ArrayList<String> tasks =
                    board.getOrDefault(priority, new ArrayList<>());

            System.out.println(
                    priority + " (" + tasks.size() + "): " + tasks
            );

            total += tasks.size();
        }

        System.out.println("Загальна кількість задач: " + total);
    }

    public static void main(String[] args) {
        System.out.println("===== ДОШКА ПРІОРИТЕТІВ ENUMMAP =====");

        EnumMap<Priority, ArrayList<String>> board =
                new EnumMap<>(Priority.class);

        // Ініціалізація списків для всіх пріоритетів
        for (Priority priority : Priority.values()) {
            board.put(priority, new ArrayList<>());
        }

        // LOW
        board.get(Priority.LOW).add("Оновити README проєкту");
        board.get(Priority.LOW).add("Очистити старі логи [DONE]");

        // MEDIUM
        board.get(Priority.MEDIUM).add("Додати unit-тести для сервісу");
        board.get(Priority.MEDIUM).add("Налаштувати GitHub Actions [DONE]");

        // HIGH
        board.get(Priority.HIGH).add("Оптимізувати SQL-запит");
        board.get(Priority.HIGH).add("Виправити баг авторизації [DONE]");

        // CRITICAL
        board.get(Priority.CRITICAL).add("Усунути витік пам'яті на проді");
        board.get(Priority.CRITICAL).add("Відновити резервну копію БД [DONE]");

        System.out.println("\n[1. ПОЧАТКОВА ДОШКА]");
        printBoard(board);

        System.out.println("\n[2. ПЕРЕВІРКА NULL-КЛЮЧА]");

        try {
            board.put(null, new ArrayList<>());
        } catch (NullPointerException e) {
            System.out.println(
                    "EnumMap не дозволяє null-ключі!"
            );
        }

        System.out.println("\n[3. ОЧИЩЕННЯ ВИКОНАНИХ ЗАДАЧ]");

        int removed = removeCompletedTasks(board);

        System.out.println("Всього видалено: " + removed);

        System.out.println("\n[4. ОНОВЛЕНА ДОШКА]");
        printBoard(board);
    }
}