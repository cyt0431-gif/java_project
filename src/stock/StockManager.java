package stock;
import java.util.ArrayList;


public class StockManager implements Stocker {

    private final ArrayList<Ingredient> ingredients = new ArrayList<>();

    @Override
    public boolean addIngredient(Ingredient ingredient) {
        if (ingredient == null) {
            throw new IllegalArgumentException("食材不能是 null");//應該是無此食材的意思嗎 (報告菜長官，陳佑倉覺得是)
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
