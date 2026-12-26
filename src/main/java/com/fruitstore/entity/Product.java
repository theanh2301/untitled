package com.fruitstore.entity;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
@Entity @Table(name="products", indexes=@Index(name="idx_products_category_status", columnList="category_id,status"))
public class Product {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Integer id;
 @ManyToOne(optional=false) @JoinColumn(name="seller_id", nullable=false, foreignKey=@ForeignKey(name="fk_products_seller")) public User seller;
 @ManyToOne(optional=false) @JoinColumn(name="category_id", nullable=false, foreignKey=@ForeignKey(name="fk_products_category")) public Category category;
 @Column(nullable=false, length=200) public String name;
 @Column(columnDefinition="TEXT") public String description;
 @Column(length=100) public String origin;
 @Column(length=30) public String emoji;
 @Column(length=30) public String color;
 @Column(nullable=false, precision=12, scale=2) public BigDecimal price;
 @Column(nullable=false, length=30) public String unit;
 @Column(name="stock_quantity", nullable=false) public Integer stockQuantity=0;
 @Column(name="image_url", length=500) public String imageUrl;
 @Column(nullable=false, length=30) public String status="AVAILABLE";
 @Column(name="created_at", insertable=false, updatable=false) public LocalDateTime createdAt;
 @Column(name="updated_at", insertable=false, updatable=false) public LocalDateTime updatedAt;
}
