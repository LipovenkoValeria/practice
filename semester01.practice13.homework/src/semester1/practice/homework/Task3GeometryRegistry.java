
package semester1.practice13.homework;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;

abstract class Shape {
    private String id;
    private String color;

    public Shape(String id, String color) {
        this.id = id;
        this.color = color;
    }

    public String getId() {
        return id;
    }

    public String getColor() {
        return color;
    }

    public abstract String getType();

    public abstract double getArea();
}

class Circle extends Shape {
    private double radius;

    public Circle(String id, String color, double radius) {
        super(id, color);

        if (radius <= 0) {
            throw new IllegalArgumentException("Радіус має бути більшим за 0");
        }

        this.radius = radius;
    }

    @Override
    public String getType() {
        return "Коло";
    }

    @Override
    public double getArea() {
        return Math.PI * radius * radius;
    }
}

class Rectangle extends Shape {
    private double width;
    private double height;

    public Rectangle(String id, String color, double width, double height) {
        super(id, color);

        if (width <= 0 || height <= 0) {
            throw new IllegalArgumentException(
                    "Сторони мають бути більшими за 0");
        }

        this.width = width;
        this.height = height;
    }

    @Override
    public String getType() {
        return "Прямокутник";
    }

    @Override
    public double getArea() {
        return width * height;
    }
}

class ShapeRegistry {
    private HashMap<String, Shape> shapesById = new HashMap<>();

    public boolean addShape(Shape s) {
        if (s == null || shapesById.containsKey(s.getId())) {
            return false;
        }

        shapesById.put(s.getId(), s);
        return true;
    }

    public Shape findById(String id) {
        return shapesById.get(id);
    }

    public int removeSmallShapes(double minArea) {
        Iterator<Map.Entry<String, Shape>> it =
                shapesById.entrySet().iterator();

        int removed = 0;

        while (it.hasNext()) {
            Map.Entry<String, Shape> entry = it.next();

            if (entry.getValue().getArea() < minArea) {
                it.remove();
                removed++;
            }
        }

        return removed;
    }

    public double getTotalArea() {
        double total = 0;

        for (Shape shape : shapesById.values()) {
            total += shape.getArea();
        }

        return total;
    }

    public HashMap<String, Double> getAreaByType() {
        HashMap<String, Double> result = new HashMap<>();

        for (Shape shape : shapesById.values()) {
            String type = shape.getType();
            double area = shape.getArea();

            result.put(type, result.getOrDefault(type, 0.0) + area);
        }

        return result;
    }

    public HashMap<String, Integer> countByColor() {
        HashMap<String, Integer> result = new HashMap<>();

        for (Shape shape : shapesById.values()) {
            String color = shape.getColor();

            result.put(color, result.getOrDefault(color, 0) + 1);
        }

        return result;
    }

    public HashMap<String, Shape> getShapesCopy() {
        return new HashMap<>(shapesById);
    }

    public int getSize() {
        return shapesById.size();
    }
}

public class Task3GeometryRegistry {
    public static void main(String[] args) {
        ShapeRegistry registry = new ShapeRegistry();

        registry.addShape(new Circle("C-1", "Синій", 3.0));
        registry.addShape(new Circle("C-2", "Червоний", 1.5));

        registry.addShape(new Rectangle("R-1", "Синій", 5.0, 4.0));
        registry.addShape(new Rectangle("R-2", "Зелений", 2.0, 3.0));
        registry.addShape(new Rectangle("R-3", "Червоний", 6.0, 3.0));

        System.out.println("=============== РЕЄСТР ГЕОМЕТРИЧНИХ ФІГУР ===============");

        if (!registry.addShape(
                new Circle("C-1", "Жовтий", 10.0))) {
            System.out.println("Відхилено дублікат ID: C-1");
        }

        System.out.println("До очищення: " + registry.getSize() +
                " фігур");

        System.out.println("Загальна площа: " +
                Math.round(registry.getTotalArea() * 100.0) / 100.0);

        Shape found = registry.findById("R-1");

        if (found != null) {
            System.out.println("Пошук за ID R-1: " +
                    found.getType() + " [" + found.getColor() +
                    ", площа = " +
                    Math.round(found.getArea() * 100.0) / 100.0 + "]");
        }

        System.out.println("\n--- Очищення малих фігур ---");

        int removed = registry.removeSmallShapes(10.0);

        System.out.println("Видалено фігур: " + removed);
        System.out.println("Залишилось фігур: " + registry.getSize());

        System.out.println("Загальна площа: " +
                Math.round(registry.getTotalArea() * 100.0) / 100.0);

        System.out.println("\n--- Зведена аналітика ---");

        HashMap<String, Double> areaByType = registry.getAreaByType();
        HashMap<String, Integer> countByColor = registry.countByColor();

        System.out.println("Площа за типом: " + areaByType);
        System.out.println("Кількість за кольором: " + countByColor);

        System.out.println("==========================================================");
    }
}
