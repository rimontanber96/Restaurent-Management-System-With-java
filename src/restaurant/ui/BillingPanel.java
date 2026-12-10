package restaurant.ui;

import java.awt.*;
import java.awt.print.PrinterException;
import java.sql.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import restaurant.db.DBConnection;

/** Billing (inside Order Management): discount in %, tax, pay and print. */
public class BillingPanel extends JPanel implements Refreshable {

    private static final double TAX_RATE = 0.05;   // 5% tax (calculated after the discount)

    private DefaultTableModel pendingModel = Theme.model("Order ID", "Customer", "Total");
    private JTable pendingTable = new JTable(pendingModel);
    private JTextArea billArea = new JTextArea();
    private JTextField discountField = Theme.field();   // discount percentage, 0 - 100

    // values of the bill that is currently shown
    private int currentOrderId = -1;
    private double subtotal, discountPercent, discount, tax, total;

    public BillingPanel() {
        setLayout(new BorderLayout());
        JPanel page = Theme.page();
        add(page);

        // Left: unpaid orders
        JPanel left = new JPanel(new BorderLayout(0, 8));
        left.setBackground(Theme.WHITE);
        left.add(Theme.label("Unpaid Orders (select one)"), BorderLayout.NORTH);
        left.add(Theme.scroll(pendingTable), BorderLayout.CENTER);
        left.setPreferredSize(new Dimension(330, 0));

        // Right: the bill
        billArea.setEditable(false);
        billArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 14));
        billArea.setMargin(new Insets(15, 15, 15, 15));
        JScrollPane billScroll = new JScrollPane(billArea);
        billScroll.setBorder(BorderFactory.createLineBorder(Theme.GREEN));

        // Bottom: discount percentage + buttons
        discountField.setPreferredSize(new Dimension(80, 32));
        discountField.setText("0");
        JButton applyButton = Theme.button("Apply Discount");
        JButton payButton = Theme.button("Pay & Save Bill");
        JButton printButton = Theme.button("Print");

        JPanel row1 = new JPanel(new FlowLayout(FlowLayout.LEFT));
        row1.setBackground(Theme.WHITE);
        row1.add(Theme.label("Discount (%):"));
        row1.add(discountField);
        row1.add(applyButton);

        JPanel row2 = new JPanel(new FlowLayout(FlowLayout.LEFT));
        row2.setBackground(Theme.WHITE);
        row2.add(payButton);
        row2.add(printButton);

        JPanel bottom = new JPanel(new GridLayout(2, 1));
        bottom.setBackground(Theme.WHITE);
        bottom.add(row1);
        bottom.add(row2);

        JPanel right = new JPanel(new BorderLayout(0, 8));
        right.setBackground(Theme.WHITE);
        right.add(Theme.label("Bill"), BorderLayout.NORTH);
        right.add(billScroll, BorderLayout.CENTER);
        right.add(bottom, BorderLayout.SOUTH);

        page.add(left, BorderLayout.WEST);
        page.add(right, BorderLayout.CENTER);

        // Events
        pendingTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && pendingTable.getSelectedRow() >= 0) {
                discountField.setText("0");
                showBill();
            }
        });
        applyButton.addActionListener(e -> showBill());
        payButton.addActionListener(e -> payBill());
        printButton.addActionListener(e -> printBill());
    }

    @Override
    public void refresh() {
        DBConnection.loadTable(pendingModel,
            "SELECT o.id, IFNULL(c.name, 'Walk-in'), o.total FROM orders o "
            + "LEFT JOIN customers c ON o.customer_id = c.id "
            + "WHERE o.status = 'Pending' ORDER BY o.id");
        billArea.setText("");
        currentOrderId = -1;
    }

    /** Selects an unpaid order in the list (used right after an order is saved). */
    public void selectOrder(int orderId) {
        for (int i = 0; i < pendingModel.getRowCount(); i++) {
            if ((int) pendingModel.getValueAt(i, 0) == orderId) {
                pendingTable.setRowSelectionInterval(i, i);   // this shows the bill
                return;
            }
        }
    }

    private static double round2(double value) {
        return Math.round(value * 100.0) / 100.0;
    }

    private static String percentText(double percent) {
        return percent == Math.rint(percent) ? String.valueOf((int) percent) : String.valueOf(percent);
    }

    /** Reads the order from the database and writes the bill text. Returns false if something is wrong. */
    private boolean showBill() {
        int row = pendingTable.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Select an unpaid order first.");
            return false;
        }
        int orderId = (int) pendingModel.getValueAt(row, 0);
        String customerName = String.valueOf(pendingModel.getValueAt(row, 1));

        double percent;
        try {
            percent = Double.parseDouble(discountField.getText().trim());
            if (percent < 0 || percent > 100) {
                throw new NumberFormatException();
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Discount must be a percentage between 0 and 100.");
            return false;
        }

        StringBuilder text = new StringBuilder();
        text.append("========== RESTAURANT BILL ==========\n");
        text.append("Order No : ").append(orderId).append("\n");
        text.append("Customer : ").append(customerName).append("\n");
        text.append("-------------------------------------\n");
        text.append(String.format("%-16s %5s %6s %7s\n", "Item", "Qty", "Price", "Total"));

        double sum = 0;
        String sql = "SELECT food_name, price, quantity FROM order_items WHERE order_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, orderId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                double lineTotal = rs.getDouble("price") * rs.getInt("quantity");
                sum += lineTotal;
                String name = rs.getString("food_name");
                if (name.length() > 16) {
                    name = name.substring(0, 16);
                }
                text.append(String.format("%-16s %5d %6.2f %7.2f\n",
                    name, rs.getInt("quantity"), rs.getDouble("price"), lineTotal));
            }
        } catch (SQLException e) {
            DBConnection.showError(e);
            return false;
        }

        // discount first, then tax on the reduced amount
        currentOrderId = orderId;
        subtotal = round2(sum);
        discountPercent = percent;
        discount = round2(subtotal * percent / 100.0);
        double afterDiscount = round2(subtotal - discount);
        tax = round2(afterDiscount * TAX_RATE);
        total = round2(afterDiscount + tax);

        text.append("-------------------------------------\n");
        text.append(String.format("%-19s: %10.2f\n", "Subtotal", subtotal));
        text.append(String.format("%-19s: %10.2f\n", "Discount (" + percentText(percent) + "%)", discount));
        text.append(String.format("%-19s: %10.2f\n", "After discount", afterDiscount));
        text.append(String.format("%-19s: %10.2f\n", "Tax (5%)", tax));
        text.append(String.format("%-19s: %10.2f\n", "TOTAL TO PAY", total));
        text.append("=====================================\n");
        text.append("        Thank you! Visit again.\n");
        billArea.setText(text.toString());
        return true;
    }

    /** Saves the bill and marks the order as Paid. */
    private void payBill() {
        if (pendingTable.getSelectedRow() < 0) {
            JOptionPane.showMessageDialog(this, "Select an unpaid order first.");
            return;
        }
        if (!showBill()) {   // make sure the numbers match the percentage in the box
            return;
        }
        try (Connection con = DBConnection.getConnection()) {
            con.setAutoCommit(false);   // save the bill and the status together, or nothing
            try {
                PreparedStatement billStmt = con.prepareStatement(
                    "INSERT INTO bills(order_id, subtotal, tax, discount, discount_percent, total) "
                    + "VALUES (?, ?, ?, ?, ?, ?)");
                billStmt.setInt(1, currentOrderId);
                billStmt.setDouble(2, subtotal);
                billStmt.setDouble(3, tax);
                billStmt.setDouble(4, discount);
                billStmt.setDouble(5, discountPercent);
                billStmt.setDouble(6, total);
                billStmt.executeUpdate();

                PreparedStatement orderStmt = con.prepareStatement(
                    "UPDATE orders SET status = 'Paid' WHERE id = ?");
                orderStmt.setInt(1, currentOrderId);
                orderStmt.executeUpdate();
                con.commit();
            } catch (SQLException e) {
                con.rollback();
                throw e;
            }

            JOptionPane.showMessageDialog(this, String.format("Payment received: %.2f\nBill saved.", total));
            String paidBill = billArea.getText();
            refresh();
            billArea.setText(paidBill + "\n          *** PAID ***");   // keep the paid bill on screen for printing
        } catch (SQLException e) {
            DBConnection.showError(e);
        }
    }

    private void printBill() {
        if (billArea.getText().isEmpty()) {
            JOptionPane.showMessageDialog(this, "There is no bill to print.");
            return;
        }
        try {
            billArea.print();
        } catch (PrinterException e) {
            JOptionPane.showMessageDialog(this, "Printing failed: " + e.getMessage());
        }
    }
}
