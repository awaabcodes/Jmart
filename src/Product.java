public abstract class Product {
    private final String id;
    private final String name;
    private final double price;
    private int quantity;

    Product(String name, double price, int quantity) {
        this.name = name;
        this.price = price;
        this.quantity = quantity;
        this.id = java.util.UUID.randomUUID().toString().substring(0, 8);
    }

    /** Tax per unit. Each category (subclass) has its own rate. */
    abstract double calculateTax();

    public String getCategory() {
        return getClass().getSimpleName();
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public double getPrice() {
        return price;
    }

    public int getQuantity() {
        return quantity;
    }

    public void reduceQuantity(int amount) {
        if (amount > 0) {
            quantity -= amount;
        }
    }

    public void addQuantity(int amount) {
        if (amount > 0) {
            quantity += amount;
        }
    }

    @Override
    public String toString() {
        return name + " | Price: $" + price + " | Stock: " + quantity;
    }
}
