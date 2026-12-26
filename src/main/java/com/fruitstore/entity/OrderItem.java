package com.fruitstore.entity;
import jakarta.persistence.*;
import java.math.BigDecimal;
@Entity @Table(name="order_items")
public class OrderItem {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Integer id;
 @ManyToOne(optional=false) @JoinColumn(name="order_id", nullable=false, foreignKey=@ForeignKey(name="fk_order_items_order")) public Order order;
 @ManyToOne(optional=false) @JoinColumn(name="product_id", nullable=false, foreignKey=@ForeignKey(name="fk_order_items_product")) public Product product;
 @Column(name="product_name", nullable=false, length=200) public String productName;
 @Column(name="unit_price", nullable=false, precision=12, scale=2) public BigDecimal unitPrice;
 @Column(name="unit_snapshot", length=30) public String unitSnapshot;
 @Column(name="emoji_snapshot", length=30) public String emojiSnapshot;
 @Column(nullable=false) public Integer quantity;
 @Column(nullable=false, precision=14, scale=2) public BigDecimal subtotal;
}
