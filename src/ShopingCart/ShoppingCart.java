package ShopingCart;
import  menu.Meal;
import java.util.LinkedHashMap;
import java.util.Map;

public class ShoppingCart {
    private final Map<String,Meal> mealMap =new LinkedHashMap<>();
    private final Map<String,Integer> quantitiesMap =new LinkedHashMap<>();

    public void addMeal(Meal meal,int amount){
        if(meal==null){
            throw new IllegalArgumentException("餐點不能為空");
        }
        if (amount<=0){
            throw new IllegalArgumentException("數量應大於0");
        }
        int remaining = meal.getRemainingServings(getRequiredIngredients());
        if(amount>remaining){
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
        Integer removedQuantity = quantitiesMap.remove(mealId);
        if (removedQuantity != null) {
        return true;
        } else {
        return false;
        }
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
        int currentAmount=quantitiesMap.get(mealId);
        int diff=amount-currentAmount;
        if (diff > 0) {
        Meal target = mealMap.get(mealId);
        int remaining = target.getRemainingServings(getRequiredIngredients());
        if (diff > remaining) {
            throw new IllegalStateException("餐點[" + target.getName() + "]目前材料數量不足，最多只能再加點 " + remaining + " 份");
        }
        }
        quantitiesMap.put(mealId,amount);
        return true;
    }
    public Map<String, Integer> getRequiredIngredients() {
        Map<String, Integer> required = new LinkedHashMap<>();
        for (Map.Entry<String, Integer> entry : quantitiesMap.entrySet()) {
            Meal meal = mealMap.get(entry.getKey());
            int mealQty = entry.getValue();

            Map<String, Integer> mealCost = meal.calculateRequiredIngredients(mealQty);
            for (Map.Entry<String, Integer> costEntry : mealCost.entrySet()) {
                required.merge(costEntry.getKey(), costEntry.getValue(), Integer::sum);
            }
        }
        return required;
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
    public int getTotalMealCount() {
        int count = 0;
        for (int qty : quantitiesMap.values()) {
            count += qty;
        }
        return count;
    }
    public boolean isEmpty() {
        return quantitiesMap.isEmpty();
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
