package restaurant.ui;

import java.awt.*;
import java.sql.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import restaurant.db.DBConnection;

/** Feature 5: Customer Management (Add, Update, Delete, Search). */
public class CustomerPanel extends JPanel implements Refreshable {

    private JTextField nameField = Theme.field();
    private JTextField phoneField = Theme.field();
    private JTextField addressField = Theme.field();
    private JTextField searchField = Theme.field();
    private DefaultTableModel model = Theme.model("ID", "Name", "Phone", "Address");
    private JTable table = new JTable(model);
    private int selectedId = -1;

    public CustomerPanel() {
        setLayout(new BorderLayout());
        JPanel page = Theme.page();
        add(page);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(Theme.WHITE);
        Theme.addFormRow(form, 0, "Name", nameField);
        Theme.addFormRow(form, 1, "Phone", phoneField);
        Theme.addFormRow(form, 2, "Address", addressField);

        JButton addButton = Theme.button("Add");
        JButton updateButton = Theme.button("Update");
        JButton deleteButton = Theme.button("Delete");
        JButton clearButton = Theme.button("Clear");
        JButton searchButton = Theme.button("Search");
        searchField.setPreferredSize(new Dimension(160, 32));

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT));
        buttons.setBackground(Theme.WHITE);
        buttons.add(addButton);
        buttons.add(updateButton);
        buttons.add(deleteButton);
        buttons.add(clearButton);
        buttons.add(Box.createHorizontalStrut(30));
        buttons.add(searchField);
        buttons.add(searchButton);

        JPanel top = new JPanel(new BorderLayout());
        top.setBackground(Theme.WHITE);
        top.add(Theme.title("Customer Management"), BorderLayout.NORTH);
        top.add(form, BorderLayout.CENTER);
        top.add(buttons, BorderLayout.SOUTH);

        page.add(top, BorderLayout.NORTH);
        page.add(Theme.scroll(table), BorderLayout.CENTER);

        addButton.addActionListener(e -> addCustomer());
        updateButton.addActionListener(e -> updateCustomer());
        deleteButton.addActionListener(e -> deleteCustomer());
        clearButton.addActionListener(e -> clearForm());
        searchButton.addActionListener(e -> searchCustomer());
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && table.getSelectedRow() >= 0) {
                fillFormFromTable();
            }
        });
    }

    @Override
    public void refresh() {
        DBConnection.loadTable(model, "SELECT id, name, phone, address FROM customers ORDER BY id");
    }

    private void fillFormFromTable() {
        int row = table.getSelectedRow();
        selectedId = (int) model.getValueAt(row, 0);
        nameField.setText(String.valueOf(model.getValueAt(row, 1)));
        phoneField.setText(model.getValueAt(row, 2) == null ? "" : model.getValueAt(row, 2).toString());
        addressField.setText(model.getValueAt(row, 3) == null ? "" : model.getValueAt(row, 3).toString());
    }

    private void clearForm() {
        nameField.setText("");
        phoneField.setText("");
        addressField.setText("");
        searchField.setText("");
        selectedId = -1;
        table.clearSelection();
    }

    private boolean checkForm() {
        if (nameField.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter the customer name.");
            return false;
        }
        return true;
    }

    private void addCustomer() {
        if (!checkForm()) {
            return;
        }
        String sql = "INSERT INTO customers(name, phone, address) VALUES (?, ?, ?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, nameField.getText().trim());
            ps.setString(2, phoneField.getText().trim());
            ps.setString(3, addressField.getText().trim());
            ps.executeUpdate();
            JOptionPane.showMessageDialog(this, "Customer added successfully.");
            clearForm();
            refresh();
        } catch (SQLException e) {
            DBConnection.showError(e);
        }
    }

    private void updateCustomer() {
        if (selectedId == -1) {
            JOptionPane.showMessageDialog(this, "Please select a customer from the table first.");
            return;
        }
        if (!checkForm()) {
            return;
        }
        String sql = "UPDATE customers SET name = ?, phone = ?, address = ? WHERE id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, nameField.getText().trim());
            ps.setString(2, phoneField.getText().trim());
            ps.setString(3, addressField.getText().trim());
            ps.setInt(4, selectedId);
            ps.executeUpdate();
            JOptionPane.showMessageDialog(this, "Customer updated successfully.");
            clearForm();
            refresh();
        } catch (SQLException e) {
            DBConnection.showError(e);
        }
    }

    private void deleteCustomer() {
        if (selectedId == -1) {
            JOptionPane.showMessageDialog(this, "Please select a customer from the table first.");
            return;
        }
        int answer = JOptionPane.showConfirmDialog(this, "Delete this customer?",
            "Confirm", JOptionPane.YES_NO_OPTION);
        if (answer != JOptionPane.YES_OPTION) {
            return;
        }
        String sql = "DELETE FROM customers WHERE id = ?";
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

    private void searchCustomer() {
        String word = searchField.getText().trim().replace("'", "");   // remove quotes for safety
        DBConnection.loadTable(model, "SELECT id, name, phone, address FROM customers "
            + "WHERE name LIKE '%" + word + "%' OR phone LIKE '%" + word + "%' ORDER BY id");
    }
}
