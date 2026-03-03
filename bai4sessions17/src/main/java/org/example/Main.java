package org.example;

import entity.*;
import manager.OrderManager;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class Main {
    private static final Scanner scanner = new Scanner(System.in);
    private static final OrderManager orderManager = new OrderManager();

    public static void main(String[] args) {
        while (true) {
            displayMenu();
            int choice = getIntInput("Chọn chức năng: ");

            switch (choice) {
                case 1:
                    addProduct();
                    break;
                case 2:
                    updateCustomer();
                    break;
                case 3:
                    createOrder();
                    break;
                case 4:
                    listAllOrders();
                    break;
                case 5:
                    getOrdersByCustomer();
                    break;
                case 0:
                    System.out.println("Tạm biệt!");
                    System.exit(0);
                default:
                    System.out.println("Chức năng không hợp lệ. Vui lòng chọn lại!");
            }

            System.out.println();
        }
    }

    private static void displayMenu() {
        System.out.println("===== QUẢN LÝ ĐƠN HÀNG =====");
        System.out.println("1. Thêm sản phẩm mới");
        System.out.println("2. Cập nhật thông tin khách hàng");
        System.out.println("3. Tạo đơn hàng mới");
        System.out.println("4. Hiển thị danh sách đơn hàng");
        System.out.println("5. Tìm kiếm đơn hàng theo khách hàng");
        System.out.println("0. Thoát");
        System.out.println("==============================");
    }

    private static void addProduct() {
        System.out.println("\n--- THÊM SẢN PHẨM MỚI ---");

        String name = getStringInput("Nhập tên sản phẩm: ");
        BigDecimal price = getPriceInput("Nhập giá sản phẩm: ");

        Product product = new Product(name, price);
        orderManager.addProduct(product);
    }

    private static void updateCustomer() {
        System.out.println("\n--- CẬP NHẬT THÔNG TIN KHÁCH HÀNG ---");

        // Hiển thị danh sách khách hàng
        List<Customer> customers = orderManager.getAllCustomers();
        if (customers.isEmpty()) {
            System.out.println("Chưa có khách hàng nào. Vui lòng thêm khách hàng trước!");
            return;
        }

        System.out.println("\nDanh sách khách hàng:");
        for (Customer c : customers) {
            System.out.println(c);
        }

        int customerId = getIntInput("\nNhập ID khách hàng cần cập nhật: ");

        Customer existingCustomer = orderManager.getCustomerById(customerId);
        if (existingCustomer == null) {
            System.out.println("Không tìm thấy khách hàng!");
            return;
        }

        System.out.println("Thông tin hiện tại: " + existingCustomer);

        String name = getStringInput("Nhập tên mới (Enter để giữ nguyên): ", existingCustomer.getName());
        String email = getEmailInput("Nhập email mới (Enter để giữ nguyên): ", existingCustomer.getEmail());

        Customer customer = new Customer(name, email);
        orderManager.updateCustomer(customerId, customer);
    }

    private static void createOrder() {
        System.out.println("\n--- TẠO ĐƠN HÀNG MỚI ---");

        // Kiểm tra khách hàng
        List<Customer> customers = orderManager.getAllCustomers();
        if (customers.isEmpty()) {
            System.out.println("Chưa có khách hàng nào. Vui lòng thêm khách hàng trước!");
            return;
        }

        System.out.println("\nDanh sách khách hàng:");
        for (Customer c : customers) {
            System.out.println(c);
        }

        int customerId = getIntInput("\nChọn ID khách hàng: ");

        // Kiểm tra sản phẩm
        List<Product> products = orderManager.getAllProducts();
        if (products.isEmpty()) {
            System.out.println("Chưa có sản phẩm nào. Vui lòng thêm sản phẩm trước!");
            return;
        }

        System.out.println("\nDanh sách sản phẩm:");
        for (Product p : products) {
            System.out.println(p);
        }

        // Nhập chi tiết đơn hàng
        List<OrderDetail> orderDetails = new ArrayList<>();

        while (true) {
            System.out.println("\n--- Nhập chi tiết sản phẩm ---");
            int productId = getIntInput("Chọn ID sản phẩm (0 để kết thúc): ");

            if (productId == 0) {
                break;
            }

            Product product = orderManager.getProductById(productId);
            if (product == null) {
                System.out.println("Sản phẩm không tồn tại!");
                continue;
            }

            int quantity = getIntInput("Nhập số lượng: ");
            if (quantity <= 0) {
                System.out.println("Số lượng phải lớn hơn 0!");
                continue;
            }

            OrderDetail detail = new OrderDetail();
            detail.setProductId(productId);
            detail.setQuantity(quantity);
            detail.setPrice(product.getPrice());
            orderDetails.add(detail);

            System.out.println("Đã thêm " + product.getName() + " (SL: " + quantity + ")");
        }

        if (orderDetails.isEmpty()) {
            System.out.println("Không có sản phẩm nào trong đơn hàng!");
            return;
        }

        // Tạo đơn hàng
        Order order = new Order();
        order.setCustomerId(customerId);

        orderManager.createOrder(order, orderDetails);
    }

    private static void listAllOrders() {
        System.out.println("\n--- DANH SÁCH TẤT CẢ ĐƠN HÀNG ---");

        List<OrderWithCustomerInfo> orders = orderManager.listAllOrders();

        if (orders.isEmpty()) {
            return;
        }

        System.out.println("\nKết quả:");
        for (OrderWithCustomerInfo order : orders) {
            System.out.println(order);
        }
        System.out.println("Tổng số đơn hàng: " + orders.size());
    }

    private static void getOrdersByCustomer() {
        System.out.println("\n--- TÌM KIẾM ĐƠN HÀNG THEO KHÁCH HÀNG ---");

        List<Customer> customers = orderManager.getAllCustomers();
        if (customers.isEmpty()) {
            System.out.println("Chưa có khách hàng nào!");
            return;
        }

        System.out.println("\nDanh sách khách hàng:");
        for (Customer c : customers) {
            System.out.println(c);
        }

        int customerId = getIntInput("\nNhập ID khách hàng: ");

        List<OrderWithCustomerInfo> orders = orderManager.getOrdersByCustomer(customerId);

        if (!orders.isEmpty()) {
            System.out.println("\nĐơn hàng của khách hàng:");
            for (OrderWithCustomerInfo order : orders) {
                System.out.println(order);
            }
            System.out.println("Tổng số đơn hàng: " + orders.size());
        }
    }

    // Helper methods for input validation
    private static int getIntInput(String prompt) {
        while (true) {
            try {
                System.out.print(prompt);
                return Integer.parseInt(scanner.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Vui lòng nhập số hợp lệ!");
            }
        }
    }

    private static String getStringInput(String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            if (!input.isEmpty()) {
                return input;
            }
            System.out.println("Dữ liệu không được để trống!");
        }
    }

    private static String getStringInput(String prompt, String defaultValue) {
        System.out.print(prompt);
        String input = scanner.nextLine().trim();
        return input.isEmpty() ? defaultValue : input;
    }

    private static String getEmailInput(String prompt, String defaultValue) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();

            if (input.isEmpty()) {
                return defaultValue;
            }

            if (input.contains("@") && input.contains(".")) {
                return input;
            }

            System.out.println("Email không hợp lệ! Email phải chứa @ và .");
        }
    }

    private static BigDecimal getPriceInput(String prompt) {
        while (true) {
            try {
                System.out.print(prompt);
                BigDecimal price = new BigDecimal(scanner.nextLine().trim());
                if (price.compareTo(BigDecimal.ZERO) > 0) {
                    return price;
                }
                System.out.println("Giá phải lớn hơn 0!");
            } catch (NumberFormatException e) {
                System.out.println("Vui lòng nhập giá hợp lệ!");
            }
        }
    }
}