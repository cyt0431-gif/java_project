//這是測資 報告可以用
import stock.Ingredient;
import stock.Stocker;
import stock.StockManager;

// 執行 Main --test 可檢查食材、庫存、接單和打烊備料流程。
class StockTests {
    // 先測試 Ingredient 的數量規則，再測試多筆食材的庫存管理。
    static void runAll() {
        Ingredient chicken = new Ingredient("I001", "雞肉", 10);
        Ingredient eggs = new Ingredient("I002", "雞蛋", 0);

        // 確認建構子有存下資料，也能建立初始庫存為 0 的食材。
        check("讀取食材資料", chicken.getId().equals("I001")
                && chicken.getName().equals("雞肉") && chicken.getQuantity() == 10);
        check("雞蛋初始庫存為 0", eggs.isEmpty());

        // 依序驗證正常扣除、庫存不足、剛好用完和增加庫存。
        boolean deducted = chicken.deductQuantity(3);
        check("雞肉扣 3 份後剩 7 份", deducted && chicken.getQuantity() == 7);

        deducted = chicken.deductQuantity(8);
        check("庫存不足時維持 7 份", !deducted && chicken.getQuantity() == 7);

        deducted = chicken.deductQuantity(7);
        check("剛好扣完時顯示用完", deducted && chicken.isEmpty());

        chicken.addQuantity(15);
        check("補貨後有 15 份", chicken.getQuantity() == 15 && !chicken.isEmpty());
        check("雞蛋庫存獨立計算", eggs.getQuantity() == 0);

        // 接下來四組測資驗證非法份數，並檢查既有庫存是否維持原值。
        try {
            chicken.deductQuantity(-3);
            check("拒絕扣除負數", false);
        } catch (IllegalArgumentException e) {
            check("拒絕扣除負數，庫存維持 15 份", chicken.getQuantity() == 15);
        }

        try {
            chicken.addQuantity(0);
            check("拒絕補貨 0 份", false);
        } catch (IllegalArgumentException e) {
            check("拒絕補貨 0 份，庫存維持 15 份", chicken.getQuantity() == 15);
        }

        try {
            new Ingredient("I003", "白飯", -1);
            check("拒絕負的初始庫存", false);
        } catch (IllegalArgumentException e) {
            check("拒絕負的初始庫存", true);
        }

        try {
            chicken.addQuantity(Integer.MAX_VALUE);
            check("拒絕超過整數上限的補貨", false);
        } catch (IllegalArgumentException e) {
            check("拒絕超過整數上限的補貨，庫存維持 15 份", chicken.getQuantity() == 15);
        }

        testStockManager();
        testShop();
        testRestoreDefaultStock();
        System.out.println("全部測試通過");
    }

    // 透過 Stocker 介面測試營業中的扣庫存，以及打烊後的備料。
    private static void testStockManager() {
        Stocker stocker = new StockManager();
        Ingredient rice = new Ingredient("I101", "白飯", 5);
        Ingredient eggs = new Ingredient("I102", "雞蛋", 2);

        // 驗證多筆食材的登記、查詢以及查無編號的處理。
        check("可以登記白飯與雞蛋", stocker.addIngredient(rice) && stocker.addIngredient(eggs));
        check("依編號找到白飯", stocker.findIngredient("I101") == rice);
        check("拒絕重複編號並保留原食材",
                !stocker.addIngredient(new Ingredient("I101", "麵條", 10))
                        && stocker.findIngredient("I101") == rice);
        check("找不到編號時回傳 null", stocker.findIngredient("I999") == null);
        check("找不到編號時無法增加隔天庫存或扣庫存",
                !stocker.addStockForNextDay("I999", 3) && !stocker.deductStock("I999", 3));
        // 模擬營業中使用食材，檢查剩餘份數與每種食材的不足紀錄。
        check("白飯扣 2 份後剩 3 份", stocker.deductStock("I101", 2) && rice.getQuantity() == 3);
        check("白飯不足 4 份時仍剩 3 份", !stocker.deductStock("I101", 4) && rice.getQuantity() == 3);
        check("白飯最近一次扣庫存差 1 份，雞蛋沒有不足紀錄",
                stocker.getShortageQuantity("I101") == 1 && stocker.getShortageQuantity("I102") == 0);
        check("白飯再扣 2 份後剩 1 份，本次沒有不足",
                stocker.deductStock("I101", 2) && stocker.getRemainingQuantity("I101") == 1
                        && stocker.getShortageQuantity("I101") == 0);
        check("白飯剛好用完時剩餘與不足都是 0",
                stocker.deductStock("I101", 1) && stocker.getRemainingQuantity("I101") == 0
                        && stocker.getShortageQuantity("I101") == 0);
        check("白飯用完後再扣 4 份會記錄不足 4 份",
                !stocker.deductStock("I101", 4) && stocker.getRemainingQuantity("I101") == 0
                        && stocker.getShortageQuantity("I101") == 4);
        check("查無編號時，剩餘和不足都回傳 -1",
                stocker.getRemainingQuantity("I999") == -1 && stocker.getShortageQuantity("I999") == -1);

        // 模擬 Shop 打烊後查看庫存，決定只增加白飯。
        check("店長決定前，白飯是 0 份且記有不足 4 份",
                stocker.getRemainingQuantity("I101") == 0 && stocker.getShortageQuantity("I101") == 4);
        check("店長決定增加白飯 10 份，雞蛋沿用剩下的 2 份",
                stocker.addStockForNextDay("I101", 10) && stocker.getRemainingQuantity("I101") == 10
                        && stocker.getRemainingQuantity("I102") == 2);
        check("隔天使用白飯 6 份後，庫存剩 4 份且不足歸零",
                stocker.deductStock("I101", 6) && stocker.getRemainingQuantity("I101") == 4
                        && stocker.getShortageQuantity("I101") == 0);
        check("隔天打烊後增加白飯 3 份，剩下的 4 份一起留到下一天",
                stocker.addStockForNextDay("I101", 3) && stocker.getRemainingQuantity("I101") == 7);
    }

    // 測試雞肉飯和雞蛋飯共用白飯，並走一次打烊、備料、開店流程。
    private static void testShop() {
        Shop shop = Main.createDemoShop();
        Ingredient chicken = shop.getIngredients().get(0);
        Ingredient rice = shop.getIngredients().get(1);
        Ingredient eggs = shop.getIngredients().get(2);

        String error = shop.placeOrder(new int[] {4, 3});
        check("白飯剩 5 份，兩種餐點共需 7 份時記錄缺貨 2 份",
                "部分餐點供應不足，請調整份數後再送出。".equals(error)
                        && shop.getShortageQuantity(rice.getId()) == 2);
        check("整筆訂單失敗時，三種食材都保留原庫存且沒有新增訂單",
                chicken.getQuantity() == 10 && rice.getQuantity() == 5 && eggs.getQuantity() == 8
                        && shop.getOrders().isEmpty());

        error = shop.placeOrder(new int[] {1, 1});
        check("成功送單後同時扣除三種食材，白飯缺貨份數歸零",
                error == null && chicken.getQuantity() == 9 && rice.getQuantity() == 3
                        && eggs.getQuantity() == 7 && shop.getShortageQuantity(rice.getId()) == 0);
        check("店家收到一筆訂單，合計 145 元",
                shop.getOrders().size() == 1 && shop.getOrders().get(0).contains("NT$ 145"));
        check("營業中店長無法增加隔天庫存", !shop.prepareStock(rice.getId(), 2) && rice.getQuantity() == 3);

        shop.setOpen(false);
        check("打烊後客人送單會失敗，白飯仍剩 3 份",
                shop.placeOrder(new int[] {1, 0}) != null && rice.getQuantity() == 3);
        check("店長只增加白飯 4 份，另外兩種食材沿用現有份數",
                shop.prepareStock(rice.getId(), 4) && rice.getQuantity() == 7
                        && chicken.getQuantity() == 9 && eggs.getQuantity() == 7);

        shop.setOpen(true);
        check("重新營業後，客人可以使用新準備的白飯",
                shop.placeOrder(new int[] {4, 0}) == null && rice.getQuantity() == 3
                        && shop.getOrders().size() == 2);
    }

    // 用完白飯後，讓店長先恢復預設份數，再增加隔天的備料。
    private static void testRestoreDefaultStock() {
        Shop shop = Main.createDemoShop();
        Ingredient chicken = shop.getIngredients().get(0);
        Ingredient rice = shop.getIngredients().get(1);
        String riceId = rice.getId();

        check("白飯用完後仍可查到預設 5 份",
                shop.placeOrder(new int[] {5, 0}) == null && rice.getQuantity() == 0
                        && shop.getDefaultQuantity(riceId) == 5);
        check("營業中無法恢復預設",
                !shop.restoreDefaultStock(riceId) && rice.getQuantity() == 0);

        shop.setOpen(false);
        check("查無食材編號時無法恢復預設", !shop.restoreDefaultStock("I999"));
        check("打烊後可把白飯從 0 份恢復到 5 份，雞肉仍剩 5 份",
                shop.restoreDefaultStock(riceId) && rice.getQuantity() == 5 && chicken.getQuantity() == 5);
        check("恢復預設後加 3 份，白飯變成 8 份",
                shop.prepareStock(riceId, 3) && rice.getQuantity() == 8);
        check("白飯有 8 份時再次恢復，會回到預設 5 份",
                shop.restoreDefaultStock(riceId) && rice.getQuantity() == 5);

        shop.prepareStock(riceId, 3);
        shop.setOpen(true);
        check("隔天開門沿用備好的 8 份，客人點 6 份後剩 2 份",
                rice.getQuantity() == 8 && shop.placeOrder(new int[] {0, 6}) == null && rice.getQuantity() == 2);
    }

    // 顯示通過的項目，條件不成立時停止測試並顯示項目名稱。
    private static void check(String description, boolean passed) {
        if (!passed) {
            throw new AssertionError("測試失敗：" + description);
        }
        System.out.println("通過：" + description);
    }
}
