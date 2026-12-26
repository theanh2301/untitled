package com.fruitstore.entity;
import jakarta.persistence.*;
@Entity @Table(name="roles")
public class Role {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Integer id;
 @Column(nullable=false, unique=true, length=50) public String name;
 @Column(length=255) public String description;
}
