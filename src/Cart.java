import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/** Holds what one customer wants to buy. Pure logic: no printing, no stock changes. */
public class Cart {
    private final LinkedHashMap<Product, Integer> items = new LinkedHashMap<>(); // Product -> quantity
    private PromotionStrategy activePromotion = new NoPromotion();

    public void addProduct(Product p, int quantity) {
        items.merge(p, quantity, Integer::sum);
    }

    /** Returns false if the product isn't in the cart or the quantity is invalid. */
    public boolean removeFromCart(Product p, int quantity) {
        Integer current = items.get(p);
        if (current == null || quantity <= 0 || quantity > current) {
            return false;
        }
        if (current == quantity) {
            items.remove(p);
        } else {
            items.put(p, current - quantity);
        }
        return true;
    }

    public double calculateSubtotal() {
        double sum = 0;
        for (Map.Entry<Product, Integer> e : items.entrySet()) {
            sum += e.getKey().getPrice() * e.getValue();
        }
        return sum;
    }

    public double calculateTax() {
        double sum = 0;
        for (Map.Entry<Product, Integer> e : items.entrySet()) {
            sum += e.getKey().calculateTax() * e.getValue();
        }
        return sum;
    }

    /** subtotal + tax, then the store-wide promotion is applied. */
    public double calculateGrandTotal() {
        return activePromotion.applyPromotion(calculateSubtotal() + calculateTax());
    }

    public String generateReceipt(String customerName) {
        StringBuilder sb = new StringBuilder();
        sb.append("========================================\n");
        sb.append("         J-MART OFFICIAL RECEIPT\n");
        sb.append("========================================\n");
        sb.append("Customer: ").append(customerName).append("\n\n");
        for (Map.Entry<Product, Integer> e : items.entrySet()) {
            Product p = e.getKey();
            sb.append(String.format("%-18s %3d x $%8.2f%n", p.getName(), e.getValue(), p.getPrice()));
        }
        double gross = calculateSubtotal() + calculateTax();
        double total = calculateGrandTotal();
        sb.append("----------------------------------------\n");
        sb.append(String.format("%-24s $%9.2f%n", "Subtotal:", calculateSubtotal()));
        sb.append(String.format("%-24s $%9.2f%n", "Tax:", calculateTax()));
        sb.append(String.format("%-24s -$%8.2f%n", "Promotion (" + activePromotion.getDescription() + "):", gross - total));
        sb.append(String.format("%-24s $%9.2f%n", "GRAND TOTAL:", total));
        sb.append("========================================\n");
        return sb.toString();
    }

    public String generateSummary() {
        StringBuilder sb = new StringBuilder();
        for (Map.Entry<Product, Integer> e : items.entrySet()) {
            if (sb.length() > 0) {
                sb.append(", ");
            }
            sb.append(e.getKey().getName()).append(" x").append(e.getValue());
        }
        return sb.toString();
    }

    public int getQuantityOfProduct(Product p) {
        return items.getOrDefault(p, 0);
    }

    public boolean isEmpty() {
        return items.isEmpty();
    }

    public void emptyCart() {
        items.clear();
    }

    public void setPromotion(PromotionStrategy strategy) {
        this.activePromotion = strategy;
    }

    public Map<Product, Integer> getItems() {
        return Collections.unmodifiableMap(items);
    }
}
