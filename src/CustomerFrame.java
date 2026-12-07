import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/** Customer screen: three tabs - Shop, Cart, My Orders. */
public class CustomerFrame extends JFrame {
    private final Store store;
    private final Customer customer;

    // Shop tab
    private final DefaultTableModel shopModel = UiUtil.tableModel("Name", "Category", "Price", "Tax / unit", "In stock");
    private final JTable shopTable = UiUtil.table(shopModel);
    private final JTextField searchField = new JTextField(15);
    private final JComboBox<String> categoryBox = new JComboBox<>(new String[]{"All", "Electronics", "Clothing", "Stationery"});
    private final JSpinner qtySpinner = new JSpinner(new SpinnerNumberModel(1, 1, 999, 1));
    private final JLabel statusLabel = new JLabel(" ");
    private List<Product> shownProducts = new ArrayList<>(); // row i of the table = shownProducts.get(i)

    // Cart tab
    private final DefaultTableModel cartModel = UiUtil.tableModel("Name", "Price", "Qty", "Line total");
    private final JTable cartTable = UiUtil.table(cartModel);
    private final JLabel promoLabel = new JLabel();
    private final JLabel totalLabel = new JLabel();
    private List<Product> cartProducts = new ArrayList<>();

    // Orders tab
    private final DefaultTableModel ordersModel = UiUtil.tableModel("Order ID", "Date", "Total", "Items");

    public CustomerFrame(Store store, Customer customer) {
        this.store = store;
        this.customer = customer;
        setTitle("J-Mart - Customer");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(820, 520);
        setLocationRelativeTo(null);

        JPanel top = new JPanel(new BorderLayout());
        top.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));
        top.add(new JLabel("Welcome, " + customer.getUsername()), BorderLayout.WEST);
        JButton logout = new JButton("Logout");
        logout.addActionListener(e -> {
            dispose();
            new LoginFrame(store).setVisible(true);
        });
        top.add(logout, BorderLayout.EAST);

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Shop", buildShopTab());
        tabs.addTab("Cart", buildCartTab());
        tabs.addTab("My Orders", buildOrdersTab());
        tabs.addChangeListener(e -> refreshAll()); // re-read the data whenever you switch tabs

        add(top, BorderLayout.NORTH);
        add(tabs, BorderLayout.CENTER);
        refreshAll();
    }

    // ---------- Shop ----------
    private JPanel buildShopTab() {
        JPanel filters = new JPanel(new FlowLayout(FlowLayout.LEFT));
        filters.add(new JLabel("Search:"));
        filters.add(searchField);
        filters.add(new JLabel("Category:"));
        filters.add(categoryBox);
        searchField.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { refreshShop(); }
            public void removeUpdate(DocumentEvent e) { refreshShop(); }
            public void changedUpdate(DocumentEvent e) { refreshShop(); }
        });
        categoryBox.addActionListener(e -> refreshShop());

        JPanel controls = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        controls.add(new JLabel("Quantity:"));
        controls.add(qtySpinner);
        JButton add = new JButton("Add to Cart");
        add.addActionListener(e -> addSelectedToCart());
        controls.add(add);

        JPanel bottom = new JPanel(new BorderLayout());
        bottom.add(statusLabel, BorderLayout.WEST);
        bottom.add(controls, BorderLayout.EAST);

        JPanel p = new JPanel(new BorderLayout(8, 8));
        p.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        p.add(filters, BorderLayout.NORTH);
        p.add(new JScrollPane(shopTable), BorderLayout.CENTER);
        p.add(bottom, BorderLayout.SOUTH);
        return p;
    }

    private void refreshShop() {
        String query = searchField.getText().trim().toLowerCase();
        String category = (String) categoryBox.getSelectedItem();
        shownProducts = new ArrayList<>();
        shopModel.setRowCount(0);
        for (Product p : store.getProducts()) {
            boolean nameMatches = p.getName().toLowerCase().contains(query);
            boolean categoryMatches = category.equals("All") || p.getCategory().equals(category);
            if (nameMatches && categoryMatches) {
                shownProducts.add(p);
                shopModel.addRow(new Object[]{p.getName(), p.getCategory(), UiUtil.money(p.getPrice()),
                        UiUtil.money(p.calculateTax()), p.getQuantity()});
            }
        }
    }

    private void addSelectedToCart() {
        int row = shopTable.getSelectedRow();
        if (row < 0) {
            UiUtil.error(this, "Select a product first.");
            return;
        }
        Product p = shownProducts.get(row);
        int qty = (Integer) qtySpinner.getValue();
        try {
            store.addToCart(customer, p, qty);
            statusLabel.setText("Added " + qty + " x " + p.getName() + " to cart.");
        } catch (IllegalArgumentException ex) {
            UiUtil.error(this, ex.getMessage());
        }
    }

    // ---------- Cart ----------
    private JPanel buildCartTab() {
        JPanel info = new JPanel(new GridLayout(2, 1));
        info.add(promoLabel);
        info.add(totalLabel);

        JButton remove = new JButton("Remove Selected");
        remove.addActionListener(e -> removeSelected());
        JButton checkout = new JButton("Checkout");
        checkout.addActionListener(e -> doCheckout());
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttons.add(remove);
        buttons.add(checkout);

        JPanel bottom = new JPanel(new BorderLayout());
        bottom.add(info, BorderLayout.WEST);
        bottom.add(buttons, BorderLayout.EAST);

        JPanel p = new JPanel(new BorderLayout(8, 8));
        p.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        p.add(new JScrollPane(cartTable), BorderLayout.CENTER);
        p.add(bottom, BorderLayout.SOUTH);
        return p;
    }

    private void refreshCart() {
        Cart cart = customer.getCart();
        cart.setPromotion(store.getCurrentStoreWideSale());
        cartModel.setRowCount(0);
        cartProducts = new ArrayList<>();
        for (Map.Entry<Product, Integer> e : cart.getItems().entrySet()) {
            Product p = e.getKey();
            int qty = e.getValue();
            cartProducts.add(p);
            cartModel.addRow(new Object[]{p.getName(), UiUtil.money(p.getPrice()), qty, UiUtil.money(p.getPrice() * qty)});
        }
        promoLabel.setText("Store promotion: " + store.getCurrentStoreWideSale().getDescription());
        totalLabel.setText("Total (incl. tax): " + UiUtil.money(cart.calculateGrandTotal()));
    }

    private void removeSelected() {
        int row = cartTable.getSelectedRow();
        if (row < 0) {
            UiUtil.error(this, "Select an item in the cart first.");
            return;
        }
        Product p = cartProducts.get(row);
        int inCart = customer.getCart().getQuantityOfProduct(p);
        Integer qty = UiUtil.askInt(this, "How many to remove? (1 to " + inCart + ")");
        if (qty == null) {
            return;
        }
        if (!customer.getCart().removeFromCart(p, qty)) {
            UiUtil.error(this, "Invalid quantity.");
            return;
        }
        refreshCart();
    }

    private void doCheckout() {
        try {
            String receipt = store.checkout(customer);
            JTextArea area = new JTextArea(receipt, 14, 42);
            area.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
            area.setEditable(false);
            JOptionPane.showMessageDialog(this, new JScrollPane(area), "Receipt", JOptionPane.PLAIN_MESSAGE);
            refreshAll();
        } catch (IllegalStateException ex) {
            UiUtil.error(this, ex.getMessage());
        }
    }

    // ---------- Orders ----------
    private JPanel buildOrdersTab() {
        JPanel p = new JPanel(new BorderLayout());
        p.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        p.add(new JScrollPane(UiUtil.table(ordersModel)), BorderLayout.CENTER);
        return p;
    }

    private void refreshOrders() {
        ordersModel.setRowCount(0);
        for (Order o : store.getTransactionHistory()) {
            if (o.getCustomerIdentity().equals(customer.getUsername())) {
                ordersModel.addRow(new Object[]{o.getOrderId(), o.getFormattedTime(),
                        UiUtil.money(o.getTotalAmount()), o.getSummary()});
            }
        }
    }

    private void refreshAll() {
        refreshShop();
        refreshCart();
        refreshOrders();
    }
}
