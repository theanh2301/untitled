package com.fruitstore.entity;
import jakarta.persistence.*;
import java.time.LocalDateTime;
@Entity @Table(name="categories")
public class Category {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Integer id;
 @Column(nullable=false, length=100) public String name;
 @Column(nullable=false, unique=true, length=120) public String slug;
 @Column(columnDefinition="TEXT") public String description;
 @Column(name="image_url", length=500) public String imageUrl;
 @Column(name="created_at", insertable=false, updatable=false) public LocalDateTime createdAt;
}
