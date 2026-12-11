package stock;
// 存放單一食材的基本資料與目前庫存，庫存以整數份計算。
public class Ingredient {
    private final String id;   
    private final String name; 
    private int quantity;      
    private int shortageQuantity = 0; 

   
    public Ingredient(String id, String name, int quantity) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("食材編號不能為空白");
        }
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("食材名稱不能為空白");
        }
        if (quantity < 0) {
            throw new IllegalArgumentException("初始份數不能小於 0");
        }

        this.id = id;
        this.name = name;
        this.quantity = quantity;
    }

    // 回傳食材編號。
    public String getId() {
        return id;
    }

    // 回傳食材名稱。
    public String getName() {
        return name;
    }


    public int getQuantity() {
        return quantity;
    }


    int getShortageQuantity() {
        return shortageQuantity;
    }


    public boolean isEmpty() {
        return quantity == 0;
    }


    // 記下目前需求和庫存的差額，供店家端顯示。
    void recordShortage(int amount) {
        shortageQuantity = amount - quantity;
    }

    public boolean deductQuantity(int amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("扣除份數必須大於 0");
        }
        if (amount > quantity) {
            recordShortage(amount);
            return false;
        }

        quantity -= amount;
        shortageQuantity = 0; 
        return true;
    }


    public void addQuantity(int amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("增加份數必須大於 0");
        }
        if (amount > Integer.MAX_VALUE - quantity) {
            throw new IllegalArgumentException("增加後的份數超過上限");
        }

        quantity += amount;
    }
}
