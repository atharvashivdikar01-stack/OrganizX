import javax.swing.*;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> startApplication());
    }

    private static void startApplication() {
        if (!DatabaseManager.initializeDatabase()) {
            JOptionPane.showMessageDialog(null,
                "Cannot connect to MySQL. Start MySQL in XAMPP and check the Connector/J JAR, database settings, and password.",
                "Database Connection Required", JOptionPane.ERROR_MESSAGE);
            return;
        }
        while (true) {
            Object[] options = {"Login", "Register", "Exit"};
            int choice = JOptionPane.showOptionDialog(null, "Welcome to OrganizX", "OrganizX Account",
                JOptionPane.DEFAULT_OPTION, JOptionPane.PLAIN_MESSAGE, null, options, options[0]);
            if (choice == 2 || choice == JOptionPane.CLOSED_OPTION) return;
            if (choice == 1) {
                JTextField user = new JTextField();
                JPasswordField pass = new JPasswordField();
                Object[] fields = {"Create username (3-30 letters/numbers/._-):", user, "Create password (minimum 6 characters):", pass};
                int ok = JOptionPane.showConfirmDialog(null, fields, "Register", JOptionPane.OK_CANCEL_OPTION);
                if (ok == JOptionPane.OK_OPTION) {
                    char[] password = pass.getPassword();
                    boolean success = AuthManager.register(user.getText().trim(), password);
                    java.util.Arrays.fill(password, '\0');
                    JOptionPane.showMessageDialog(null, success ? "Registration successful. Please log in." : "Registration failed. Username may already exist, or password/username is invalid.");
                }
            } else if (choice == 0) {
                JTextField user = new JTextField();
                JPasswordField pass = new JPasswordField();
                Object[] fields = {"Username:", user, "Password:", pass};
                int ok = JOptionPane.showConfirmDialog(null, fields, "Login", JOptionPane.OK_CANCEL_OPTION);
                if (ok == JOptionPane.OK_OPTION) {
                    char[] password = pass.getPassword();
                    boolean valid = AuthManager.login(user.getText().trim(), password);
                    java.util.Arrays.fill(password, '\0');
                    if (valid) { new Dashboard(user.getText().trim()); return; }
                    JOptionPane.showMessageDialog(null, "Invalid username or password.", "Login Failed", JOptionPane.ERROR_MESSAGE);
                }
            }
        }
    }
}
