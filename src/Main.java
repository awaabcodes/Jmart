import javax.swing.SwingUtilities;
import javax.swing.UIManager;

public class Main {
    public static void main(String[] args) {
        Store store = new Store();
        DataHandler.loadAll(store);                                   // 1. load saved data (or seed on first run)
        Runtime.getRuntime().addShutdownHook(new Thread(store::save)); // 2. always save when the app closes

        SwingUtilities.invokeLater(() -> {                            // 3. start the GUI on the Swing thread
            try {
                UIManager.setLookAndFeel("javax.swing.plaf.nimbus.NimbusLookAndFeel");
            } catch (Exception ignored) {
                // falls back to the default look
            }
            new LoginFrame(store).setVisible(true);
        });
    }
}
