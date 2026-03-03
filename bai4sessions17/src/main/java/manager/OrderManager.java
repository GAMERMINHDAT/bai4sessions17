package manager;

import entity.*;
import util.DatabaseConnection;

import java.math.BigDecimal;
import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class OrderManager {

    // ==================== PRODUCT METHODS ====================

    // Thêm sản phẩm mới (kiểm tra tên trùng)
    public void addProduct(Product product) {
        if (isProductNameExists(product.getName())) {
            System.out.println("Tên sản phẩm đã tồn tại!");
            return;
        }

        String sql = "INSERT INTO products (name, price) VALUES (?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, product.getName());
            pstmt.setBigDecimal(2, product.getPrice());

            int rowsAffected = pstmt.executeUpdate();
            if (rowsAffected > 0) {
                System.out.println("Thêm sản phẩm thành công!");
            }

        } catch (SQLException e) {
            System.out.println("Lỗi khi thêm sản phẩm: " + e.getMessage());
        }
    }

    private boolean isProductNameExists(String name) {
        String sql = "SELECT COUNT(*) FROM products WHERE name = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, name);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                return rs.getInt(1) > 0;
            }

        } catch (SQLException e) {
            System.out.println("Lỗi khi kiểm tra sản phẩm: " + e.getMessage());
        }

        return false;
    }

    public List<Product> getAllProducts() {
        List<Product> products = new ArrayList<>();
        String sql = "SELECT * FROM products ORDER BY id";

        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                Product product = new Product(
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getBigDecimal("price")
                );
                products.add(product);
            }

        } catch (SQLException e) {
            System.out.println("Lỗi khi lấy danh sách sản phẩm: " + e.getMessage());
        }

        return products;
    }

    public Product getProductById(int id) {
        String sql = "SELECT * FROM products WHERE id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, id);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                return new Product(
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getBigDecimal("price")
                );
            }

        } catch (SQLException e) {
            System.out.println("Lỗi khi lấy thông tin sản phẩm: " + e.getMessage());
        }

        return null;
    }

    // ==================== CUSTOMER METHODS ====================

    // Cập nhật thông tin khách hàng
    public void updateCustomer(int customerId, Customer customer) {
        if (!isCustomerExists(customerId)) {
            System.out.println("Không tìm thấy khách hàng với ID: " + customerId);
            return;
        }

        if (isEmailExistsForOtherCustomer(customer.getEmail(), customerId)) {
            System.out.println("Email đã được sử dụng bởi khách hàng khác!");
            return;
        }

        String sql = "UPDATE customers SET name = ?, email = ? WHERE id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, customer.getName());
            pstmt.setString(2, customer.getEmail());
            pstmt.setInt(3, customerId);

            int rowsAffected = pstmt.executeUpdate();
            if (rowsAffected > 0) {
                System.out.println("Cập nhật thông tin khách hàng thành công!");
            }

        } catch (SQLException e) {
            System.out.println("Lỗi khi cập nhật khách hàng: " + e.getMessage());
        }
    }

    private boolean isCustomerExists(int id) {
        String sql = "SELECT COUNT(*) FROM customers WHERE id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, id);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                return rs.getInt(1) > 0;
            }

        } catch (SQLException e) {
            System.out.println("Lỗi khi kiểm tra khách hàng: " + e.getMessage());
        }

        return false;
    }

    private boolean isEmailExistsForOtherCustomer(String email, int customerId) {
        String sql = "SELECT COUNT(*) FROM customers WHERE email = ? AND id != ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, email);
            pstmt.setInt(2, customerId);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                return rs.getInt(1) > 0;
            }

        } catch (SQLException e) {
            System.out.println("Lỗi khi kiểm tra email: " + e.getMessage());
        }

        return false;
    }

    public List<Customer> getAllCustomers() {
        List<Customer> customers = new ArrayList<>();
        String sql = "SELECT * FROM customers ORDER BY id";

        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                Customer customer = new Customer(
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getString("email")
                );
                customers.add(customer);
            }

        } catch (SQLException e) {
            System.out.println("Lỗi khi lấy danh sách khách hàng: " + e.getMessage());
        }

        return customers;
    }

    // ==================== ORDER METHODS ====================

    // Tạo đơn hàng mới
    public void createOrder(Order order, List<OrderDetail> orderDetails) {
        if (!isCustomerExists(order.getCustomerId())) {
            System.out.println("Khách hàng không tồn tại!");
            return;
        }

        Connection conn = null;
        try {
            conn = DatabaseConnection.getConnection();
            conn.setAutoCommit(false); // Bắt đầu transaction

            // 1. Tính tổng tiền
            BigDecimal totalAmount = calculateTotalAmount(orderDetails);
            order.setTotalAmount(totalAmount);
            order.setOrderDate(LocalDate.now());

            // 2. Thêm vào bảng orders
            String orderSql = "INSERT INTO orders (customer_id, order_date, total_amount) VALUES (?, ?, ?)";
            PreparedStatement orderStmt = conn.prepareStatement(orderSql, Statement.RETURN_GENERATED_KEYS);
            orderStmt.setInt(1, order.getCustomerId());
            orderStmt.setDate(2, Date.valueOf(order.getOrderDate()));
            orderStmt.setBigDecimal(3, order.getTotalAmount());

            orderStmt.executeUpdate();

            // Lấy ID của đơn hàng vừa tạo
            ResultSet generatedKeys = orderStmt.getGeneratedKeys();
            int orderId = -1;
            if (generatedKeys.next()) {
                orderId = generatedKeys.getInt(1);
            }

            // 3. Thêm chi tiết đơn hàng
            String detailSql = "INSERT INTO order_details (order_id, product_id, quantity, price) VALUES (?, ?, ?, ?)";
            PreparedStatement detailStmt = conn.prepareStatement(detailSql);

            for (OrderDetail detail : orderDetails) {
                detailStmt.setInt(1, orderId);
                detailStmt.setInt(2, detail.getProductId());
                detailStmt.setInt(3, detail.getQuantity());
                detailStmt.setBigDecimal(4, detail.getPrice());
                detailStmt.addBatch();
            }

            detailStmt.executeBatch();

            conn.commit(); // Hoàn tất transaction
            System.out.println("Tạo đơn hàng thành công! Mã đơn hàng: " + orderId);
            System.out.println("Tổng tiền: " + totalAmount);

        } catch (SQLException e) {
            System.out.println("Lỗi khi tạo đơn hàng: " + e.getMessage());
            if (conn != null) {
                try {
                    conn.rollback(); // Rollback nếu có lỗi
                } catch (SQLException ex) {
                    System.out.println("Lỗi khi rollback: " + ex.getMessage());
                }
            }
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                    conn.close();
                } catch (SQLException e) {
                    System.out.println("Lỗi khi đóng kết nối: " + e.getMessage());
                }
            }
        }
    }

    private BigDecimal calculateTotalAmount(List<OrderDetail> orderDetails) {
        BigDecimal total = BigDecimal.ZERO;
        for (OrderDetail detail : orderDetails) {
            BigDecimal itemTotal = detail.getPrice().multiply(new BigDecimal(detail.getQuantity()));
            total = total.add(itemTotal);
        }
        return total;
    }

    // Hiển thị danh sách đơn hàng
    public List<OrderWithCustomerInfo> listAllOrders() {
        List<OrderWithCustomerInfo> orders = new ArrayList<>();
        String sql = "SELECT o.id, c.name as customer_name, o.order_date, o.total_amount " +
                "FROM orders o " +
                "JOIN customers c ON o.customer_id = c.id " +
                "ORDER BY o.order_date DESC";

        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                OrderWithCustomerInfo order = new OrderWithCustomerInfo(
                        rs.getInt("id"),
                        rs.getString("customer_name"),
                        rs.getDate("order_date").toLocalDate(),
                        rs.getBigDecimal("total_amount")
                );
                orders.add(order);
            }

            if (orders.isEmpty()) {
                System.out.println("Chưa có đơn hàng nào!");
            }

        } catch (SQLException e) {
            System.out.println("Lỗi khi lấy danh sách đơn hàng: " + e.getMessage());
        }

        return orders;
    }

    // Tìm kiếm đơn hàng theo khách hàng
    public List<OrderWithCustomerInfo> getOrdersByCustomer(int customerId) {
        List<OrderWithCustomerInfo> orders = new ArrayList<>();

        if (!isCustomerExists(customerId)) {
            System.out.println("Không tìm thấy khách hàng với ID: " + customerId);
            return orders;
        }

        String sql = "SELECT o.id, c.name as customer_name, o.order_date, o.total_amount " +
                "FROM orders o " +
                "JOIN customers c ON o.customer_id = c.id " +
                "WHERE o.customer_id = ? " +
                "ORDER BY o.order_date DESC";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, customerId);
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                OrderWithCustomerInfo order = new OrderWithCustomerInfo(
                        rs.getInt("id"),
                        rs.getString("customer_name"),
                        rs.getDate("order_date").toLocalDate(),
                        rs.getBigDecimal("total_amount")
                );
                orders.add(order);
            }

            if (orders.isEmpty()) {
                System.out.println("Khách hàng chưa có đơn hàng nào!");
            }

        } catch (SQLException e) {
            System.out.println("Lỗi khi tìm kiếm đơn hàng: " + e.getMessage());
        }

        return orders;
    }

    public Customer getCustomerById(int id) {
        String sql = "SELECT * FROM customers WHERE id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, id);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                return new Customer(
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getString("email")
                );
            }

        } catch (SQLException e) {
            System.out.println("Lỗi khi lấy thông tin khách hàng: " + e.getMessage());
        }

        return null;
    }
}