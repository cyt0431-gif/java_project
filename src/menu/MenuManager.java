package menu;
import java.util.ArrayList;
import java.util.List;

public class MenuManager 
{
    private final List<Meal> meals = new ArrayList<>();

    public Meal findMeal(String id) //用編號找到餐點
    {
        for (Meal meal : meals) 
            {
                if (meal.getId().equals(id)) 
                {
                    return meal;
                }
            }
        return null;
    }

    public boolean addMeal(Meal meal) //加上新的餐點
    {
        if (meal == null) 
        {
            throw new IllegalArgumentException("餐點不能為空");
        }
        if (findMeal(meal.getId()) != null) //如果新增的餐點編號已經有其他餐點用了的話，那就回傳false
        {
            return false;
        }
        meals.add(meal);
        return true;
    }   

    public boolean removeMeal(String id) 
    {
        Meal target = findMeal(id);
        if (target == null) //你刪不掉不存在的東西，小子
        {
            return false;
        }
        return meals.remove(target);
    }

    public List<Meal> getAllMeals() //給你整份菜單
    {
        return new ArrayList<>(meals);
    }

    public List<Meal> getCookableMeals() //讓你知道現在有哪些是能煮的，測資的話要
    {
        List<Meal> cookable = new ArrayList<>();
        for (Meal meal : meals) 
        {
            if (meal.isCookable()) 
            {
                cookable.add(meal);
            }
        }
        return cookable;
    }
}

    