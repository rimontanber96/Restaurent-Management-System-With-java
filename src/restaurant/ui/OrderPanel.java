package restaurant.ui;

import java.awt.*;
import java.sql.*;
import java.util.function.Consumer;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import restaurant.db.DBConnection;

/** Order Management, tab 1: build an order with a cart and save it. */
public class OrderPanel extends JPanel implements Refreshable {

    private JComboBox<ComboItem> customerBox = new JComboBox<>();
    private JComboBox<ComboItem> foodBox = new JComboBox<>();
    private JSpinner quantitySpinner = new JSpinner(new SpinnerNumberModel(1, 1, 100, 1));
    private DefaultTableModel cartModel = Theme.model("Food", "Price", "Quantity", "Total");
    private JTable cartTable = new JTable(cartModel);
    private JLabel totalLabel = new JLabel("Order Total: 0.00");
    private Consumer<Integer> orderPlacedListener;   // called after an order is saved

    public OrderPanel() {
        setLayout(new BorderLayout());
        JPanel page = Theme.page();
        add(page);

        // ----- Top part: build a new order -----
        customerBox.setFont(Theme.NORMAL);
        foodBox.setFont(Theme.NORMAL);
        customerBox.setPreferredSize(new Dimension(180, 32));
        foodBox.setPreferredSize(new Dimension(220, 32));
        quantitySpinner.setPreferredSize(new Dimension(70, 32));
        JButton addItemButton = Theme.button("Add Item");

        JPanel selectRow = new JPanel(new FlowLayout(FlowLayout.LEFT));
        selectRow.setBackground(Theme.WHITE);
        selectRow.add(Theme.label("Customer"));
        selectRow.add(customerBox);
        selectRow.add(Theme.label("Food"));
        selectRow.add(foodBox);
        selectRow.add(Theme.label("Qty"));
        selectRow.add(quantitySpinner);
        selectRow.add(addItemButton);

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(Theme.WHITE);
        header.add(selectRow, BorderLayout.CENTER);

        totalLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
        totalLabel.setForeground(Theme.DARK_GREEN);
        JButton removeItemButton = Theme.button("Remove Item");
        JButton placeOrderButton = Theme.button("Place Order");
        JPanel cartButtons = new JPanel(new FlowLayout(FlowLayout.LEFT));
        cartButtons.setBackground(Theme.WHITE);
        cartButtons.add(removeItemButton);
        cartButtons.add(placeOrderButton);
        cartButtons.add(Box.createHorizontalStrut(20));
        cartButtons.add(totalLabel);

        JPanel newOrderPanel = new JPanel(new BorderLayout(0, 5));
        newOrderPanel.setBackground(Theme.WHITE);
        newOrderPanel.add(header, BorderLayout.NORTH);
        newOrderPanel.add(Theme.scroll(cartTable), BorderLayout.CENTER);
        newOrderPanel.add(cartButtons, BorderLayout.SOUTH);

        page.add(newOrderPanel, BorderLayout.CENTER);

        // ----- Events -----
        addItemButton.addActionListener(e -> addItemToCart());
        removeItemButton.addActionListener(e -> removeItemFromCart());
        placeOrderButton.addActionListener(e -> placeOrder());
    }

    public void setOrderPlacedListener(Consumer<Integer> listener) {
        this.orderPlacedListener = listener;
    }

    @Override
    public void refresh() {
        loadCustomers();
        loadFoods();
    }

    private void loadCustomers() {
        customerBox.removeAllItems();
        customerBox.addItem(new ComboItem(0, "Walk-in Customer"));
        try (Connection con = DBConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery("SELECT id, name FROM customers ORDER BY name")) {
            while (rs.next()) {
                customerBox.addItem(new ComboItem(rs.getInt("id"), rs.getString("name")));
            }
        } catch (SQLException e) {
            DBConnection.showError(e);
        }
    }

    private void loadFoods() {
        foodBox.removeAllItems();
        try (Connection con = DBConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery("SELECT id, name, price FROM foods ORDER BY name")) {
            while (rs.next()) {
                String text = rs.getString("name") + " - " + rs.getBigDecimal("price");
                foodBox.addItem(new ComboItem(rs.getInt("id"), text));
            }
        } catch (SQLException e) {
            DBConnection.showError(e);
        }
    }

    private void addItemToCart() {
        ComboItem food = (ComboItem) foodBox.getSelectedItem();
        if (food == null) {
            JOptionPane.showMessageDialog(this, "Please add some foods first.");
            return;
        }
        int quantity = (int) quantitySpinner.getValue();

        // get the real name and price of the food from the database
        String sql = "SELECT name, price FROM foods WHERE id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, food.getId());
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                double price = rs.getDouble("price");
                cartModel.addRow(new Object[]{rs.getString("name"), price, quantity, price * quantity});
                updateTotal();
            }
        } catch (SQLException e) {
            DBConnection.showError(e);
        }
    }

    private void removeItemFromCart() {
        int row = cartTable.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Select an item in the cart first.");
            return;
        }
        cartModel.removeRow(row);
        updateTotal();
    }

    private double getCartTotal() {
        double total = 0;
        for (int i = 0; i < cartModel.getRowCount(); i++) {
            total += (double) cartModel.getValueAt(i, 3);
        }
        return total;
    }

    private void updateTotal() {
        totalLabel.setText(String.format("Order Total: %.2f", getCartTotal()));
    }

    private void placeOrder() {
        if (cartModel.getRowCount() == 0) {
            JOptionPane.showMessageDialog(this, "The cart is empty. Add some items first.");
            return;
        }
        ComboItem customer = (ComboItem) customerBox.getSelectedItem();
        Connection con = null;
        try {
            con = DBConnection.getConnection();
            con.setAutoCommit(false);   // save everything together, or nothing

            // 1) save the order
            PreparedStatement orderStmt = con.prepareStatement(
                "INSERT INTO orders(customer_id, total) VALUES (?, ?)", Statement.RETURN_GENERATED_KEYS);
            if (customer.getId() == 0) {
                orderStmt.setNull(1, Types.INTEGER);   // walk-in customer
            } else {
                orderStmt.setInt(1, customer.getId());
            }
            orderStmt.setDouble(2, getCartTotal());
            orderStmt.executeUpdate();
            ResultSet keys = orderStmt.getGeneratedKeys();
            keys.next();
            int orderId = keys.getInt(1);

            // 2) save each item of the cart
            PreparedStatement itemStmt = con.prepareStatement(
                "INSERT INTO order_items(order_id, food_name, price, quantity) VALUES (?, ?, ?, ?)");
            for (int i = 0; i < cartModel.getRowCount(); i++) {
                itemStmt.setInt(1, orderId);
                itemStmt.setString(2, (String) cartModel.getValueAt(i, 0));
                itemStmt.setDouble(3, (double) cartModel.getValueAt(i, 1));
                itemStmt.setInt(4, (int) cartModel.getValueAt(i, 2));
                itemStmt.executeUpdate();
            }
            con.commit();

            JOptionPane.showMessageDialog(this, "Order #" + orderId + " saved successfully.\nNow take the payment in the Billing tab.");
            cartModel.setRowCount(0);
            updateTotal();
            if (orderPlacedListener != null) {
                orderPlacedListener.accept(orderId);   // opens the Billing tab
            }
        } catch (SQLException e) {
            try {
                if (con != null) {
                    con.rollback();   // undo if something went wrong
                }
            } catch (SQLException ignored) {
            }
            DBConnection.showError(e);
        } finally {
            try {
                if (con != null) {
                    con.close();
                }
            } catch (SQLException ignored) {
            }
        }
    }
}
