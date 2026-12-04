import java.util.LinkedHashMap;//未完成版
import java.util.Map;

public class ShoppingCart {
    private final Map<String,Meal> mealMap =new LinkedHashMap<>();
    private final Map<String,Integer> quantitiesMap =new LinkedHashMap<>();

    public void addMeal(Meal meal,int amount){
        if(meal==null){
            throw new IllegalArgumentException("餐點不能為空");
        }
        if (amount==0){
            throw new IllegalArgumentException("數量不能為0");
        }
        if(!meal.isCookable()){
            throw new IllegalStateException("餐點["+meal.getName()+"]目前材料數量不足");
        }
        String mealId=meal.getId();
        mealMap.put(mealId, meal);
        quantitiesMap.put(mealId, amount);
    }
    public boolean removeMeal(String mealId){
        if(mealId==null||mealId.isBlank()){
            return false;
        }
        mealMap.remove(mealId);
        quantitiesMap.remove(mealId);
        return true;
    }
    public boolean setquantities(String mealId,int amount){
        if(mealId==null||mealId.isBlank()){
            throw new IllegalArgumentException("編號不為空白");
        }
        if(!quantitiesMap.containsKey(mealId)){
            return false;
        }
        if(amount<=0){
            return removeMeal(mealId);
        }
        quantitiesMap.put(mealId,amount);
        return true;
    }
    public boolean isEmpty() {
        return quantitiesMap.isEmpty();
    }

    // 回傳複本，避免外部直接修改購物車內部資料。
    public Map<String, Integer> getQuantities() {
        return new LinkedHashMap<>(quantitiesMap);
    }

    public Map<String, Meal> getMeals() {
        return new LinkedHashMap<>(mealMap);
    }
    public void clearShoppingCart(){
        mealMap.clear();
        quantitiesMap.clear();
    }
    public String getCartSummary() {
        if (isEmpty()) {
            return "購物車目前是空的。";
        }
        StringBuilder sb = new StringBuilder();
        for (String mealId : quantitiesMap.keySet()) {
            Meal meal = mealMap.get(mealId);
            int qtm = quantitiesMap.get(mealId);
            int subtotal = meal.getPrice() * qtm;
            sb.append(String.format("%s x %d = %d 元%n", meal.getName(), qtm, subtotal));
        }
        sb.append(String.format("總金額：%d 元", getTotalPrice()));
        return sb.toString();
    }
    public int getTotalPrice(){
        int total = 0;
        for (String mealId : quantitiesMap.keySet()) {
            total += mealMap.get(mealId).getPrice() * quantitiesMap.get(mealId);
        }
        return total;

    }

}
