package com.fruitstore.entity;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
@Entity @Table(name="orders", indexes={@Index(name="idx_orders_buyer_date", columnList="buyer_id,created_at"),@Index(name="idx_orders_status_date", columnList="status,created_at")})
public class Order {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Integer id;
 @Column(name="order_code", nullable=false, unique=true, length=50) public String orderCode;
 @ManyToOne(optional=false) @JoinColumn(name="buyer_id", nullable=false, foreignKey=@ForeignKey(name="fk_orders_buyer")) public User buyer;
 @Column(name="total_amount", nullable=false, precision=14, scale=2) public BigDecimal totalAmount;
 @Column(nullable=false, length=30) public String status="PENDING";
 @Column(name="payment_method", nullable=false, length=30) public String paymentMethod="COD";
 @Column(name="payment_status", nullable=false, length=30) public String paymentStatus="UNPAID";
 @Column(name="receiver_email", length=150) public String receiverEmail;
 @Column(name="receiver_name", nullable=false, length=150) public String receiverName;
 @Column(name="receiver_phone", nullable=false, length=20) public String receiverPhone;
 @Column(name="shipping_address", nullable=false, columnDefinition="TEXT") public String shippingAddress;
 @Column(columnDefinition="TEXT") public String note;
 @Column(name="created_at") public LocalDateTime createdAt;
 @Column(name="updated_at") public LocalDateTime updatedAt;
 @PrePersist public void initializeDates(){if(createdAt==null)createdAt=LocalDateTime.now();updatedAt=createdAt;}
 @PreUpdate public void updateDate(){updatedAt=LocalDateTime.now();}
}
