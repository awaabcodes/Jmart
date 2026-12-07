/** A shopper. Owns a Cart. */
public class Customer extends User {
    private final Cart cart = new Cart();

    public Customer(String username, String passwordHash) {
        super(username, passwordHash);
    }

    public Cart getCart() {
        return cart;
    }

    @Override
    public String getRole() {
        return "CUSTOMER";
    }
}
