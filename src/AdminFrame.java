import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

/** Admin screen: Inventory, Promotion, Orders, Reports, Users. */
public class AdminFrame extends JFrame {
    private final Store store;

    // Inventory tab
    private final DefaultTableModel inventoryModel = UiUtil.tableModel("Name", "Category", "Price", "Stock");
    private final JTable inventoryTable = UiUtil.table(inventoryModel);
    private final JTextField nameField = new JTextField(12);
    private final JTextField priceField = new JTextField(6);
    private final JTextField qtyField = new JTextField(5);
    private final JComboBox<String> categoryBox = new JComboBox<>(new String[]{"Electronics", "Clothing", "Stationery"});
    private List<Product> shownProducts = new ArrayList<>();

    // Promotion tab
    private final JLabel currentPromoLabel = new JLabel();
    private final JComboBox<String> promoBox = new JComboBox<>(new String[]{"Percentage Discount", "Flat Discount", "No Discount"});
    private final JTextField promoValueField = new JTextField(8);

    // Orders tab
    private final DefaultTableModel ordersModel = UiUtil.tableModel("Order ID", "Customer", "Date", "Total", "Items");
    private final JLabel revenueLabel = new JLabel();

    // Reports tab
    private final JTextArea reportArea = new JTextArea();

    // Users tab
    private final DefaultTableModel usersModel = UiUtil.tableModel("Username", "Role");

    public AdminFrame(Store store, Admin admin) {
        this.store = store;
        setTitle("J-Mart - Admin");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(900, 560);
        setLocationRelativeTo(null);

        JPanel top = new JPanel(new BorderLayout());
        top.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));
        top.add(new JLabel("Admin: " + admin.getUsername()), BorderLayout.WEST);
        JButton logout = new JButton("Logout");
        logout.addActionListener(e -> {
            dispose();
            new LoginFrame(store).setVisible(true);
        });
        top.add(logout, BorderLayout.EAST);

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Inventory", buildInventoryTab());
        tabs.addTab("Promotion", buildPromotionTab());
        tabs.addTab("Orders", buildOrdersTab());
        tabs.addTab("Reports", buildReportsTab());
        tabs.addTab("Users", buildUsersTab());
        tabs.addChangeListener(e -> refreshAll());

        add(top, BorderLayout.NORTH);
        add(tabs, BorderLayout.CENTER);
        refreshAll();
    }

    // ---------- Inventory ----------
    private JPanel buildInventoryTab() {
        JPanel addRow = new JPanel(new FlowLayout(FlowLayout.LEFT));
        addRow.add(new JLabel("Name:"));
        addRow.add(nameField);
        addRow.add(new JLabel("Price:"));
        addRow.add(priceField);
        addRow.add(new JLabel("Qty:"));
        addRow.add(qtyField);
        addRow.add(categoryBox);
        JButton add = new JButton("Add Product");
        add.addActionListener(e -> addProduct());
        addRow.add(add);

        JPanel restockRow = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton restock = new JButton("Restock Selected");
        restock.addActionListener(e -> restockSelected());
        restockRow.add(restock);

        JPanel bottom = new JPanel(new GridLayout(2, 1));
        bottom.add(addRow);
        bottom.add(restockRow);

        JPanel p = new JPanel(new BorderLayout(8, 8));
        p.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        p.add(new JScrollPane(inventoryTable), BorderLayout.CENTER);
        p.add(bottom, BorderLayout.SOUTH);
        return p;
    }

    private void addProduct() {
        String name = nameField.getText().trim();
        Double price = UiUtil.parseDouble(priceField.getText());
        Integer qty = UiUtil.parseInt(qtyField.getText());
        if (name.isEmpty() || price == null || price <= 0 || qty == null || qty < 0) {
            UiUtil.error(this, "Enter a name, a price above 0, and a quantity of 0 or more.");
            return;
        }
        String category = (String) categoryBox.getSelectedItem();
        Product p;
        if (category.equals("Electronics")) {
            p = new Electronics(name, price, qty);
        } else if (category.equals("Clothing")) {
            p = new Clothing(name, price, qty);
        } else {
            p = new Stationery(name, price, qty);
        }
        store.addProduct(p);
        store.save();
        nameField.setText("");
        priceField.setText("");
        qtyField.setText("");
        refreshInventory();
    }

    private void restockSelected() {
        int row = inventoryTable.getSelectedRow();
        if (row < 0) {
            UiUtil.error(this, "Select a product first.");
            return;
        }
        Integer qty = UiUtil.askInt(this, "How many units to add?");
        if (qty == null || qty <= 0) {
            UiUtil.error(this, "Enter a whole number above 0.");
            return;
        }
        shownProducts.get(row).addQuantity(qty);
        store.save();
        refreshInventory();
    }

    private void refreshInventory() {
        shownProducts = store.getProducts();
        inventoryModel.setRowCount(0);
        for (Product p : shownProducts) {
            inventoryModel.addRow(new Object[]{p.getName(), p.getCategory(), UiUtil.money(p.getPrice()), p.getQuantity()});
        }
    }

    // ---------- Promotion ----------
    private JPanel buildPromotionTab() {
        JButton apply = new JButton("Apply");
        apply.addActionListener(e -> applyPromotion());

        JPanel row = new JPanel(new FlowLayout(FlowLayout.LEFT));
        row.add(new JLabel("Type:"));
        row.add(promoBox);
        row.add(new JLabel("Value (% or $):"));
        row.add(promoValueField);
        row.add(apply);

        JPanel p = new JPanel(new GridLayout(0, 1, 0, 10));
        p.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        p.add(currentPromoLabel);
        p.add(row);
        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.add(p, BorderLayout.NORTH);
        return wrapper;
    }

    private void applyPromotion() {
        String choice = (String) promoBox.getSelectedItem();
        try {
            if (choice.equals("No Discount")) {
                store.setCurrentStoreWideSale(new NoPromotion());
            } else {
                Double value = UiUtil.parseDouble(promoValueField.getText());
                if (value == null) {
                    UiUtil.error(this, "Enter a valid number.");
                    return;
                }
                if (choice.equals("Percentage Discount")) {
                    store.setCurrentStoreWideSale(new PercentageDiscount(value));
                } else {
                    store.setCurrentStoreWideSale(new FlatDiscount(value));
                }
            }
            refreshPromotion();
        } catch (IllegalArgumentException ex) {
            UiUtil.error(this, ex.getMessage());
        }
    }

    private void refreshPromotion() {
        currentPromoLabel.setText("Current store-wide promotion: " + store.getCurrentStoreWideSale().getDescription());
    }

    // ---------- Orders ----------
    private JPanel buildOrdersTab() {
        JPanel p = new JPanel(new BorderLayout(8, 8));
        p.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        p.add(new JScrollPane(UiUtil.table(ordersModel)), BorderLayout.CENTER);
        p.add(revenueLabel, BorderLayout.SOUTH);
        return p;
    }

    private void refreshOrders() {
        ordersModel.setRowCount(0);
        for (Order o : store.getTransactionHistory()) {
            ordersModel.addRow(new Object[]{o.getOrderId(), o.getCustomerIdentity(), o.getFormattedTime(),
                    UiUtil.money(o.getTotalAmount()), o.getSummary()});
        }
        revenueLabel.setText("Total revenue: " + UiUtil.money(store.getTotalRevenue()));
    }

    // ---------- Reports ----------
    private JPanel buildReportsTab() {
        JButton inv = new JButton("Inventory Summary");
        inv.addActionListener(e -> {
            // ReportGenerator is generic: here T = Product
            ReportGenerator<Product> gen = new ReportGenerator<>("Inventory Status");
            reportArea.setText(gen.generate(store.getProducts()));
        });
        JButton sales = new JButton("Sales Summary");
        sales.addActionListener(e -> {
            // same class, now T = Order
            ReportGenerator<Order> gen = new ReportGenerator<>("Transaction History");
            reportArea.setText(gen.generate(store.getTransactionHistory())
                    + "Total revenue: " + UiUtil.money(store.getTotalRevenue()) + "\n");
        });
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT));
        buttons.add(inv);
        buttons.add(sales);

        reportArea.setEditable(false);
        reportArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));

        JPanel p = new JPanel(new BorderLayout(8, 8));
        p.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        p.add(buttons, BorderLayout.NORTH);
        p.add(new JScrollPane(reportArea), BorderLayout.CENTER);
        return p;
    }

    // ---------- Users ----------
    private JPanel buildUsersTab() {
        JPanel p = new JPanel(new BorderLayout());
        p.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        p.add(new JScrollPane(UiUtil.table(usersModel)), BorderLayout.CENTER);
        return p;
    }

    private void refreshUsers() {
        usersModel.setRowCount(0);
        for (User u : store.getUsers()) {
            usersModel.addRow(new Object[]{u.getUsername(), u.getRole()});
        }
    }

    private void refreshAll() {
        refreshInventory();
        refreshPromotion();
        refreshOrders();
        refreshUsers();
    }
}
