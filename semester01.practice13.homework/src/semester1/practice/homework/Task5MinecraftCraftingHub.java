
package semester1.practice13.homework;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;

abstract class GameItem {
    private String id;
    private String name;
    private double unitWeight;

    public GameItem(String id, String name, double unitWeight) {
        if (unitWeight <= 0) {
            throw new IllegalArgumentException(
                    "Вага має бути більшою за 0");
        }

        this.id = id;
        this.name = name;
        this.unitWeight = unitWeight;
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public double getUnitWeight() {
        return unitWeight;
    }

    public abstract String getCategory();
}

class ResourceItem extends GameItem {
    public ResourceItem(String id, String name, double unitWeight) {
        super(id, name, unitWeight);
    }

    @Override
    public String getCategory() {
        return "Ресурс";
    }
}

class CraftedItem extends GameItem {
    private int power;

    public CraftedItem(String id, String name,
                       double unitWeight, int power) {
        super(id, name, unitWeight);
        this.power = power;
    }

    public int getPower() {
        return power;
    }

    @Override
    public String getCategory() {
        return "Спорядження";
    }
}

class Recipe {
    private String recipeId;
    private CraftedItem result;
    private HashMap<String, Integer> ingredients = new HashMap<>();

    public Recipe(String recipeId, CraftedItem result) {
        this.recipeId = recipeId;
        this.result = result;
    }

    public String getRecipeId() {
        return recipeId;
    }

    public CraftedItem getResult() {
        return result;
    }

    public void addIngredient(String itemId, int qty) {
        if (itemId != null && !itemId.isEmpty() && qty > 0) {
            ingredients.put(itemId, qty);
        }
    }

    public HashMap<String, Integer> getIngredientsCopy() {
        return new HashMap<>(ingredients);
    }
}

class PlayerInventory {
    private HashMap<String, GameItem> catalog = new HashMap<>();
    private HashMap<String, Integer> quantities = new HashMap<>();
    private HashMap<String, Recipe> recipes = new HashMap<>();

    public void addItem(GameItem item, int count) {
        if (item == null || count <= 0) {
            return;
        }

        catalog.put(item.getId(), item);

        int currentQty = quantities.getOrDefault(item.getId(), 0);

        quantities.put(item.getId(), currentQty + count);
    }

    public void registerRecipe(Recipe recipe) {
        if (recipe != null) {
            recipes.put(recipe.getRecipeId(), recipe);
        }
    }

    public boolean canCraft(String recipeId) {
        Recipe recipe = recipes.get(recipeId);

        if (recipe == null) {
            return false;
        }

        HashMap<String, Integer> ingredients =
                recipe.getIngredientsCopy();

        for (Map.Entry<String, Integer> entry : ingredients.entrySet()) {
            String itemId = entry.getKey();
            int needed = entry.getValue();

            if (quantities.getOrDefault(itemId, 0) < needed) {
                return false;
            }
        }

        return true;
    }

    public boolean craft(String recipeId) {
        if (!canCraft(recipeId)) {
            return false;
        }

        Recipe recipe = recipes.get(recipeId);

        HashMap<String, Integer> ingredients =
                recipe.getIngredientsCopy();

        for (Map.Entry<String, Integer> entry : ingredients.entrySet()) {
            String itemId = entry.getKey();
            int needed = entry.getValue();

            int currentQty = quantities.getOrDefault(itemId, 0);

            quantities.put(itemId, currentQty - needed);
        }

        addItem(recipe.getResult(), 1);

        return true;
    }

    public int cleanEmptySlots() {
        Iterator<Map.Entry<String, Integer>> it =
                quantities.entrySet().iterator();

        int removed = 0;

        while (it.hasNext()) {
            Map.Entry<String, Integer> entry = it.next();

            if (entry.getValue() <= 0) {
                it.remove();
                removed++;
            }
        }

        return removed;
    }

    public HashMap<String, Double> getWeightByCategory() {
        HashMap<String, Double> result = new HashMap<>();

        for (Map.Entry<String, Integer> entry : quantities.entrySet()) {
            String itemId = entry.getKey();
            int qty = entry.getValue();

            GameItem item = catalog.get(itemId);

            String category = item.getCategory();
            double weight = item.getUnitWeight() * qty;

            result.put(category,
                    result.getOrDefault(category, 0.0) + weight);
        }

        return result;
    }

    public void printInventory() {
        for (Map.Entry<String, Integer> entry : quantities.entrySet()) {
            GameItem item = catalog.get(entry.getKey());
            int qty = entry.getValue();

            System.out.println("  [" + item.getCategory() + "] " +
                    item.getName() + ": " + qty +
                    " шт. (" +
                    Math.round(item.getUnitWeight() * qty * 100.0) / 100.0 +
                    " кг)");
        }
    }

    public int getQuantity(String itemId) {
        return quantities.getOrDefault(itemId, 0);
    }

    public double getTotalWeight() {
        double total = 0;

        for (double weight : getWeightByCategory().values()) {
            total += weight;
        }

        return total;
    }
}

public class Task5MinecraftCraftingHub {
    public static void main(String[] args) {
        PlayerInventory inventory = new PlayerInventory();

        System.out.println("================ MINECRAFT: ІНВЕНТАР ТА КРАФТ ================");

        // Додаємо початкові ресурси
        inventory.addItem(
                new ResourceItem("WOOD", "Деревина", 0.5), 4);

        inventory.addItem(
                new ResourceItem("IRON", "Залізний злиток", 1.2), 3);

        inventory.addItem(
                new ResourceItem("COAL", "Вугілля", 0.3), 2);

        // Створюємо рецепт залізного меча
        Recipe swordRecipe = new Recipe(
                "R-SWORD",
                new CraftedItem("SWORD", "Залізний меч", 2.0, 45));

        swordRecipe.addIngredient("IRON", 2);
        swordRecipe.addIngredient("WOOD", 1);

        // Створюємо рецепт смолоскипа
        Recipe torchRecipe = new Recipe(
                "R-TORCH",
                new CraftedItem("TORCH", "Смолоскип", 0.4, 10));

        torchRecipe.addIngredient("COAL", 2);
        torchRecipe.addIngredient("WOOD", 1);

        inventory.registerRecipe(swordRecipe);
        inventory.registerRecipe(torchRecipe);

        System.out.println("\n--- 1. Крафт предметів ---");

        if (inventory.craft("R-SWORD")) {
            System.out.println("Скрафчено: Залізний меч [Сила: 45]");
        }

        if (!inventory.craft("R-SWORD")) {
            System.out.println("Неможливо скрафтити другий меч: " +
                    "не вистачає заліза.");
            System.out.println("IRON залишилось: " +
                    inventory.getQuantity("IRON") +
                    ", потрібно: 2");
        }

        if (inventory.craft("R-TORCH")) {
            System.out.println("Скрафчено: Смолоскип [Сила: 10]");
        }

        System.out.println("\n--- 2. Очищення порожніх слотів ---");

        int removed = inventory.cleanEmptySlots();

        System.out.println("Очищено порожніх слотів: " + removed);

        System.out.println("\n--- 3. Стан інвентаря ---");

        inventory.printInventory();

        System.out.println("\n--- 4. Вага за категоріями ---");

        HashMap<String, Double> weights =
                inventory.getWeightByCategory();

        for (Map.Entry<String, Double> entry : weights.entrySet()) {
            System.out.println(entry.getKey() + ": " +
                    Math.round(entry.getValue() * 100.0) / 100.0 +
                    " кг");
        }

        System.out.println("Загальна вага рюкзака: " +
                Math.round(inventory.getTotalWeight() * 100.0) / 100.0 +
                " кг");

        System.out.println("================================================================");
    }
}
