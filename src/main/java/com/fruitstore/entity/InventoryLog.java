package com.fruitstore.entity;
import jakarta.persistence.*;
import java.time.LocalDateTime;
@Entity @Table(name="inventory_logs")
public class InventoryLog {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Integer id;
 @ManyToOne(optional=false) @JoinColumn(name="product_id", nullable=false, foreignKey=@ForeignKey(name="fk_inventory_product")) public Product product;
 @ManyToOne(optional=false) @JoinColumn(name="seller_id", nullable=false, foreignKey=@ForeignKey(name="fk_inventory_seller")) public User seller;
 @Column(name="change_type", nullable=false, length=30) public String changeType;
 @Column(name="quantity_change", nullable=false) public Integer quantityChange;
 @Column(name="stock_after", nullable=false) public Integer stockAfter;
 @Column(length=255) public String note;
 @Column(name="created_at", insertable=false, updatable=false) public LocalDateTime createdAt;
}
