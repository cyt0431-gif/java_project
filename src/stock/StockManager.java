package stock;
import java.util.ArrayList;
import java.util.Map;


public class StockManager implements Stocker {

    private final ArrayList<Ingredient> ingredients = new ArrayList<>();

    @Override
    public boolean addIngredient(Ingredient ingredient) {
        if (ingredient == null) {
            throw new IllegalArgumentException("查無此時食材");//應該是無此食材的意思嗎 (報告菜長官，陳佑倉覺得是)
        }
        if (findIngredient(ingredient.getId()) != null) {
            return false;
        }

        ingredients.add(ingredient);
        return true;
    }

    @Override
    public Ingredient findIngredient(String id) {
        return ingredients.stream()
                .filter(ingredient -> ingredient.getId().equals(id))
                .findFirst()
                .orElse(null);
    }


    @Override
    public boolean addStockForNextDay(String id, int amount) {
        Ingredient ingredient = findIngredient(id);
        if (ingredient == null) {
            return false;
        }

        ingredient.addQuantity(amount);
        return true;
    }


    @Override
    public boolean deductStock(String id, int amount) {
        Ingredient ingredient = findIngredient(id);
        if (ingredient == null) {
            return false;
        }

        return ingredient.deductQuantity(amount);
    }

    // 讓店家端讀取食材列表，回傳清單的複本。
    ArrayList<Ingredient> getIngredients() {
        return new ArrayList<>(ingredients);
    }

    // 找齊並檢查整筆訂單的食材。庫存不足時只記差額，不扣庫存。
    boolean checkOrderStock(Map<String, Integer> required) {
        boolean enoughStock = true;
        for (Map.Entry<String, Integer> item : required.entrySet()) {
            Ingredient ingredient = findIngredient(item.getKey());
            int amount = item.getValue();
            if (ingredient == null || amount <= 0) {
                enoughStock = false;
            } else if (ingredient.getQuantity() < amount) {
                ingredient.recordShortage(amount);
                enoughStock = false;
            }
        }
        return enoughStock;
    }

    @Override
    public int getRemainingQuantity(String id) {
        Ingredient ingredient = findIngredient(id);
        if (ingredient == null) {
            return -1;
        }
        return ingredient.getQuantity();
    }


    @Override
    public int getShortageQuantity(String id) {
        Ingredient ingredient = findIngredient(id);
        if (ingredient == null) {
            return -1;
        }
        return ingredient.getShortageQuantity();
    }
}
