package restaurant.ui;

import java.awt.*;
import java.sql.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import restaurant.db.DBConnection;

/** Saved Orders: the list of saved orders, and the items of the order you click. */
public class SavedOrdersPanel extends JPanel implements Refreshable {

    private DefaultTableModel orderModel = Theme.model("Order ID", "Customer", "Date", "Total", "Status");
    private JTable orderTable = new JTable(orderModel);
    private DefaultTableModel itemModel = Theme.model("Food", "Price", "Quantity", "Total");
    private JTable itemTable = new JTable(itemModel);

    public SavedOrdersPanel() {
        setLayout(new BorderLayout());
        JPanel page = Theme.page();
        add(page);
        page.add(Theme.title("Saved Orders"), BorderLayout.NORTH);

        JPanel orders = new JPanel(new BorderLayout(0, 5));
        orders.setBackground(Theme.WHITE);
        orders.add(Theme.label("All saved orders (click one to see its items)"), BorderLayout.NORTH);
        orders.add(Theme.scroll(orderTable), BorderLayout.CENTER);

        JPanel items = new JPanel(new BorderLayout(0, 5));
        items.setBackground(Theme.WHITE);
        items.add(Theme.label("Items of the selected order"), BorderLayout.NORTH);
        items.add(Theme.scroll(itemTable), BorderLayout.CENTER);

        JPanel center = new JPanel(new GridLayout(2, 1, 0, 15));
        center.setBackground(Theme.WHITE);
        center.add(orders);
        center.add(items);
        page.add(center, BorderLayout.CENTER);

        // clicking an order shows its items
        orderTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                loadItems();
            }
        });
    }

    @Override
    public void refresh() {
        DBConnection.loadTable(orderModel,
            "SELECT o.id, IFNULL(c.name, 'Walk-in'), o.order_date, o.total, o.status "
            + "FROM orders o LEFT JOIN customers c ON o.customer_id = c.id ORDER BY o.id DESC");
        itemModel.setRowCount(0);
    }

    private void loadItems() {
        itemModel.setRowCount(0);
        int row = orderTable.getSelectedRow();
        if (row < 0) {
            return;
        }
        int orderId = (int) orderModel.getValueAt(row, 0);
        String sql = "SELECT food_name, price, quantity, price * quantity FROM order_items WHERE order_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, orderId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                itemModel.addRow(new Object[]{rs.getString(1), rs.getBigDecimal(2), rs.getInt(3), rs.getBigDecimal(4)});
            }
        } catch (SQLException e) {
            DBConnection.showError(e);
        }
    }
}
