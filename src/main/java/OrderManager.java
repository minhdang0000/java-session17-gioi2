import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class OrderManager {
    private final String url = "jdbc:postgresql://localhost:5432/shop";
    private final String user = "postgres";
    private final String password = "1234";

    private Connection getConnection() throws SQLException {
        return DriverManager.getConnection(url, user, password);
    }

    public void addProduct(Product product) {
        String checkSql = "SELECT COUNT(*) FROM products WHERE name = ?";
        String insertSql = "INSERT INTO products (name, price) VALUES (?, ?)";
        try (Connection conn = getConnection();
             PreparedStatement checkStmt = conn.prepareStatement(checkSql);
             PreparedStatement insertStmt = conn.prepareStatement(insertSql)) {

            checkStmt.setString(1, product.getName());
            try (ResultSet rs = checkStmt.executeQuery()) {
                if (rs.next() && rs.getInt(1) > 0) {
                    System.out.println("Lỗi: Tên sản phẩm đã tồn tại!");
                    return;
                }
            }

            insertStmt.setString(1, product.getName());
            insertStmt.setDouble(2, product.getPrice());
            insertStmt.executeUpdate();
            System.out.println("Thêm sản phẩm thành công!");
        } catch (SQLException e) {
            System.out.println("Lỗi database: " + e.getMessage());
        }
    }

    public void updateCustomer(int customerId, Customer customer) {
        String checkSql = "SELECT COUNT(*) FROM customers WHERE id = ?";
        String updateSql = "UPDATE customers SET name = ?, email = ? WHERE id = ?";
        try (Connection conn = getConnection();
             PreparedStatement checkStmt = conn.prepareStatement(checkSql);
             PreparedStatement updateStmt = conn.prepareStatement(updateSql)) {

            checkStmt.setInt(1, customerId);
            try (ResultSet rs = checkStmt.executeQuery()) {
                if (rs.next() && rs.getInt(1) == 0) {
                    System.out.println("Lỗi: Khách hàng không tồn tại!");
                    return;
                }
            }

            updateStmt.setString(1, customer.getName());
            updateStmt.setString(2, customer.getEmail());
            updateStmt.setInt(3, customerId);
            updateStmt.executeUpdate();
            System.out.println("Cập nhật khách hàng thành công!");
        } catch (SQLException e) {
            System.out.println("Lỗi database: " + e.getMessage());
        }
    }

    public void createOrder(Order order) {
        String insertSql = "INSERT INTO orders (customer_id, order_date, total_amount) VALUES (?, ?, ?)";
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(insertSql)) {

            stmt.setInt(1, order.getCustomerId());
            stmt.setDate(2, Date.valueOf(order.getOrderDate()));
            stmt.setDouble(3, order.getTotalAmount());
            stmt.executeUpdate();
            System.out.println("Tạo đơn hàng thành công!");
        } catch (SQLException e) {
            System.out.println("Lỗi database: " + e.getMessage());
        }
    }

    public void listAllOrders() {
        String sql = "SELECT o.id, c.name AS customer_name, o.order_date, o.total_amount " +
                "FROM orders o JOIN customers c ON o.customer_id = c.id";
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                System.out.println("ID Đơn: " + rs.getInt("id") +
                        " | Khách hàng: " + rs.getString("customer_name") +
                        " | Ngày đặt: " + rs.getDate("order_date") +
                        " | Tổng tiền: " + rs.getDouble("total_amount"));
            }
        } catch (SQLException e) {
            System.out.println("Lỗi database: " + e.getMessage());
        }
    }

    public List<Order> getOrdersByCustomer(int customerId) {
        List<Order> orders = new ArrayList<>();
        String sql = "SELECT * FROM orders WHERE customer_id = ?";
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, customerId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    Order order = new Order(
                            rs.getInt("id"),
                            rs.getInt("customer_id"),
                            rs.getDate("order_date").toLocalDate(),
                            rs.getDouble("total_amount")
                    );
                    orders.add(order);
                }
            }
        } catch (SQLException e) {
            System.out.println("Lỗi database: " + e.getMessage());
        }
        return orders;
    }

    public Product getProductById(int id) {
        String sql = "SELECT * FROM products WHERE id = ?";
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return new Product(rs.getInt("id"), rs.getString("name"), rs.getDouble("price"));
                }
            }
        } catch (SQLException e) {
            System.out.println("Lỗi database: " + e.getMessage());
        }
        return null;
    }

    public void addCustomer(Customer customer) {
        String sql = "INSERT INTO customers (name, email) VALUES (?, ?)";
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, customer.getName());
            stmt.setString(2, customer.getEmail());
            stmt.executeUpdate();
            System.out.println("Thêm khách hàng thành công!");
        } catch (SQLException e) {
            System.out.println("Lỗi database: " + e.getMessage());
        }
    }
}