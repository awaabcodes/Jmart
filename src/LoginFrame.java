import javax.swing.*;
import java.awt.*;

/** First screen: log in, or register a new customer account. */
public class LoginFrame extends JFrame {
    private final Store store;
    private final JTextField usernameField = new JTextField(16);
    private final JPasswordField passwordField = new JPasswordField(16);

    public LoginFrame(Store store) {
        this.store = store;
        setTitle("J-Mart - Login");
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        JLabel title = new JLabel("Welcome to J-Mart", SwingConstants.CENTER);
        title.setFont(title.getFont().deriveFont(Font.BOLD, 22f));

        JPanel form = new JPanel(new GridLayout(2, 2, 8, 8));
        form.add(new JLabel("Username:"));
        form.add(usernameField);
        form.add(new JLabel("Password:"));
        form.add(passwordField);

        JButton loginButton = new JButton("Login");
        JButton registerButton = new JButton("Register");
        loginButton.addActionListener(e -> doLogin());
        registerButton.addActionListener(e -> doRegister());
        passwordField.addActionListener(e -> doLogin()); // Enter key submits
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        buttons.add(loginButton);
        buttons.add(registerButton);

        JPanel content = new JPanel(new BorderLayout(0, 16));
        content.setBorder(BorderFactory.createEmptyBorder(24, 32, 24, 32));
        content.add(title, BorderLayout.NORTH);
        content.add(form, BorderLayout.CENTER);
        content.add(buttons, BorderLayout.SOUTH);
        add(content);

        getRootPane().setDefaultButton(loginButton);
        pack();
        setLocationRelativeTo(null);
    }

    private void doLogin() {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword());
        User user = store.authenticate(username, password);
        if (user == null) {
            UiUtil.error(this, "Invalid username or password.");
            return;
        }
        dispose();
        if (user instanceof Admin) {
            new AdminFrame(store, (Admin) user).setVisible(true);
        } else {
            new CustomerFrame(store, (Customer) user).setVisible(true);
        }
    }

    private void doRegister() {
        JTextField u = new JTextField();
        JPasswordField p1 = new JPasswordField();
        JPasswordField p2 = new JPasswordField();
        Object[] fields = {"Username:", u, "Password:", p1, "Confirm password:", p2};
        int result = JOptionPane.showConfirmDialog(this, fields, "Register", JOptionPane.OK_CANCEL_OPTION);
        if (result != JOptionPane.OK_OPTION) {
            return;
        }
        String pass = new String(p1.getPassword());
        if (!pass.equals(new String(p2.getPassword()))) {
            UiUtil.error(this, "Passwords do not match.");
            return;
        }
        try {
            store.registerCustomer(u.getText().trim(), pass);
            UiUtil.info(this, "Account created! You can log in now.");
            usernameField.setText(u.getText().trim());
            passwordField.setText("");
        } catch (IllegalArgumentException ex) {
            UiUtil.error(this, ex.getMessage());
        }
    }
}
