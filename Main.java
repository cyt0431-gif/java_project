//目前是直接指定有沈麼餐點
import java.awt.Color;
import java.awt.Dimension;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import menu.Meal;
import menu.MenuManager;
import stock.Ingredient;
import stock.StockManager;

// 整個程式只有一個 main。平常開啟視窗，加上 --test 則執行測資。
public class Main {
    public static void main(String[] args) {
        if (args.length == 1 && args[0].equals("--test")) {
            StockTests.runAll();
            return;
        }
        SwingUtilities.invokeLater(Main::showWindow);
    }

    // 準備兩種餐點和三筆食材，測試與視窗都使用這份起始資料。
    static Shop createDemoShop() {
        MenuManager menuManager = new MenuManager();
        Shop shop = new Shop(new StockManager(), menuManager);
        Ingredient chicken = new Ingredient("I001", "雞肉", 10);
        Ingredient rice = new Ingredient("I002", "白飯", 5);
        Ingredient eggs = new Ingredient("I003", "雞蛋", 8);
        shop.registerIngredient(chicken);
        shop.registerIngredient(rice);
        shop.registerIngredient(eggs);

        // 食譜使用和庫存同一批 Ingredient 物件。
        Meal chickenRice = new Meal("M001", "雞肉飯", 85);
        chickenRice.addRecipeItem(chicken, 1);
        chickenRice.addRecipeItem(rice, 1);
        Meal eggRice = new Meal("M002", "雞蛋飯", 60);
        eggRice.addRecipeItem(eggs, 1);
        eggRice.addRecipeItem(rice, 1);

        menuManager.addMeal(chickenRice);
        menuManager.addMeal(eggRice);
        return shop;
    }

    // 左右各放一個 JPanel，並用同一個 Shop 讀取訂單和庫存。
    static JPanel createContent(Shop shop) {
        ShopPanel shopPanel = new ShopPanel(shop);
        CustomerPanel customerPanel = new CustomerPanel(shop, shopPanel::refresh);
        shopPanel.setShopChangeListener(customerPanel::refreshAvailability);

        JPanel content = new JPanel(new GridLayout(1, 2, 16, 0));
        content.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));
        content.setBackground(new Color(233, 236, 231));
        content.add(customerPanel);
        content.add(shopPanel);
        return content;
    }

    // 建立唯一的視窗，並讓左右畫面有足夠的顯示空間。
    private static void showWindow() {
        JFrame frame = new JFrame("餐廳點餐系統");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setContentPane(createContent(createDemoShop()));
        frame.setMinimumSize(new Dimension(850, 560));
        frame.setSize(1080, 650);
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }
}
