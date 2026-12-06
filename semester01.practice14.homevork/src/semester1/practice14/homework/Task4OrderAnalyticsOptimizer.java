package semester1.practice14.homework;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

class Order {

    private final String orderId;
    private final String category;
    private final double amount;

    public Order(String orderId, String category, double amount) {
        this.orderId = orderId;
        this.category = category;
        this.amount = amount;
    }

    public String getOrderId() {
        return orderId;
    }

    public String getCategory() {
        return category;
    }

    public double getAmount() {
        return amount;
    }
}

class Payment {

    private final String orderId;
    private final double paidAmount;

    public Payment(String orderId, double paidAmount) {
        this.orderId = orderId;
        this.paidAmount = paidAmount;
    }

    public String getOrderId() {
        return orderId;
    }

    public double getPaidAmount() {
        return paidAmount;
    }
}

class ReconciliationResult {

    private final int matchedCount;
    private final int unpaidCount;
    private final int mismatchCount;
    private final long operationsCount;
    private final double elapsedMs;
    private final Map<String, Double> revenueByCategory;

    public ReconciliationResult(
            int matchedCount,
            int unpaidCount,
            int mismatchCount,
            long operationsCount,
            double elapsedMs,
            Map<String, Double> revenueByCategory) {

        this.matchedCount = matchedCount;
        this.unpaidCount = unpaidCount;
        this.mismatchCount = mismatchCount;
        this.operationsCount = operationsCount;
        this.elapsedMs = elapsedMs;
        this.revenueByCategory = revenueByCategory;
    }

    public int getMatchedCount() {
        return matchedCount;
    }

    public int getUnpaidCount() {
        return unpaidCount;
    }

    public int getMismatchCount() {
        return mismatchCount;
    }

    public long getOperationsCount() {
        return operationsCount;
    }

    public double getElapsedMs() {
        return elapsedMs;
    }

    public Map<String, Double> getRevenueByCategory() {
        return revenueByCategory;
    }
}

public class Task4OrderAnalyticsOptimizer {

    // Наївний алгоритм O(n^2)
    public static ReconciliationResult reconcileNaiveO2(
            List<Order> orders,
            List<Payment> payments) {

        long start = System.nanoTime();

        int matched = 0;
        int unpaid = 0;
        int mismatch = 0;

        long operations = 0;

        Map<String, Double> revenue = new HashMap<>();

        for (Order order : orders) {
            Payment foundPayment = null;

            for (Payment payment : payments) {
                operations++;

                if (payment.getOrderId().equals(order.getOrderId())) {
                    foundPayment = payment;
                    break;
                }
            }

            if (foundPayment == null) {
                unpaid++;
            } else if (Math.abs(
                    foundPayment.getPaidAmount() - order.getAmount()
            ) > 0.001) {

                mismatch++;

            } else {
                matched++;

                revenue.merge(
                        order.getCategory(),
                        order.getAmount(),
                        Double::sum
                );
            }
        }

        long end = System.nanoTime();

        double elapsedMs = (end - start) / 1_000_000.0;

        return new ReconciliationResult(
                matched,
                unpaid,
                mismatch,
                operations,
                elapsedMs,
                revenue
        );
    }

    // Оптимізований алгоритм O(n)
    public static ReconciliationResult reconcileFastON(
            List<Order> orders,
            List<Payment> payments) {

        long start = System.nanoTime();

        int matched = 0;
        int unpaid = 0;
        int mismatch = 0;

        long operations = 0;

        Map<String, Payment> paymentIndex =
                new HashMap<>(payments.size() * 2);

        // Створюємо індекс оплат
        for (Payment payment : payments) {
            paymentIndex.put(payment.getOrderId(), payment);
            operations++;
        }

        Map<String, Double> revenue = new HashMap<>();

        // Шукаємо оплату за orderId
        for (Order order : orders) {
            Payment payment = paymentIndex.get(order.getOrderId());

            operations++;

            if (payment == null) {
                unpaid++;
            } else if (Math.abs(
                    payment.getPaidAmount() - order.getAmount()
            ) > 0.001) {

                mismatch++;

            } else {
                matched++;

                revenue.merge(
                        order.getCategory(),
                        order.getAmount(),
                        Double::sum
                );
            }
        }

        long end = System.nanoTime();

        double elapsedMs = (end - start) / 1_000_000.0;

        return new ReconciliationResult(
                matched,
                unpaid,
                mismatch,
                operations,
                elapsedMs,
                revenue
        );
    }

    public static void main(String[] args) {
        System.out.println("===== ORDER ANALYTICS OPTIMIZER =====");

        List<Order> orders = new ArrayList<>();
        List<Payment> payments = new ArrayList<>();

        // Генерація 10 000 замовлень
        for (int i = 1; i <= 10000; i++) {

            String orderId = String.format("ORD-%05d", i);

            String category;
            double amount;

            if (i % 4 == 0) {
                category = "Books";
                amount = 100.0;
            } else if (i % 4 == 1) {
                category = "Electronics";
                amount = 150.0;
            } else if (i % 4 == 2) {
                category = "Gaming";
                amount = 200.0;
            } else {
                category = "Home";
                amount = 250.0;
            }

            Order order = new Order(orderId, category, amount);

            orders.add(order);

            // Кожне 100-те замовлення неоплачене
            if (i % 100 == 0) {
                continue;
            }

            double paidAmount = amount;

            // 50 оплат мають неправильну суму
            if (i % 200 == 55) {
                paidAmount = amount - 10.0;
            }

            payments.add(new Payment(orderId, paidAmount));
        }

        // Банківський реєстр у зворотному порядку
        Collections.reverse(payments);

        System.out.println("Замовлень: " + orders.size());
        System.out.println("Оплат: " + payments.size());

        // Перший спосіб
        System.out.println("\n[1. НАЇВНИЙ АЛГОРИТМ O(n^2)]");

        ReconciliationResult naive =
                reconcileNaiveO2(orders, payments);

        printResult(naive);

        // Другий спосіб
        System.out.println("\n[2. ОПТИМІЗОВАНИЙ АЛГОРИТМ O(n)]");

        ReconciliationResult fast =
                reconcileFastON(orders, payments);

        printResult(fast);

        // Порівняння
        System.out.println("\n[3. ПОРІВНЯННЯ]");

        System.out.println(
                "Однакові результати: "
                        + (naive.getMatchedCount() == fast.getMatchedCount()
                        && naive.getUnpaidCount() == fast.getUnpaidCount()
                        && naive.getMismatchCount() == fast.getMismatchCount())
        );

        System.out.println(
                "Кількість операцій O(n^2): "
                        + naive.getOperationsCount()
        );

        System.out.println(
                "Кількість операцій O(n): "
                        + fast.getOperationsCount()
        );

        System.out.printf(
                "Час O(n^2): %.2f мс%n",
                naive.getElapsedMs()
        );

        System.out.printf(
                "Час O(n): %.2f мс%n",
                fast.getElapsedMs()
        );

        // Підсумок категорій
        System.out.println("\n[4. ВИРУЧКА ЗА КАТЕГОРІЯМИ]");

        double totalRevenue = 0;

        for (Map.Entry<String, Double> entry
                : fast.getRevenueByCategory().entrySet()) {

            System.out.printf(
                    "%s: %.2f грн%n",
                    entry.getKey(),
                    entry.getValue()
            );

            totalRevenue += entry.getValue();
        }

        System.out.printf(
                "Загальна виручка: %.2f грн%n",
                totalRevenue
        );
    }

    public static void printResult(ReconciliationResult result) {
        System.out.println(
                "Підтверджено: " + result.getMatchedCount()
        );

        System.out.println(
                "Неоплачено: " + result.getUnpaidCount()
        );

        System.out.println(
                "Розбіжність суми: " + result.getMismatchCount()
        );

        System.out.println(
                "Кількість операцій: " + result.getOperationsCount()
        );

        System.out.printf(
                "Час виконання: %.2f мс%n",
                result.getElapsedMs()
        );
    }
}