package entity;

import java.math.BigDecimal;
import java.time.LocalDate;

public class OrderWithCustomerInfo {
    private int orderId;
    private String customerName;
    private LocalDate orderDate;
    private BigDecimal totalAmount;

    public OrderWithCustomerInfo(int orderId, String customerName, LocalDate orderDate, BigDecimal totalAmount) {
        this.orderId = orderId;
        this.customerName = customerName;
        this.orderDate = orderDate;
        this.totalAmount = totalAmount;
    }

    // Getters and Setters
    public int getOrderId() { return orderId; }
    public void setOrderId(int orderId) { this.orderId = orderId; }

    public String getCustomerName() { return customerName; }
    public void setCustomerName(String customerName) { this.customerName = customerName; }

    public LocalDate getOrderDate() { return orderDate; }
    public void setOrderDate(LocalDate orderDate) { this.orderDate = orderDate; }

    public BigDecimal getTotalAmount() { return totalAmount; }
    public void setTotalAmount(BigDecimal totalAmount) { this.totalAmount = totalAmount; }

    @Override
    public String toString() {
        return String.format("Mã ĐH: %d | Khách hàng: %s | Ngày: %s | Tổng tiền: %.2f",
                orderId, customerName, orderDate, totalAmount);
    }
}