
package semester1.practice13.homework;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;

class Product {
    private String sku;
    private String name;
    private double price;

    public Product(String sku, String name, double price) {
        if (price <= 0) {
            throw new IllegalArgumentException("Ціна має бути більшою за 0");
        }

        this.sku = sku;
        this.name = name;
        this.price = price;
    }

    public String getSku() {
        return sku;
    }

    public String getName() {
        return name;
    }

    public double getPrice() {
        return price;
    }

    @Override
    public String toString() {
        return name + " (" + sku + ")";
    }
}

class Warehouse {
    private HashMap<String, Product> catalog = new HashMap<>();
    private HashMap<String, Integer> stock = new HashMap<>();

    public boolean addProduct(Product p, int initialQty) {
        if (p == null || initialQty < 0
                || catalog.containsKey(p.getSku())) {
            return false;
        }

        catalog.put(p.getSku(), p);
        stock.put(p.getSku(), initialQty);

        return true;
    }

    public boolean restock(String sku, int amount) {
        if (!catalog.containsKey(sku) || amount <= 0) {
            return false;
        }

        int currentQty = stock.getOrDefault(sku, 0);
        stock.put(sku, currentQty + amount);

        return true;
    }

    public boolean sell(String sku, int qty) {
        int currentQty = stock.getOrDefault(sku, 0);

        if (qty <= 0 || currentQty < qty) {
            return false;
        }

        stock.put(sku, currentQty - qty);

        return true;
    }

    public int removeOutOfStock() {
        Iterator<Map.Entry<String, Integer>> it =
                stock.entrySet().iterator();

        int removed = 0;

        while (it.hasNext()) {
            Map.Entry<String, Integer> entry = it.next();

            if (entry.getValue() == 0) {
                catalog.remove(entry.getKey());
                it.remove();
                removed++;
            }
        }

        return removed;
    }

    public double getTotalInventoryValue() {
        double total = 0;

        for (Map.Entry<String, Integer> entry : stock.entrySet()) {
            Product product = catalog.get(entry.getKey());
            int qty = entry.getValue();

            total += product.getPrice() * qty;
        }

        return total;
    }

    public HashMap<String, Integer> getStockCopy() {
        return new HashMap<>(stock);
    }

    public void printStock() {
        for (Map.Entry<String, Integer> entry : stock.entrySet()) {
            Product product = catalog.get(entry.getKey());

            System.out.println("  " + entry.getKey() + " (" +
                    product.getName() + "): " + entry.getValue() +
                    " шт. x " + product.getPrice() + " = " +
                    product.getPrice() * entry.getValue() + " грн");
        }
    }

    public int getStockQuantity(String sku) {
        return stock.getOrDefault(sku, 0);
    }

    public int getProductCount() {
        return catalog.size();
    }
}

public class Task2WarehouseInventory {
    public static void main(String[] args) {
        Warehouse warehouse = new Warehouse();

        warehouse.addProduct(
                new Product("SKU-1", "Ноутбук Lenovo", 28000.0), 3);

        warehouse.addProduct(
                new Product("SKU-2", "Мишка Logitech", 1200.0), 5);

        warehouse.addProduct(
                new Product("SKU-3", "Клавіатура Keychron", 3500.0), 2);

        warehouse.addProduct(
                new Product("SKU-4", "Кабель USB-C", 250.0), 4);

        System.out.println("================ СКЛАД ТОВАРІВ ================");
        System.out.println("Початкова вартість складу: " +
                warehouse.getTotalInventoryValue() + " грн");

        System.out.println("\n--- Операції руху товарів ---");

        warehouse.restock("SKU-2", 3);
        System.out.println("Поповнення SKU-2 (+3 шт.) -> залишок: " +
                warehouse.getStockQuantity("SKU-2"));

        warehouse.sell("SKU-1", 1);
        System.out.println("Продаж SKU-1 (-1 шт.) -> залишок: " +
                warehouse.getStockQuantity("SKU-1"));

        warehouse.sell("SKU-3", 2);
        System.out.println("Продаж SKU-3 (-2 шт.) -> залишок: " +
                warehouse.getStockQuantity("SKU-3"));

        if (!warehouse.sell("SKU-4", 10)) {
            System.out.println("Відхилено продаж SKU-4 (10 шт.) — " +
                    "недостатньо товару!");
        }

        warehouse.sell("SKU-4", 4);
        System.out.println("Продаж SKU-4 (-4 шт.) -> залишок: " +
                warehouse.getStockQuantity("SKU-4"));

        System.out.println("\n--- Очищення нульових залишків ---");

        int removed = warehouse.removeOutOfStock();

        System.out.println("Видалено позицій: " + removed);
        System.out.println("Активних позицій залишилось: " +
                warehouse.getProductCount());

        warehouse.printStock();

        System.out.println("Підсумкова вартість складу: " +
                warehouse.getTotalInventoryValue() + " грн");

        System.out.println("================================================");
    }
}
