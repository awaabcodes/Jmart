import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * The "brain" of the app: holds users, inventory and orders, and enforces the business rules.
 * It knows nothing about screens - the GUI classes just call these methods.
 */
public class Store {
    private final ArrayList<User> users = new ArrayList<>();
    private final LinkedHashMap<String, Product> inventory = new LinkedHashMap<>();
    private final ArrayList<Order> transactionHistory = new ArrayList<>();
    private PromotionStrategy currentStoreWideSale = new NoPromotion();

    // ---------- users ----------
    public User authenticate(String username, String password) {
        for (User u : users) {
            if (u.login(username, password)) {
                return u;
            }
        }
        return null;
    }

    public void addUser(User u) {
        users.add(u);
    }

    /** Self-registration always creates a Customer. Throws IllegalArgumentException with a readable message. */
    public Customer registerCustomer(String username, String password) {
        if (username.length() < 3 || username.contains(" ") || username.contains("|")) {
            throw new IllegalArgumentException("Username must be at least 3 characters with no spaces.");
        }
        if (password.length() < 4) {
            throw new IllegalArgumentException("Password must be at least 4 characters.");
        }
        for (User u : users) {
            if (u.getUsername().equalsIgnoreCase(username)) {
                throw new IllegalArgumentException("That username is already taken.");
            }
        }
        Customer c = new Customer(username, PasswordUtil.hash(password));
        users.add(c);
        save();
        return c;
    }

    public List<User> getUsers() {
        return new ArrayList<>(users);
    }

    // ---------- inventory ----------
    public void addProduct(Product p) {
        inventory.put(p.getId(), p);
    }

    public List<Product> getProducts() {
        return new ArrayList<>(inventory.values());
    }

    // ---------- cart & checkout ----------
    /** Stock is only CHECKED here; it is deducted at checkout. */
    public void addToCart(Customer customer, Product p, int quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be at least 1.");
        }
        int alreadyInCart = customer.getCart().getQuantityOfProduct(p);
        if (alreadyInCart + quantity > p.getQuantity()) {
            throw new IllegalArgumentException("Only " + p.getQuantity() + " in stock ("
                    + alreadyInCart + " already in your cart).");
        }
        customer.getCart().addProduct(p, quantity);
    }

    /** Validates stock, deducts it, records the order, empties the cart, returns the receipt text. */
    public String checkout(Customer customer) {
        Cart cart = customer.getCart();
        if (cart.isEmpty()) {
            throw new IllegalStateException("Your cart is empty.");
        }
        for (Map.Entry<Product, Integer> e : cart.getItems().entrySet()) {
            if (e.getValue() > e.getKey().getQuantity()) {
                throw new IllegalStateException("Not enough stock for " + e.getKey().getName()
                        + " (only " + e.getKey().getQuantity() + " left).");
            }
        }
        cart.setPromotion(currentStoreWideSale);
        String receipt = cart.generateReceipt(customer.getUsername());
        double total = cart.calculateGrandTotal();
        String summary = cart.generateSummary();

        for (Map.Entry<Product, Integer> e : cart.getItems().entrySet()) {
            e.getKey().reduceQuantity(e.getValue());
        }
        transactionHistory.add(new Order(customer.getUsername(), total, summary));
        cart.emptyCart();
        save();
        return receipt;
    }

    // ---------- orders & revenue ----------
    public List<Order> getTransactionHistory() {
        return new ArrayList<>(transactionHistory);
    }

    public void addOrder(Order o) {
        transactionHistory.add(o);
    }

    /** Revenue is calculated from the orders, so it can never get out of sync. */
    public double getTotalRevenue() {
        double sum = 0;
        for (Order o : transactionHistory) {
            sum += o.getTotalAmount();
        }
        return sum;
    }

    // ---------- promotion ----------
    public PromotionStrategy getCurrentStoreWideSale() {
        return currentStoreWideSale;
    }

    public void setCurrentStoreWideSale(PromotionStrategy sale) {
        this.currentStoreWideSale = sale;
    }

    public void save() {
        DataHandler.saveAll(this);
    }
}
