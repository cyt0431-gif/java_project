package stock;
// 定義 Shop 可以透過 StockManager 使用的食材庫存操作。
public interface Stocker {

    boolean addIngredient(Ingredient ingredient);


    Ingredient findIngredient(String id);

    boolean addStockForNextDay(String id, int amount);

    boolean deductStock(String id, int amount);

    int getRemainingQuantity(String id);

    int getShortageQuantity(String id);
}
