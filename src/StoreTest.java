import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Self-checking tests for the business logic (no screens involved).
 * Run this file's main() any time you change code - if everything says PASS, nothing broke (regression testing).
 * It works inside a temporary folder, so it never touches your real users.txt / inventory.txt / orders.txt.
 */
public class StoreTest {
    private static int passed = 0;
    private static int failed = 0;
    private static Path tmp; // temporary data folder used by the tests

    public static void main(String[] args) throws Exception {
        tmp = Files.createTempDirectory("jmart-test");
        DataHandler.setDataDirectory(tmp.toString());

        testLoginAndRegistration();
        testCartRules();
        testCheckoutAndTotals();
        testPromotions();
        testPersistence();
        testStaleDataFiles();

        for (java.io.File f : tmp.toFile().listFiles()) f.delete();
        tmp.toFile().delete();
        System.out.println("\n" + passed + " passed, " + failed + " failed");
        System.exit(failed == 0 ? 0 : 1);
    }

    // ---------- helpers ----------
    private static void check(String name, boolean ok) {
        if (ok) passed++; else failed++;
        System.out.println((ok ? "PASS  " : "FAIL  ") + name);
    }

    private static boolean rejects(Runnable action) {
        try {
            action.run();
            return false;
        } catch (IllegalArgumentException | IllegalStateException e) {
            return true;
        }
    }

    /** Wipes the saved files first, so every test group starts from a clean "first run". */
    private static Store freshStore() {
        for (java.io.File f : tmp.toFile().listFiles()) f.delete();
        return reload();
    }

    /** Loads whatever is currently saved, like restarting the app. */
    private static Store reload() {
        Store s = new Store();
        DataHandler.loadAll(s);
        return s;
    }

    private static Product find(Store s, String name) {
        for (Product p : s.getProducts()) if (p.getName().equals(name)) return p;
        return null;
    }

    // ---------- tests ----------
    private static void testLoginAndRegistration() {
        System.out.println("\n-- Login & registration --");
        Store s = freshStore();
        check("First run creates the admin and 8 sample products", s.getUsers().size() == 1 && s.getProducts().size() == 8);
        check("Admin can log in", s.authenticate("admin", "admin123") instanceof Admin);
        check("Wrong password is rejected", s.authenticate("admin", "wrong") == null);
        check("Unknown user is rejected", s.authenticate("ghost", "x") == null);
        s.registerCustomer("awaab", "1234");
        check("Registered customer can log in as a Customer", s.authenticate("awaab", "1234") instanceof Customer);
        check("Duplicate username is rejected", rejects(() -> s.registerCustomer("AWAAB", "abcd")));
        check("Too-short username is rejected", rejects(() -> s.registerCustomer("ab", "abcd")));
        check("Too-short password is rejected", rejects(() -> s.registerCustomer("newguy", "12")));
        check("Username with spaces is rejected", rejects(() -> s.registerCustomer("a b c", "abcd")));
    }

    private static void testCartRules() {
        System.out.println("\n-- Cart rules --");
        Store s = freshStore();
        Customer c = s.registerCustomer("cartuser", "1234");
        Product laptop = find(s, "Laptop"); // seeded with stock 10
        s.addToCart(c, laptop, 2);
        check("Adding within stock works", c.getCart().getQuantityOfProduct(laptop) == 2);
        check("Stock is NOT reduced by adding to cart", laptop.getQuantity() == 10);
        check("Cannot add more than the stock (2 + 9 > 10)", rejects(() -> s.addToCart(c, laptop, 9)));
        check("Quantity 0 is rejected", rejects(() -> s.addToCart(c, laptop, 0)));
        check("Removing part of an item works", c.getCart().removeFromCart(laptop, 1) && c.getCart().getQuantityOfProduct(laptop) == 1);
        check("Removing more than is in the cart fails", !c.getCart().removeFromCart(laptop, 5));
    }

    private static void testCheckoutAndTotals() {
        System.out.println("\n-- Checkout & totals --");
        Store s = freshStore();
        Customer c = s.registerCustomer("buyer", "1234");
        Product laptop = find(s, "Laptop");
        s.addToCart(c, laptop, 2);
        check("Total = 2 x 1200 + 15% tax = 2760.00", Math.abs(c.getCart().calculateGrandTotal() - 2760.0) < 0.001);
        String receipt = s.checkout(c);
        check("Receipt shows customer and total", receipt.contains("buyer") && receipt.contains("2760.00"));
        check("Stock is reduced at checkout (10 -> 8)", laptop.getQuantity() == 8);
        check("Cart is emptied after checkout", c.getCart().isEmpty());
        check("Order is recorded", s.getTransactionHistory().size() == 1);
        check("Revenue equals the order total", Math.abs(s.getTotalRevenue() - 2760.0) < 0.001);
        check("Checkout with an empty cart is rejected", rejects(() -> s.checkout(c)));
        check("Clothing tax is 5%", Math.abs(find(s, "T-Shirt").calculateTax() - 0.75) < 1e-9);
        check("Stationery tax is 2.5%", Math.abs(find(s, "Pen Pack").calculateTax() - 0.125) < 1e-9);
    }

    private static void testPromotions() {
        System.out.println("\n-- Promotions --");
        Store s = freshStore();
        Customer c = s.registerCustomer("promo", "1234");
        s.addToCart(c, find(s, "Laptop"), 1); // 1200 + 180 tax = 1380
        check("Percentage above 100 is rejected", rejects(() -> new PercentageDiscount(150)));
        check("Negative flat discount is rejected", rejects(() -> new FlatDiscount(-5)));
        c.getCart().setPromotion(new PercentageDiscount(10));
        check("10% off 1380 = 1242", Math.abs(c.getCart().calculateGrandTotal() - 1242.0) < 0.001);
        c.getCart().setPromotion(new FlatDiscount(2000));
        check("Flat discount never goes below 0", c.getCart().calculateGrandTotal() == 0.0);
        c.getCart().setPromotion(new NoPromotion());
        check("No promotion leaves the total unchanged", Math.abs(c.getCart().calculateGrandTotal() - 1380.0) < 0.001);
    }

    private static void testPersistence() throws Exception {
        System.out.println("\n-- Saving & loading --");
        Store s = freshStore();
        Customer c = s.registerCustomer("saver", "1234");
        Product laptop = find(s, "Laptop");
        s.addToCart(c, laptop, 1);
        s.checkout(c);                               // stock 10 -> 9, one order
        laptop.addQuantity(5);                       // admin restock -> 14
        s.addProduct(new Stationery("Stapler", 7.5, 20));
        s.save();

        Store reloaded = reload();                   // brand-new Store reading the files, like restarting the app
        check("Products are reloaded (9)", reloaded.getProducts().size() == 9);
        check("Users are reloaded (admin + saver)", reloaded.getUsers().size() == 2);
        check("Reloaded customer can still log in", reloaded.authenticate("saver", "1234") instanceof Customer);
        check("Orders are reloaded", reloaded.getTransactionHistory().size() == 1);
        check("Revenue is the same after reload", Math.abs(reloaded.getTotalRevenue() - s.getTotalRevenue()) < 0.001);
        check("Restocked quantity is saved (14)", find(reloaded, "Laptop").getQuantity() == 14);
        String users = new String(Files.readAllBytes(tmp.resolve("users.txt")));
        check("Passwords are not stored as plain text", !users.contains("1234") && !users.contains("admin123"));
    }

    private static void testStaleDataFiles() throws Exception {
        System.out.println("\n-- Stale / old data files (the 'no products' bug) --");

        // Case 1: an empty inventory.txt left behind (e.g. by the old terminal version)
        for (java.io.File f : tmp.toFile().listFiles()) f.delete();
        Files.write(tmp.resolve("inventory.txt"), new byte[0]);
        Store s = reload();
        check("Empty inventory file: sample products are seeded", s.getProducts().size() == 8);
        check("Empty inventory file: admin account still exists", s.authenticate("admin", "admin123") instanceof Admin);

        // Case 2: an inventory.txt in the OLD comma format
        for (java.io.File f : tmp.toFile().listFiles()) f.delete();
        Files.write(tmp.resolve("inventory.txt"), java.util.Arrays.asList("Electronics,Mouse,25.0,40", "Clothing,Hat,10.0,5"));
        Store old = reload();
        check("Old-format file: both products are kept (not overwritten by samples)", old.getProducts().size() == 2);
        check("Old-format file: quantity is read correctly", find(old, "Mouse") != null && find(old, "Mouse").getQuantity() == 40);
        check("Old-format file: admin account is created", old.authenticate("admin", "admin123") instanceof Admin);

        // Case 3: a garbage line must not break the rest of the file
        for (java.io.File f : tmp.toFile().listFiles()) f.delete();
        Files.write(tmp.resolve("inventory.txt"), java.util.Arrays.asList("this is garbage", "Stationery|Ruler|2.0|9"));
        Store messy = reload();
        check("Garbage line is skipped, good line is kept", messy.getProducts().size() == 1 && find(messy, "Ruler") != null);
    }
}