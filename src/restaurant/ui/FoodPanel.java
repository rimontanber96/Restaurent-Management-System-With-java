package restaurant.ui;

import java.awt.*;
import java.sql.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import restaurant.db.DBConnection;

/** Feature 3: Food Management (Add, Update, Delete). */
public class FoodPanel extends JPanel implements Refreshable {

    private JTextField nameField = Theme.field();
    private JTextField categoryField = Theme.field();
    private JTextField priceField = Theme.field();
    private DefaultTableModel model = Theme.model("ID", "Name", "Category", "Price");
    private JTable table = new JTable(model);
    private int selectedId = -1;   // id of the food chosen in the table

    public FoodPanel(boolean isStaff) {
        setLayout(new BorderLayout());
        JPanel page = Theme.page();
        add(page);

        // Form
        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(Theme.WHITE);
        Theme.addFormRow(form, 0, "Food Name", nameField);
        Theme.addFormRow(form, 1, "Category", categoryField);
        Theme.addFormRow(form, 2, "Price", priceField);

        // Buttons
        JButton addButton = Theme.button("Add");
        JButton updateButton = Theme.button("Update");
        JButton deleteButton = Theme.button("Delete");
        JButton clearButton = Theme.button("Clear");
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT));
        buttons.setBackground(Theme.WHITE);
        if (!isStaff) {              // staff cannot add food
            buttons.add(addButton);
        }
        buttons.add(updateButton);
        buttons.add(deleteButton);
        buttons.add(clearButton);

        JPanel top = new JPanel(new BorderLayout());
        top.setBackground(Theme.WHITE);
        top.add(Theme.title("Food Management"), BorderLayout.NORTH);
        top.add(form, BorderLayout.CENTER);
        top.add(buttons, BorderLayout.SOUTH);

        page.add(top, BorderLayout.NORTH);
        page.add(Theme.scroll(table), BorderLayout.CENTER);

        // Events
        addButton.addActionListener(e -> addFood());
        updateButton.addActionListener(e -> updateFood());
        deleteButton.addActionListener(e -> deleteFood());
        clearButton.addActionListener(e -> clearForm());
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && table.getSelectedRow() >= 0) {
                fillFormFromTable();
            }
        });
    }

    @Override
    public void refresh() {
        DBConnection.loadTable(model, "SELECT id, name, category, price FROM foods ORDER BY id");
    }

    private void fillFormFromTable() {
        int row = table.getSelectedRow();
        selectedId = (int) model.getValueAt(row, 0);
        nameField.setText(String.valueOf(model.getValueAt(row, 1)));
        categoryField.setText(String.valueOf(model.getValueAt(row, 2)));
        priceField.setText(String.valueOf(model.getValueAt(row, 3)));
    }

    private void clearForm() {
        nameField.setText("");
        categoryField.setText("");
        priceField.setText("");
        selectedId = -1;
        table.clearSelection();
    }

    /** Checks the form. Returns the price, or -1 if something is wrong. */
    private double checkForm() {
        if (nameField.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter the food name.");
            return -1;
        }
        try {
            double price = Double.parseDouble(priceField.getText().trim());
            if (price <= 0) {
                throw new NumberFormatException();
            }
            return price;
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Price must be a number greater than 0.");
            return -1;
        }
    }

    private void addFood() {
        double price = checkForm();
        if (price < 0) {
            return;
        }
        String sql = "INSERT INTO foods(name, category, price) VALUES (?, ?, ?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, nameField.getText().trim());
            ps.setString(2, categoryField.getText().trim());
            ps.setDouble(3, price);
            ps.executeUpdate();
            JOptionPane.showMessageDialog(this, "Food added successfully.");
            clearForm();
            refresh();
        } catch (SQLException e) {
            DBConnection.showError(e);
        }
    }

    private void updateFood() {
        if (selectedId == -1) {
            JOptionPane.showMessageDialog(this, "Please select a food from the table first.");
            return;
        }
        double price = checkForm();
        if (price < 0) {
            return;
        }
        String sql = "UPDATE foods SET name = ?, category = ?, price = ? WHERE id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, nameField.getText().trim());
            ps.setString(2, categoryField.getText().trim());
            ps.setDouble(3, price);
            ps.setInt(4, selectedId);
            ps.executeUpdate();
            JOptionPane.showMessageDialog(this, "Food updated successfully.");
            clearForm();
            refresh();
        } catch (SQLException e) {
            DBConnection.showError(e);
        }
    }

    private void deleteFood() {
        if (selectedId == -1) {
            JOptionPane.showMessageDialog(this, "Please select a food from the table first.");
            return;
        }
        int answer = JOptionPane.showConfirmDialog(this, "Delete this food?",
            "Confirm", JOptionPane.YES_NO_OPTION);
        if (answer != JOptionPane.YES_OPTION) {
            return;
        }
        String sql = "DELETE FROM foods WHERE id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, selectedId);
            ps.executeUpdate();
            clearForm();
            refresh();
        } catch (SQLException e) {
            DBConnection.showError(e);
        }
    }
}
