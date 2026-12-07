/** Store manager. Gets the admin screen instead of the shop screen. */
public class Admin extends User {
    public Admin(String username, String passwordHash) {
        super(username, passwordHash);
    }

    @Override
    public String getRole() {
        return "ADMIN";
    }
}
