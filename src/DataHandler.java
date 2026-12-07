import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/** Reads/writes three plain text files next to the program: users.txt, inventory.txt, orders.txt. */
public class DataHandler {
    private static final String USERS_FILE = "users.txt";
    private static final String INVENTORY_FILE = "inventory.txt";
    private static final String ORDERS_FILE = "orders.txt";

    /** null = the folder the program runs from (normal use). The tests point this at a temp folder instead. */
    private static String dataDir = null;

    public static void setDataDirectory(String dir) {
        dataDir = dir;
    }

    private static File file(String name) {
        return new File(dataDir, name);
    }

    public static void loadAll(Store store) {
        loadUsers(store);
        loadInventory(store);
        loadOrders(store);

        // Safety net: whatever the files contained (missing, empty, old format), the app must never start empty.
        boolean seeded = false;
        if (!hasAdmin(store)) {
            store.addUser(new Admin("admin", PasswordUtil.hash("admin123")));
            seeded = true;
        }
        if (store.getProducts().isEmpty()) {
            seedSampleProducts(store);
            seeded = true;
        }
        if (seeded) {
            saveAll(store);
        }
    }

    private static boolean hasAdmin(Store store) {
        for (User u : store.getUsers()) {
            if (u instanceof Admin) {
                return true;
            }
        }
        return false;
    }

    private static void seedSampleProducts(Store store) {
        store.addProduct(new Electronics("Laptop", 1200, 10));
        store.addProduct(new Electronics("Headphones", 80, 25));
        store.addProduct(new Electronics("Smartphone", 650, 15));
        store.addProduct(new Clothing("T-Shirt", 15, 50));
        store.addProduct(new Clothing("Jeans", 40, 30));
        store.addProduct(new Clothing("Jacket", 90, 12));
        store.addProduct(new Stationery("Notebook", 3, 100));
        store.addProduct(new Stationery("Pen Pack", 5, 80));
    }

    public static void saveAll(Store store) {
        List<String> userLines = new ArrayList<>();
        for (User u : store.getUsers()) {
            userLines.add(u.getRole() + "|" + clean(u.getUsername()) + "|" + u.getPasswordHash());
        }
        List<String> productLines = new ArrayList<>();
        for (Product p : store.getProducts()) {
            productLines.add(p.getCategory() + "|" + clean(p.getName()) + "|" + p.getPrice() + "|" + p.getQuantity());
        }
        List<String> orderLines = new ArrayList<>();
        for (Order o : store.getTransactionHistory()) {
            orderLines.add(o.getOrderId() + "|" + o.getTimeStamp() + "|" + clean(o.getCustomerIdentity())
                    + "|" + o.getTotalAmount() + "|" + clean(o.getSummary()));
        }
        write(USERS_FILE, userLines);
        write(INVENTORY_FILE, productLines);
        write(ORDERS_FILE, orderLines);
    }

    private static void loadUsers(Store store) {
        for (String line : read(USERS_FILE)) {
            try {
                String[] p = line.split("\\|", -1);
                if (p[0].equals("ADMIN")) {
                    store.addUser(new Admin(p[1], p[2]));
                } else {
                    store.addUser(new Customer(p[1], p[2]));
                }
            } catch (Exception e) {
                System.err.println("Skipping bad user line: " + line);
            }
        }
    }

    private static void loadInventory(Store store) {
        for (String line : read(INVENTORY_FILE)) {
            try {
                // new format uses '|', the old terminal version used ',' - accept both
                String[] p = line.contains("|") ? line.split("\\|", -1) : line.split(",", -1);
                double price = Double.parseDouble(p[2]);
                int qty = Integer.parseInt(p[3]);
                Product product = null;
                if (p[0].equals("Electronics")) product = new Electronics(p[1], price, qty);
                else if (p[0].equals("Clothing")) product = new Clothing(p[1], price, qty);
                else if (p[0].equals("Stationery")) product = new Stationery(p[1], price, qty);
                if (product != null) store.addProduct(product);
            } catch (Exception e) {
                System.err.println("Skipping bad product line: " + line);
            }
        }
    }

    private static void loadOrders(Store store) {
        for (String line : read(ORDERS_FILE)) {
            try {
                String[] p = line.split("\\|", -1);
                store.addOrder(new Order(p[0], LocalDateTime.parse(p[1]), p[2], Double.parseDouble(p[3]), p[4]));
            } catch (Exception e) {
                System.err.println("Skipping bad order line: " + line);
            }
        }
    }

    // ---------- small helpers ----------
    private static List<String> read(String fileName) {
        File f = file(fileName);
        if (!f.exists()) return new ArrayList<>();
        try {
            return Files.readAllLines(f.toPath());
        } catch (IOException e) {
            System.err.println("Could not read " + fileName + ": " + e.getMessage());
            return new ArrayList<>();
        }
    }

    private static void write(String fileName, List<String> lines) {
        try {
            Files.write(file(fileName).toPath(), lines);
        } catch (IOException e) {
            System.err.println("Could not save " + fileName + ": " + e.getMessage());
        }
    }

    /** The file format uses '|' as a separator, so it must never appear inside a value. */
    private static String clean(String s) {
        return s.replace("|", " ").replace("\n", " ").replace("\r", " ");
    }
}