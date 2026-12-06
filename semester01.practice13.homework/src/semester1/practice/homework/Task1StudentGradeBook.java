
package semester1.practice13.homework;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;

class StudentGradeBook {
    private String studentName;
    private HashMap<String, Integer> grades = new HashMap<>();

    public StudentGradeBook(String studentName) {
        this.studentName = studentName;
    }

    public boolean setGrade(String subject, int score) {
        if (subject != null && !subject.isEmpty()
                && score >= 0 && score <= 100) {
            grades.put(subject, score);
            return true;
        }

        return false;
    }

    public int getGrade(String subject) {
        return grades.getOrDefault(subject, 0);
    }

    public double getAverageGrade() {
        if (grades.isEmpty()) {
            return 0.0;
        }

        int sum = 0;

        for (int grade : grades.values()) {
            sum += grade;
        }

        return (double) sum / grades.size();
    }

    public String getBestSubject() {
        if (grades.isEmpty()) {
            return "Немає";
        }

        String bestSubject = "Немає";
        int bestGrade = -1;

        for (Map.Entry<String, Integer> entry : grades.entrySet()) {
            if (entry.getValue() > bestGrade) {
                bestGrade = entry.getValue();
                bestSubject = entry.getKey();
            }
        }

        return bestSubject;
    }

    public int removeFailingSubjects(int minPassScore) {
        Iterator<Map.Entry<String, Integer>> it =
                grades.entrySet().iterator();

        int removed = 0;

        while (it.hasNext()) {
            Map.Entry<String, Integer> entry = it.next();

            if (entry.getValue() < minPassScore) {
                it.remove();
                removed++;
            }
        }

        return removed;
    }

    public HashMap<String, Integer> getGradesCopy() {
        return new HashMap<>(grades);
    }

    public String getStudentName() {
        return studentName;
    }

    public int getGradesCount() {
        return grades.size();
    }
}

public class Task1StudentGradeBook {
    public static void main(String[] args) {
        StudentGradeBook book =
                new StudentGradeBook("Олександр Коваленко");

        System.out.println("=============== ЕЛЕКТРОННИЙ ЖУРНАЛ СТУДЕНТА ===============");
        System.out.println("Студент: " + book.getStudentName());

        book.setGrade("Java", 95);
        book.setGrade("Алгоритми", 82);
        book.setGrade("Вища математика", 54);
        book.setGrade("Бази даних", 89);
        book.setGrade("Фізика", 48);

        if (!book.setGrade("Java", 120)) {
            System.out.println("Відхилено некоректну оцінку: Java -> 120");
        }

        System.out.println("\n--- Стан до відсіву ---");
        System.out.println("Кількість предметів: " + book.getGradesCount());
        System.out.println("Середній бал: " +
                Math.round(book.getAverageGrade() * 100.0) / 100.0);
        System.out.println("Найкращий предмет: " +
                book.getBestSubject() + " (" +
                book.getGrade(book.getBestSubject()) + ")");
        System.out.println("Оцінка з Англійської: " +
                book.getGrade("Англійська"));

        System.out.println("\n--- Очищення нескладених предметів ---");

        int removed = book.removeFailingSubjects(60);

        System.out.println("Видалено предметів: " + removed);
        System.out.println("Залишилось предметів: " + book.getGradesCount());
        System.out.println("Новий середній бал: " +
                Math.round(book.getAverageGrade() * 100.0) / 100.0);

        System.out.println("\n--- Перевірка захисної копії ---");

        HashMap<String, Integer> copy = book.getGradesCopy();
        copy.clear();

        System.out.println("Розмір copy після clear(): " + copy.size());
        System.out.println("Розмір у журналі: " + book.getGradesCount());

        System.out.println("===========================================================");
    }
}
