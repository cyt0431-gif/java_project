public class Ingredient {
    private final String id;
    private final String name;
    private int quantity;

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

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public int getQuantity() {
        return quantity;
    }

    public boolean isEmpty() { // 檢查食材是否已經用完
        return quantity == 0;
    }

    public boolean deductQuantity(int amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("扣除份數必須大於 0");
        }
        if (amount > quantity) {
            return false;
        }

        quantity -= amount;
        return true;
    }

    public void addQuantity(int amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("增加份數必須大於 0");
        }

        quantity += amount;
    }
}
