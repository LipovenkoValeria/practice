package semester1.practice14.homework;

import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.TreeMap;

enum District {
    VINEWOOD,
    DOWNTOWN,
    DEL_PERRO,
    GROVE_STREET
}

abstract class Vehicle {

    private final String licensePlate;
    private final String model;
    private final double basePrice;
    private final int topSpeed;

    private int durability;
    private boolean wanted;

    public Vehicle(
            String licensePlate,
            String model,
            double basePrice,
            int topSpeed,
            int durability,
            boolean wanted) {

        this.licensePlate = licensePlate;
        this.model = model;
        this.basePrice = basePrice;
        this.topSpeed = topSpeed;
        this.durability = durability;
        this.wanted = wanted;
    }

    public String getLicensePlate() {
        return licensePlate;
    }

    public String getModel() {
        return model;
    }

    public double getBasePrice() {
        return basePrice;
    }

    public int getTopSpeed() {
        return topSpeed;
    }

    public int getDurability() {
        return durability;
    }

    public boolean isWanted() {
        return wanted;
    }

    public abstract String getVehicleClass();

    public abstract int getEffectiveTopSpeed();

    public abstract double calculateMarketValue();
}

class SportsCar extends Vehicle {

    private int turboBonus;

    public SportsCar(
            String licensePlate,
            String model,
            double basePrice,
            int topSpeed,
            int durability,
            boolean wanted,
            int turboBonus) {

        super(
                licensePlate,
                model,
                basePrice,
                topSpeed,
                durability,
                wanted
        );

        this.turboBonus = turboBonus;
    }

    public void installTurboUpgrade(int extraSpeed) {
        if (extraSpeed > 0) {
            turboBonus += extraSpeed;
        }
    }

    @Override
    public String getVehicleClass() {
        return "SportsCar";
    }

    @Override
    public int getEffectiveTopSpeed() {
        return getTopSpeed() + turboBonus;
    }

    @Override
    public double calculateMarketValue() {
        return getBasePrice() + turboBonus * 1500.0;
    }
}

class ArmoredVehicle extends Vehicle {

    private final int armorLevel;

    public ArmoredVehicle(
            String licensePlate,
            String model,
            double basePrice,
            int topSpeed,
            int durability,
            boolean wanted,
            int armorLevel) {

        super(
                licensePlate,
                model,
                basePrice,
                topSpeed,
                durability,
                wanted
        );

        this.armorLevel = armorLevel;
    }

    @Override
    public String getVehicleClass() {
        return "ArmoredVehicle";
    }

    @Override
    public int getEffectiveTopSpeed() {
        return getTopSpeed();
    }

    @Override
    public double calculateMarketValue() {
        return getBasePrice() + armorLevel * 45000.0;
    }
}

class LosSantosGarage<K, T extends Vehicle> {

    // Перша основна мапа
    private final LinkedHashMap<K, T> vehiclesByPlate =
            new LinkedHashMap<>();

    // Друга основна мапа
    private final EnumMap<District, ArrayList<K>> districtSafehouses =
            new EnumMap<>(District.class);

    public LosSantosGarage() {
        for (District district : District.values()) {
            districtSafehouses.put(
                    district,
                    new ArrayList<>()
            );
        }
    }

    public void parkVehicle(K plateKey, T vehicle, District district) {
        if (plateKey == null || vehicle == null || district == null) {
            throw new IllegalArgumentException(
                    "Параметри не можуть бути null"
            );
        }

        if (vehiclesByPlate.containsKey(plateKey)) {
            throw new IllegalArgumentException(
                    "Такий номер вже існує"
            );
        }

        vehiclesByPlate.put(plateKey, vehicle);

        districtSafehouses.get(district).add(plateKey);
    }

    public T findByPlate(K plateKey) {
        return vehiclesByPlate.get(plateKey);
    }

    public boolean upgradeSportsCarTurbo(K plateKey, int extraSpeed) {
        T vehicle = vehiclesByPlate.get(plateKey);

        if (vehicle instanceof SportsCar sc) {
            sc.installTurboUpgrade(extraSpeed);
            return true;
        }

        return false;
    }

    public TreeMap<Integer, String> getTopSpeedRanking() {

        TreeMap<Integer, String> ranking =
                new TreeMap<>(Collections.reverseOrder());

        for (T vehicle : vehiclesByPlate.values()) {

            ranking.put(
                    vehicle.getEffectiveTopSpeed(),
                    vehicle.getLicensePlate()
                            + " (" + vehicle.getModel() + ")"
            );
        }

        return ranking;
    }

    public int confiscateDestroyedOrWanted() {

        int removedCount = 0;

        Iterator<Map.Entry<K, T>> it =
                vehiclesByPlate.entrySet().iterator();

        while (it.hasNext()) {

            Map.Entry<K, T> entry = it.next();

            K plate = entry.getKey();
            T vehicle = entry.getValue();

            if (vehicle.getDurability() == 0 || vehicle.isWanted()) {

                // Знаходимо район автомобіля
                for (District district : District.values()) {

                    ArrayList<K> plates =
                            districtSafehouses.get(district);

                    if (plates.contains(plate)) {
                        plates.remove(plate);
                        break;
                    }
                }

                // Безпечне видалення через Iterator
                it.remove();

                removedCount++;
            }
        }

        return removedCount;
    }

    public double calculateTotalFleetValue() {

        double total = 0;

        for (T vehicle : vehiclesByPlate.values()) {
            total += vehicle.calculateMarketValue();
        }

        return total;
    }

    public Map<K, T> getVehiclesSnapshot() {
        return new LinkedHashMap<>(vehiclesByPlate);
    }

    public Map<District, ArrayList<K>> getDistrictSnapshot() {

        EnumMap<District, ArrayList<K>> copy =
                new EnumMap<>(District.class);

        for (District district : District.values()) {
            copy.put(
                    district,
                    new ArrayList<>(districtSafehouses.get(district))
            );
        }

        return copy;
    }
}

public class Task5GtaGarageAndHeistHub {

    public static void main(String[] args) {

        System.out.println("===== GTA: LOS SANTOS GARAGE =====");

        LosSantosGarage<String, Vehicle> hub =
                new LosSantosGarage<>();

        // Паркування п'яти автомобілів

        hub.parkVehicle(
                "LS-001",
                new SportsCar(
                        "LS-001",
                        "Pfister Comet SR",
                        1_145_000.0,
                        290,
                        95,
                        false,
                        15
                ),
                District.VINEWOOD
        );

        hub.parkVehicle(
                "LS-002",
                new ArmoredVehicle(
                        "LS-002",
                        "Karin Kuruma (Armored)",
                        698_000.0,
                        235,
                        100,
                        false,
                        4
                ),
                District.DOWNTOWN
        );

        hub.parkVehicle(
                "LS-003",
                new SportsCar(
                        "LS-003",
                        "Pegassi Zentorno",
                        725_000.0,
                        310,
                        0,
                        false,
                        20
                ),
                District.DEL_PERRO
        );

        hub.parkVehicle(
                "LS-004",
                new ArmoredVehicle(
                        "LS-004",
                        "HVY Insurgent Pick-Up",
                        1_795_000.0,
                        210,
                        88,
                        true,
                        5
                ),
                District.GROVE_STREET
        );

        hub.parkVehicle(
                "LS-005",
                new SportsCar(
                        "LS-005",
                        "Grotti Itali GTO",
                        1_965_000.0,
                        318,
                        100,
                        false,
                        10
                ),
                District.VINEWOOD
        );

        System.out.println("\n[1. ПОЧАТКОВИЙ ГАРАЖ]");

        for (Map.Entry<String, Vehicle> entry
                : hub.getVehiclesSnapshot().entrySet()) {

            Vehicle vehicle = entry.getValue();

            System.out.printf(
                    "%s | %-15s | %-25s | %d км/год | $%,.2f%n",
                    entry.getKey(),
                    vehicle.getVehicleClass(),
                    vehicle.getModel(),
                    vehicle.getEffectiveTopSpeed(),
                    vehicle.calculateMarketValue()
            );
        }

        // Пошук автомобіля
        System.out.println("\n[2. ПОШУК ТА ТЮНІНГ]");

        Vehicle found = hub.findByPlate("LS-001");

        System.out.println(
                "Знайдено: " + found.getLicensePlate()
                        + " | " + found.getModel()
                        + " | " + found.getEffectiveTopSpeed()
                        + " км/год"
        );

        // Турбо-тюнінг
        hub.upgradeSportsCarTurbo("LS-001", 35);

        Vehicle upgraded = hub.findByPlate("LS-001");

        System.out.println("Після тюнінгу:");

        System.out.println(
                "Швидкість: " + upgraded.getEffectiveTopSpeed()
                        + " км/год"
        );

        System.out.printf(
                "Вартість: $%,.2f%n",
                upgraded.calculateMarketValue()
        );

        // Рейтинг до конфіскації
        System.out.println("\n[3. РЕЙТИНГ ШВИДКОСТІ ДО ЗАЧИСТКИ]");

        int position = 1;

        for (Map.Entry<Integer, String> entry
                : hub.getTopSpeedRanking().entrySet()) {

            System.out.println(
                    "#" + position + " | "
                            + entry.getKey() + " км/год — "
                            + entry.getValue()
            );

            position++;
        }

        // Видалення розбитих та розшукуваних автомобілів
        System.out.println("\n[4. КОНФІСКАЦІЯ АВТО]");

        int removed = hub.confiscateDestroyedOrWanted();

        System.out.println("Видалено автомобілів: " + removed);

        // Фінальний гараж
        System.out.println("\n[5. ФІНАЛЬНИЙ ГАРАЖ]");

        for (Map.Entry<String, Vehicle> entry
                : hub.getVehiclesSnapshot().entrySet()) {

            Vehicle vehicle = entry.getValue();

            System.out.printf(
                    "%s | %-15s | %-25s | %d км/год | $%,.2f%n",
                    entry.getKey(),
                    vehicle.getVehicleClass(),
                    vehicle.getModel(),
                    vehicle.getEffectiveTopSpeed(),
                    vehicle.calculateMarketValue()
            );
        }

        // Облік районів
        System.out.println("\n[6. ОБЛІК АВТОМОБІЛІВ ЗА РАЙОНАМИ]");

        Map<District, ArrayList<String>> districts =
                hub.getDistrictSnapshot();

        for (District district : District.values()) {

            ArrayList<String> plates = districts.get(district);

            System.out.println(
                    district + " -> " + plates.size()
                            + " авто " + plates
            );
        }

        // Оновлений рейтинг
        System.out.println("\n[7. ФІНАЛЬНИЙ РЕЙТИНГ]");

        position = 1;

        for (Map.Entry<Integer, String> entry
                : hub.getTopSpeedRanking().entrySet()) {

            System.out.println(
                    "#" + position + " | "
                            + entry.getKey() + " км/год — "
                            + entry.getValue()
            );

            position++;
        }

        // Загальна вартість
        System.out.println("\n[8. ЗАГАЛЬНА ВАРТІСТЬ АВТОПАРКУ]");

        System.out.printf(
                "Загальна вартість: $%,.2f%n",
                hub.calculateTotalFleetValue()
        );
    }
}