package menu;
import stock.Ingredient;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
 
public class Meal 
{
    private final String id;
    private final String name;
    private int price;
    private Map<Ingredient,Integer> recipe;
    
    public Meal(String id, String name, int price)
    {   
         if (id == null || id.isBlank()) 
        {
            throw new IllegalArgumentException("餐點編號不能為空白");
        }
        if (name == null || name.isBlank()) 
        {
            throw new IllegalArgumentException("餐點名稱不能為空白");
        }
        if (price < 0) 
        {
            throw new IllegalArgumentException("價格不能小於 0");
        }
        this.id = id;
        this.name = name;
        this.price = price;
        this.recipe =new LinkedHashMap<>();
    }

     public void addRecipeItem(Ingredient item,int amount) 
    {
        if (item == null) 
        {
            throw new IllegalArgumentException("食材不能為空");
        }
        if(amount<=0){
            throw new IllegalArgumentException("食材數量不能為小於0份");
        }
        if (recipe.containsKey(item)) {
        int oldAmount = recipe.get(item);
        recipe.put(item, oldAmount + amount);
        } else {
        recipe.put(item, amount);
        }
    }
    //傳入購物車已占用的食材,回傳食物還能製作的數量，Map為(食材編號,占用數量)
    public int getRemainingServings(Map<String, Integer> reservedIngredients){
        if(recipe.isEmpty()){
            return 0;
        }
        int minServings=Integer.MAX_VALUE;
        for (Map.Entry<Ingredient, Integer> entry : recipe.entrySet()) {
            Ingredient ingredient = entry.getKey();
            int neededPerMeal = entry.getValue();
            int reserved;//占用量
            if(reservedIngredients==null){
                reserved=0;
            }
            else{
                reserved=reservedIngredients.getOrDefault(ingredient.getId(), 0);//
            }
            int availableStock = Math.max(0, ingredient.getQuantity() - reserved);
            int possibleServings = availableStock / neededPerMeal;
            if (possibleServings < minServings) {
                minServings = possibleServings;
            }
        }
        return minServings;

    }
    //獲得該meal還能製作的最大數量(不計算購物車)
    public int getMaxServings() {
        return getRemainingServings(Collections.emptyMap());
    }
    public boolean isCookable(){
        return getMaxServings()>0;
    }
    public boolean isCookable(Map<String, Integer> reservedIngredients) {
        return getRemainingServings(reservedIngredients)>0;
    }
    //計算點amount份時，會消耗的食材
    public Map<String, Integer> calculateRequiredIngredients(int amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("餐點份數必須大於 0");
        }
        Map<String, Integer> consumed = new LinkedHashMap<>();
        for (Map.Entry<Ingredient, Integer> entry : recipe.entrySet()) {
            String ingId = entry.getKey().getId();
            consumed.put(ingId, entry.getValue() * amount);
        }
        return consumed;
    }

    public void setPrice(int price) 
    {
        if (price < 0) 
        {
            throw new IllegalArgumentException("餐點價格不能小於 0");
        }
        this.price = price;
    }

    public String getId() 
    {
        return id;
    }

    public String getName() 
    {
        return name;
    }

    public int getPrice() 
    {
        return price;
    }

    public Map<Ingredient,Integer> getRecipe() 
    {
        return Collections.unmodifiableMap(recipe);
    }
}
