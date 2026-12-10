package restaurant.db;

import java.sql.*;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;

/** Handles the MySQL connection and creates the tables. */
public class DBConnection {

    // ---- Change these 2 lines to match your MySQL ----
    private static final String USER = "root";
    private static final String PASSWORD = "";
    // --------------------------------------------------
    private static final String URL =
        "jdbc:mysql://localhost:3306/restaurant_db?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true";

    /** Opens a new connection to the database. */
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    /** Creates all tables (only if they do not exist) and adds starter data. */
    public static void createTables() throws SQLException {
        try (Connection con = getConnection(); Statement st = con.createStatement()) {
            st.execute("CREATE TABLE IF NOT EXISTS users ("
                + "id INT AUTO_INCREMENT PRIMARY KEY, username VARCHAR(50) UNIQUE NOT NULL, "
                + "password VARCHAR(50) NOT NULL)");
            st.execute("CREATE TABLE IF NOT EXISTS foods ("
                + "id INT AUTO_INCREMENT PRIMARY KEY, name VARCHAR(100) NOT NULL, "
                + "category VARCHAR(50), price DECIMAL(10,2) NOT NULL)");
            st.execute("CREATE TABLE IF NOT EXISTS customers ("
                + "id INT AUTO_INCREMENT PRIMARY KEY, name VARCHAR(100) NOT NULL, "
                + "phone VARCHAR(20), address VARCHAR(200))");
            st.execute("CREATE TABLE IF NOT EXISTS orders ("
                + "id INT AUTO_INCREMENT PRIMARY KEY, customer_id INT NULL, "
                + "order_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP, total DECIMAL(10,2) NOT NULL, "
                + "status VARCHAR(20) DEFAULT 'Pending', "
                + "FOREIGN KEY (customer_id) REFERENCES customers(id) ON DELETE SET NULL)");
            st.execute("CREATE TABLE IF NOT EXISTS order_items ("
                + "id INT AUTO_INCREMENT PRIMARY KEY, order_id INT NOT NULL, "
                + "food_name VARCHAR(100), price DECIMAL(10,2), quantity INT, "
                + "FOREIGN KEY (order_id) REFERENCES orders(id) ON DELETE CASCADE)");
            st.execute("CREATE TABLE IF NOT EXISTS bills ("
                + "id INT AUTO_INCREMENT PRIMARY KEY, order_id INT NOT NULL, "
                + "subtotal DECIMAL(10,2), tax DECIMAL(10,2), discount DECIMAL(10,2), "
                + "discount_percent DECIMAL(5,2) DEFAULT 0, "
                + "total DECIMAL(10,2), bill_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP, "
                + "FOREIGN KEY (order_id) REFERENCES orders(id) ON DELETE CASCADE)");

            // old databases: add the discount percentage column
            addColumnIfMissing(con, "bills", "discount_percent", "DECIMAL(5,2) DEFAULT 0");

            // login account: javaproject / 123456
            ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM users");
            rs.next();
            if (rs.getInt(1) == 0) {
                st.execute("INSERT INTO users(username, password) VALUES ('javaproject', '123456')");
            }
            // staff account: staff / 123456 (INSERT IGNORE = add only if it is not there)
            st.execute("INSERT IGNORE INTO users(username, password) VALUES ('staff', '123456')");
            // sample foods so the app is not empty
            rs = st.executeQuery("SELECT COUNT(*) FROM foods");
            rs.next();
            if (rs.getInt(1) == 0) {
                st.execute("INSERT INTO foods(name, category, price) VALUES "
                    + "('Chicken Burger','Fast Food',5.50),('Beef Pizza','Fast Food',9.00),"
                    + "('Chicken Biryani','Main Dish',7.25),('Caesar Salad','Starter',4.00),"
                    + "('Orange Juice','Drinks',2.50),('Chocolate Cake','Dessert',3.75)");
            }
        }
    }

    /** Adds a column to a table only if it does not exist yet. */
    private static void addColumnIfMissing(Connection con, String table, String column, String definition)
            throws SQLException {
        try (ResultSet rs = con.getMetaData().getColumns(con.getCatalog(), null, table, column)) {
            if (rs.next()) {
                return;
            }
        }
        try (Statement st = con.createStatement()) {
            st.execute("ALTER TABLE " + table + " ADD COLUMN " + column + " " + definition);
        }
    }

    /** Runs a SELECT query and puts the rows into a table model. */
    public static void loadTable(DefaultTableModel model, String sql) {
        model.setRowCount(0);
        try (Connection con = getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            int columns = rs.getMetaData().getColumnCount();
            while (rs.next()) {
                Object[] row = new Object[columns];
                for (int i = 0; i < columns; i++) {
                    row[i] = rs.getObject(i + 1);
                }
                model.addRow(row);
            }
        } catch (SQLException e) {
            showError(e);
        }
    }

    public static void showError(Exception e) {
        JOptionPane.showMessageDialog(null, "Database error: " + e.getMessage(),
            "Error", JOptionPane.ERROR_MESSAGE);
    }
}
