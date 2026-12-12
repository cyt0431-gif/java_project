import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.text.ParseException;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFormattedTextField;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.SpinnerNumberModel;
import javax.swing.JTextArea;
import menu.Meal;

// 左側畫面讓客人選份數、看總金額和送出訂單。
class CustomerPanel extends JPanel {
    private final Shop shop;
    private final Runnable onOrderAttempt;
    private final Meal[] menu;
    private final JSpinner[] quantities;
    private final JLabel[] mealStatuses;
    private final JLabel openingStatus = new JLabel();
    private final JLabel totalLabel = new JLabel();
    private final JTextArea message = new JTextArea(2, 1);
    private final JButton orderButton = new JButton("送出訂單");

    CustomerPanel(Shop shop, Runnable onOrderAttempt) {
        super(new BorderLayout(0, 16));
        this.shop = shop;
        this.onOrderAttempt = onOrderAttempt;
        setBackground(Color.WHITE);
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel title = new JLabel("客戶端");
        title.setFont(title.getFont().deriveFont(Font.BOLD, 22f));
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.add(title, BorderLayout.WEST);
        header.add(openingStatus, BorderLayout.EAST);
        add(header, BorderLayout.NORTH);

        menu = shop.getMenu();
        quantities = new JSpinner[menu.length];
        mealStatuses = new JLabel[menu.length];
        JPanel menuPanel = new JPanel();
        menuPanel.setBackground(Color.WHITE);
        menuPanel.setLayout(new BoxLayout(menuPanel, BoxLayout.Y_AXIS));
        for (int i = 0; i < menu.length; i++) {
            JSpinner spinner = new JSpinner(new SpinnerNumberModel(0, 0, Shop.MAX_PORTIONS, 1));
            JSpinner.DefaultEditor editor = (JSpinner.DefaultEditor) spinner.getEditor();
            // 離開欄位就更新合法份數，無效輸入會留著供客人修改。
            editor.getTextField().setFocusLostBehavior(JFormattedTextField.COMMIT);
            spinner.getAccessibleContext().setAccessibleName(menu[i].getName() + "份數");
            quantities[i] = spinner;
            mealStatuses[i] = new JLabel();
            mealStatuses[i].setPreferredSize(new Dimension(44, 20));
            menuPanel.add(createMealRow(menu[i], spinner, mealStatuses[i]));
            menuPanel.add(Box.createVerticalStrut(10));
        }
        for (JSpinner quantity : quantities) {
            quantity.addChangeListener(event -> refreshTotal());
        }

        JScrollPane menuScroll = new JScrollPane(menuPanel);
        menuScroll.setBorder(BorderFactory.createEmptyBorder());
        add(menuScroll, BorderLayout.CENTER);

        totalLabel.setFont(totalLabel.getFont().deriveFont(Font.BOLD, 17f));
        orderButton.addActionListener(event -> submitOrder());
        JPanel checkout = new JPanel(new BorderLayout());
        checkout.setOpaque(false);
        checkout.add(totalLabel, BorderLayout.WEST);
        checkout.add(orderButton, BorderLayout.EAST);

        JPanel footer = new JPanel(new BorderLayout(0, 8));
        footer.setOpaque(false);
        message.setEditable(false);
        message.setOpaque(false);
        message.setLineWrap(true);
        message.setWrapStyleWord(true);
        message.setFont(totalLabel.getFont().deriveFont(Font.PLAIN, 13f));
        footer.add(message, BorderLayout.NORTH);
        footer.add(checkout, BorderLayout.SOUTH);
        add(footer, BorderLayout.SOUTH);

        refreshAvailability();
        refreshTotal();
    }

    // 每一列顯示餐點名稱、單價、供應狀態和份數。
    private JPanel createMealRow(Meal meal, JSpinner spinner, JLabel mealStatus) {
        JLabel name = new JLabel(meal.getName());
        name.setFont(name.getFont().deriveFont(Font.BOLD, 16f));
        JPanel description = new JPanel(new BorderLayout(0, 4));
        description.setOpaque(false);
        description.add(name, BorderLayout.NORTH);
        description.add(new JLabel("NT$ " + meal.getPrice()), BorderLayout.SOUTH);

        JPanel portionPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        portionPanel.setOpaque(false);
        portionPanel.add(mealStatus);
        portionPanel.add(spinner);
        portionPanel.add(new JLabel("份"));

        JPanel row = new JPanel(new BorderLayout());
        row.setBackground(new Color(240, 246, 241));
        row.setBorder(BorderFactory.createEmptyBorder(14, 14, 14, 14));
        row.add(description, BorderLayout.WEST);
        row.add(portionPanel, BorderLayout.EAST);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, row.getPreferredSize().height));
        return row;
    }

    // 庫存或營業狀態變更時，只在客戶端顯示餐點能否供應。
    void refreshAvailability() {
        if (shop.isOpen()) {
            openingStatus.setText("營業中");
            openingStatus.setForeground(new Color(36, 100, 59));
        } else {
            openingStatus.setText("已打烊");
            openingStatus.setForeground(new Color(125, 80, 36));
        }
        boolean canOrder = false;
        for (int i = 0; i < menu.length; i++) {
            boolean cookable = menu[i].isCookable();
            if (cookable) {
                mealStatuses[i].setText("供應中");
                mealStatuses[i].setForeground(new Color(36, 100, 59));
            } else {
                mealStatuses[i].setText("售完");
                mealStatuses[i].setForeground(new Color(142, 49, 37));
                quantities[i].setValue(0);
            }
            quantities[i].setEnabled(shop.isOpen() && cookable);
            if (cookable) {
                canOrder = true;
            }
        }
        orderButton.setEnabled(shop.isOpen() && canOrder);
    }

    // 依菜單順序取得目前選的份數。
    private int[] getPortions() {
        int[] portions = new int[quantities.length];
        for (int i = 0; i < quantities.length; i++) {
            portions[i] = (Integer) quantities[i].getValue();
        }
        return portions;
    }

    private void refreshTotal() {
        totalLabel.setText("合計 NT$ " + shop.calculateTotal(getPortions()));
    }

    // 先讀取客人手動輸入的份數，再請 Shop 確認整筆訂單。
    private void submitOrder() {
        try {
            for (JSpinner quantity : quantities) {
                if (quantity.isEnabled()) {
                    quantity.commitEdit();
                }
            }
        } catch (ParseException e) {
            message.setForeground(new Color(142, 49, 37));
            message.setText("份數請輸入 0 到 " + Shop.MAX_PORTIONS + " 的整數。");
            return;
        }

        String error = shop.placeOrder(getPortions());
        if (error == null) {
            message.setForeground(new Color(36, 100, 59));
            message.setText("訂單已送出。");
            for (JSpinner quantity : quantities) {
                quantity.setValue(0);
            }
        } else {
            message.setForeground(new Color(142, 49, 37));
            message.setText(error);
        }
        // 送單失敗也要刷新店家畫面，才能看到食材缺貨的差額。
        onOrderAttempt.run();
        refreshAvailability();
    }
}
