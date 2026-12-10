package restaurant.ui;

import java.awt.*;
import java.util.ArrayList;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

/** Main window: sidebar on the left, pages on the right (CardLayout). */
public class MainFrame extends JFrame {

    private CardLayout cards = new CardLayout();
    private JPanel content = new JPanel(cards);
    private JPanel sidebar = new JPanel();
    private ArrayList<JButton> menuButtons = new ArrayList<>();

    public MainFrame(String username) {
        setTitle("Restaurant Management System");
        setSize(1150, 700);
        setMinimumSize(new Dimension(1000, 620));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        // Sidebar
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBackground(Theme.DARK_GREEN);
        sidebar.setPreferredSize(new Dimension(220, 0));
        sidebar.setBorder(new EmptyBorder(20, 10, 20, 10));

        JLabel logo = new JLabel("RESTAURANT");
        logo.setFont(new Font("Segoe UI", Font.BOLD, 22));
        logo.setForeground(Color.WHITE);
        logo.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel user = new JLabel("Logged in: " + username);
        user.setForeground(new Color(200, 230, 201));
        user.setAlignmentX(Component.LEFT_ALIGNMENT);
        sidebar.add(logo);
        sidebar.add(Box.createVerticalStrut(5));
        sidebar.add(user);
        sidebar.add(Box.createVerticalStrut(30));

        // Pages
        addPage("Food Management", new FoodPanel(username.equals("staff")));
        addPage("Customer Management", new CustomerPanel());
        addPage("Order Management", new OrderManagementPanel());
        addPage("Saved Orders", new SavedOrdersPanel());

        // Logout button at the bottom
        sidebar.add(Box.createVerticalGlue());
        JButton logout = createMenuButton("Logout");
        logout.addActionListener(e -> {
            int answer = JOptionPane.showConfirmDialog(this, "Do you want to logout?",
                "Logout", JOptionPane.YES_NO_OPTION);
            if (answer == JOptionPane.YES_OPTION) {
                new LoginFrame().setVisible(true);
                dispose();
            }
        });
        sidebar.add(logout);

        add(sidebar, BorderLayout.WEST);
        add(content, BorderLayout.CENTER);

        menuButtons.get(2).doClick();   // open Order Management first
    }

    private void addPage(String name, JPanel page) {
        content.add(page, name);
        JButton button = createMenuButton(name);
        menuButtons.add(button);
        button.addActionListener(e -> {
            if (page instanceof Refreshable) {
                ((Refreshable) page).refresh();   // reload fresh data from MySQL
            }
            cards.show(content, name);
            for (JButton b : menuButtons) {
                b.setBackground(Theme.DARK_GREEN);
            }
            button.setBackground(Theme.GREEN);   // highlight the active page
        });
        sidebar.add(button);
        sidebar.add(Box.createVerticalStrut(6));
    }

    private JButton createMenuButton(String text) {
        JButton b = new JButton(text);
        b.setFont(new Font("Segoe UI", Font.BOLD, 15));
        b.setForeground(Color.WHITE);
        b.setBackground(Theme.DARK_GREEN);
        b.setOpaque(true);
        b.setBorderPainted(false);
        b.setFocusPainted(false);
        b.setHorizontalAlignment(SwingConstants.LEFT);
        b.setBorder(new EmptyBorder(10, 15, 10, 15));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        b.setAlignmentX(Component.LEFT_ALIGNMENT);
        return b;
    }
}
