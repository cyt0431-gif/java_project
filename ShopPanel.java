import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.ArrayList;
import javax.swing.BorderFactory;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import stock.Ingredient;

// 右側畫面讓店長看庫存與訂單，並決定打烊和備料時間。
class ShopPanel extends JPanel {
    private final Shop shop;
    private final ArrayList<Ingredient> ingredients;
    private final JButton openingButton = new JButton();
    private final JButton restoreButton = new JButton("恢復預設");
    private final JButton restockButton = new JButton("增加隔天庫存");
    private final JComboBox<String> ingredientChoice = new JComboBox<>();
    private final JTextField restockAmount = new JTextField("1", 4);
    private final JLabel status = new JLabel();
    private final JLabel message = new JLabel(" ");
    private final JLabel ordersTitle = new JLabel();
    private final DefaultListModel<String> ordersModel = new DefaultListModel<>();
    private Runnable shopChangeListener = () -> { };

    // 庫存表只供查看，下方的按鈕負責恢復與增加份數。
    private final DefaultTableModel inventoryModel = new DefaultTableModel(
            new String[] {"食材", "剩餘份數", "缺貨份數", "預設份數"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };

    ShopPanel(Shop shop) {
        super(new BorderLayout(0, 16));
        this.shop = shop;
        ingredients = shop.getIngredients();
        for (Ingredient ingredient : ingredients) {
            ingredientChoice.addItem(ingredient.getName());
        }
        setBackground(Color.WHITE);
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel title = new JLabel("店家端");
        title.setFont(title.getFont().deriveFont(Font.BOLD, 22f));
        openingButton.addActionListener(event -> changeOpeningStatus());
        JPanel openingControls = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        openingControls.setOpaque(false);
        openingControls.add(status);
        openingControls.add(openingButton);
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.add(title, BorderLayout.WEST);
        header.add(openingControls, BorderLayout.EAST);
        add(header, BorderLayout.NORTH);

        JTable inventoryTable = new JTable(inventoryModel);
        inventoryTable.setRowHeight(27);
        inventoryTable.setFillsViewportHeight(true);
        inventoryTable.getTableHeader().setReorderingAllowed(false);
        inventoryTable.setFont(inventoryTable.getFont().deriveFont(14f));
        JScrollPane inventoryScroll = new JScrollPane(inventoryTable);
        inventoryScroll.setColumnHeaderView(inventoryTable.getTableHeader());
        JList<String> ordersList = new JList<>(ordersModel);
        ordersList.setFont(ordersList.getFont().deriveFont(14f));
        ordersList.setFixedCellHeight(27);

        JPanel lists = new JPanel(new GridLayout(2, 1, 0, 14));
        lists.setOpaque(false);
        lists.add(createSection(new JLabel("食材庫存"), inventoryScroll));
        lists.add(createSection(ordersTitle, new JScrollPane(ordersList)));
        add(lists, BorderLayout.CENTER);

        ingredientChoice.getAccessibleContext().setAccessibleName("備料食材");
        restockAmount.getAccessibleContext().setAccessibleName("增加份數");
        restoreButton.addActionListener(event -> restoreDefault());
        restockButton.addActionListener(event -> restock());

        JPanel restoreControls = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        restoreControls.setOpaque(false);
        restoreControls.add(ingredientChoice);
        restoreControls.add(restoreButton);
        JPanel restockControls = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        restockControls.setOpaque(false);
        restockControls.add(new JLabel("額外增加"));
        restockControls.add(restockAmount);
        restockControls.add(new JLabel("份"));
        restockControls.add(restockButton);

        JPanel stockControls = new JPanel(new GridLayout(2, 1, 0, 6));
        stockControls.setOpaque(false);
        stockControls.add(restoreControls);
        stockControls.add(restockControls);

        JPanel footer = new JPanel(new BorderLayout(0, 8));
        footer.setOpaque(false);
        footer.add(message, BorderLayout.NORTH);
        footer.add(stockControls, BorderLayout.SOUTH);
        add(footer, BorderLayout.SOUTH);

        refreshOpeningControls();
        refresh();
    }

    // 建立有標題的庫存表或訂單清單。
    private JPanel createSection(JLabel title, JScrollPane scroll) {
        title.setFont(title.getFont().deriveFont(Font.BOLD, 15f));
        JPanel section = new JPanel(new BorderLayout(0, 6));
        section.setOpaque(false);
        section.add(title, BorderLayout.NORTH);
        section.add(scroll, BorderLayout.CENTER);
        return section;
    }

    // Main 傳入左側畫面的更新方法，讓備料和營業狀態同步。
    void setShopChangeListener(Runnable listener) {
        shopChangeListener = listener;
    }

    // 每次送單或調整庫存後，從共同的 Shop 重新讀取資料。
    void refresh() {
        inventoryModel.setRowCount(0);
        for (Ingredient ingredient : ingredients) {
            inventoryModel.addRow(new Object[] {
                    ingredient.getName(), ingredient.getQuantity(), shop.getShortageQuantity(ingredient.getId()),
                    shop.getDefaultQuantity(ingredient.getId())
            });
        }

        ordersModel.clear();
        for (String order : shop.getOrders()) {
            ordersModel.addElement(order);
        }
        ordersTitle.setText("已接訂單（" + ordersModel.getSize() + "）");
    }

    // 店長按下按鈕才切換營業狀態，並通知客戶端更新畫面。
    private void changeOpeningStatus() {
        shop.setOpen(!shop.isOpen());
        refreshOpeningControls();
        shopChangeListener.run();
    }

    // 只有打烊後才開放備料欄位。
    private void refreshOpeningControls() {
        if (shop.isOpen()) {
            status.setText("營業中");
            openingButton.setText("今日打烊");
            message.setText("打烊後可調整隔天備料。");
        } else {
            status.setText("已打烊");
            openingButton.setText("開始營業");
            message.setText("選擇食材後，可恢復預設或增加份數。");
        }
        message.setForeground(new Color(57, 70, 62));
        boolean canPrepare = !shop.isOpen() && !ingredients.isEmpty();
        ingredientChoice.setEnabled(canPrepare);
        restoreButton.setEnabled(canPrepare);
        restockAmount.setEnabled(canPrepare);
        restockButton.setEnabled(canPrepare);
    }

    // 恢復目前選擇的食材，再更新庫存表與客戶端供應狀態。
    private void restoreDefault() {
        Ingredient ingredient = ingredients.get(ingredientChoice.getSelectedIndex());
        if (shop.restoreDefaultStock(ingredient.getId())) {
            showStockUpdate(ingredient.getName() + "已恢復預設 " + ingredient.getQuantity() + " 份。");
        }
    }

    // 將店長輸入的額外份數交給 Shop。
    private void restock() {
        Ingredient ingredient = ingredients.get(ingredientChoice.getSelectedIndex());
        try {
            int amount = Integer.parseInt(restockAmount.getText().trim());
            if (shop.prepareStock(ingredient.getId(), amount)) {
                showStockUpdate(ingredient.getName() + "已增加 " + amount + " 份，目前共 "
                        + ingredient.getQuantity() + " 份。");
            }
        } catch (NumberFormatException e) {
            message.setForeground(new Color(142, 49, 37));
            message.setText("請輸入大於 0 的整數份數。");
        } catch (IllegalArgumentException e) {
            message.setForeground(new Color(142, 49, 37));
            message.setText(e.getMessage());
        }
    }

    // 顯示成功訊息，讓兩邊畫面一起讀取最新庫存。
    private void showStockUpdate(String text) {
        message.setForeground(new Color(36, 100, 59));
        message.setText(text);
        refresh();
        shopChangeListener.run();
    }
}
