package restaurant.ui;

import java.awt.*;
import java.sql.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import restaurant.db.DBConnection;

/** Feature 1: Login screen. */
public class LoginFrame extends JFrame {

    private JTextField usernameField = Theme.field();
    private JPasswordField passwordField = new JPasswordField();

    public LoginFrame() {
        setTitle("Restaurant Management System - Login");
        setSize(800, 460);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setResizable(false);
        setLayout(new GridLayout(1, 2));

        // Left side: green welcome panel
        JPanel left = new JPanel(new GridBagLayout());
        left.setBackground(Theme.DARK_GREEN);
        JLabel welcome = new JLabel("<html><center>Restaurant<br>Management<br>System</center></html>");
        welcome.setFont(new Font("Segoe UI", Font.BOLD, 32));
        welcome.setForeground(Color.WHITE);
        left.add(welcome);

        // Right side: login form
        JPanel right = new JPanel(new GridBagLayout());
        right.setBackground(Color.WHITE);
        right.setBorder(new EmptyBorder(20, 30, 20, 30));
        passwordField.setFont(Theme.NORMAL);
        passwordField.setPreferredSize(new Dimension(220, 32));
        passwordField.setBorder(usernameField.getBorder());

        JLabel heading = Theme.title("Welcome Back");
        JButton loginButton = Theme.button("Login");
        loginButton.setPreferredSize(new Dimension(220, 40));

        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.anchor = GridBagConstraints.WEST;
        c.insets = new Insets(6, 0, 6, 0);
        right.add(heading, c);
        right.add(Theme.label("Username"), c);
        right.add(usernameField, c);
        right.add(Theme.label("Password"), c);
        right.add(passwordField, c);
        c.insets = new Insets(18, 0, 6, 0);
        right.add(loginButton, c);

        add(left);
        add(right);

        loginButton.addActionListener(e -> login());
        passwordField.addActionListener(e -> login());   // Enter key also logs in
    }

    private void login() {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword());

        if (username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter username and password.");
            return;
        }

        String sql = "SELECT * FROM users WHERE username = ? AND password = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, username);
            ps.setString(2, password);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                new MainFrame(rs.getString("username")).setVisible(true);
                dispose();   // close the login window
            } else {
                JOptionPane.showMessageDialog(this, "Wrong username or password.",
                    "Login Failed", JOptionPane.ERROR_MESSAGE);
            }
        } catch (SQLException e) {
            DBConnection.showError(e);
        }
    }
}
