import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.Map;
import menu.Meal;
import menu.MenuManager;
import stock.Ingredient;
import stock.Stocker;

// 管理營業狀態與訂單，並使用原有的菜單和庫存類別。
class Shop {
    static final int MAX_PORTIONS = 99;

    private final Stocker stockManager;
    private final ArrayList<Ingredient> registeredIngredients = new ArrayList<>();
    // 記下每項食材登記時的份數，之後扣庫存或備料時仍保留這個值。
    private final Map<String, Integer> defaultQuantities = new LinkedHashMap<>();
    private final MenuManager menuManager;
    private final ArrayList<String> orders = new ArrayList<>();
    private boolean open = true;

    Shop(Stocker stockManager, MenuManager menuManager) {
        this.stockManager = stockManager;
        this.menuManager = menuManager;
    }

    // 左右畫面共用同一個營業狀態。
    boolean isOpen() {
        return open;
    }

    void setOpen(boolean open) {
        this.open = open;
    }

    // 從組員的 MenuManager 取得目前菜單。
    Meal[] getMenu() {
        return menuManager.getAllMeals().toArray(new Meal[0]);
    }

    // 登記成功後保留食材物件，讓店家端能列出食材。
    void registerIngredient(Ingredient ingredient) {
        if (stockManager.addIngredient(ingredient)) {
            registeredIngredients.add(ingredient);
            defaultQuantities.put(ingredient.getId(), ingredient.getQuantity());
        }
    }

    ArrayList<Ingredient> getIngredients() {
        return new ArrayList<>(registeredIngredients);
    }

    // 從庫存的公開介面取得缺貨份數，供店家端查看。
    int getShortageQuantity(String id) {
        return stockManager.getShortageQuantity(id);
    }

    ArrayList<String> getOrders() {
        return new ArrayList<>(orders);
    }

    // portions 中的份數與菜單順序相同。
    int calculateTotal(int[] portions) {
        Meal[] menu = getMenu();
        int total = 0;
        for (int i = 0; i < menu.length; i++) {
            total += menu[i].getPrice() * portions[i];
        }
        return total;
    }

    // 成功時記錄訂單並回傳 null，失敗時回傳可以顯示在畫面的原因。
    String placeOrder(int[] portions) {
        if (!open) {
            return "店家已打烊。";
        }

        Meal[] menu = getMenu();
        String error = validateOrderSelection(menu, portions);
        if (error != null) {
            return error;
        }

        Map<String, Integer> required = calculateOrderIngredients(menu, portions);
        error = checkOrderStock(required);
        if (error != null) {
            return error;
        }

        // 整筆訂單的食材都夠，才扣庫存並記錄訂單。
        for (Map.Entry<String, Integer> item : required.entrySet()) {
            stockManager.deductStock(item.getKey(), item.getValue());
        }
        recordOrder(menu, portions);
        return null;
    }

    // 檢查選餐份數與食譜，成功時回傳 null。
    private String validateOrderSelection(Meal[] menu, int[] portions) {
        if (portions.length != menu.length) {
            return "請重新選擇餐點和份數。";
        }

        boolean hasMeals = false;
        for (int i = 0; i < menu.length; i++) {
            int count = portions[i];
            if (count < 0 || count > MAX_PORTIONS) {
                return "請選擇 0 到 " + MAX_PORTIONS + " 份。";
            }
            if (count > 0) {
                if (menu[i].getRecipe().isEmpty()) {
                    return "這道餐點目前無法供應，請通知店家。";
                }
                hasMeals = true;
            }
        }
        if (!hasMeals) {
            return "請先選擇餐點和份數。";
        }
        return null;
    }

    // 加總整筆訂單所需的食材。多道餐點共用的食材也合在一起算。
    private Map<String, Integer> calculateOrderIngredients(Meal[] menu, int[] portions) {
        Map<String, Integer> required = new LinkedHashMap<>();
        for (int i = 0; i < menu.length; i++) {
            if (portions[i] > 0) {
                Map<String, Integer> mealRequirements = menu[i].calculateRequiredIngredients(portions[i]);
                for (Map.Entry<String, Integer> item : mealRequirements.entrySet()) {
                    String id = item.getKey();
                    required.put(id, required.getOrDefault(id, 0) + item.getValue());
                }
            }
        }
        return required;
    }

    // 先確認食材編號與用量，再檢查庫存是否足夠。
    private String checkOrderStock(Map<String, Integer> required) {
        for (Map.Entry<String, Integer> item : required.entrySet()) {
            if (stockManager.getRemainingQuantity(item.getKey()) < 0 || item.getValue() <= 0) {
                return "這道餐點目前無法供應，請通知店家。";
            }
        }
        if (recordShortages(required)) {
            return "部分餐點供應不足，請調整份數後再送出。";
        }
        return null;
    }

    // 只對不足的食材呼叫扣庫存。依 Stocker 的規則，這會記下差額並保留庫存。
    private boolean recordShortages(Map<String, Integer> required) {
        boolean hasShortage = false;
        for (Map.Entry<String, Integer> item : required.entrySet()) {
            String id = item.getKey();
            int amount = item.getValue();
            if (stockManager.getRemainingQuantity(id) < amount) {
                stockManager.deductStock(id, amount);
                hasShortage = true;
            }
        }
        return hasShortage;
    }

    // 將已成功扣庫存的訂單整理成店家端清單顯示的一行。
    private void recordOrder(Meal[] menu, int[] portions) {
        ArrayList<String> orderLines = new ArrayList<>();
        for (int i = 0; i < menu.length; i++) {
            if (portions[i] > 0) {
                orderLines.add(menu[i].getName() + " × " + portions[i]);
            }
        }
        int orderNumber = orders.size() + 1;
        orders.add("#" + orderNumber + "  " + String.join("、", orderLines) + "  ·  NT$ " + calculateTotal(portions));
    }

    // 回傳食材登記時的預設份數，查無編號時回傳 -1。
    int getDefaultQuantity(String id) {
        return defaultQuantities.getOrDefault(id, -1);
    }

    // 打烊後，把指定食材的庫存調整到預設份數。
    boolean restoreDefaultStock(String id) {
        if (open) {
            return false;
        }

        int defaultQuantity = getDefaultQuantity(id);
        int currentQuantity = stockManager.getRemainingQuantity(id);
        if (defaultQuantity < 0 || currentQuantity < 0) {
            return false;
        }
        if (currentQuantity < defaultQuantity) {
            return stockManager.addStockForNextDay(id, defaultQuantity - currentQuantity);
        }
        if (currentQuantity > defaultQuantity) {
            return stockManager.deductStock(id, currentQuantity - defaultQuantity);
        }
        return true;
    }

    // 打烊時才接受店長決定的備料份數。
    boolean prepareStock(String id, int amount) {
        if (open) {
            return false;
        }
        return stockManager.addStockForNextDay(id, amount);
    }
}
