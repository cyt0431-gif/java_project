import java.util.ArrayList;
import java.util.List;

public class Meal 
{
    private final String id;
    private final String name;
    private int price;
    private List<Ingredient> recipe;
    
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
        this.recipe = new ArrayList<>();
    }

     public void addRecipeItem(Ingredient item) 
    {
        if (item == null) 
        {
            throw new IllegalArgumentException("食材不能為空");
        }
        this.recipe.add(item);
    }

    public boolean isCookable() //能做出來(感覺有更好命名方式)
    {
        for (Ingredient item : recipe) 
            {
                if (item.isEmpty()) 
                {
                    return false; //
                }
            }
        return true; // 全部食材都有剩，可以點餐！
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

    public List<Ingredient> getIngredients() 
    {
        return recipe;
    }
}
