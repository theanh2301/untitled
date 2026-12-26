package com.fruitstore.entity;
import jakarta.persistence.*;
import java.time.LocalDateTime;
@Entity @Table(name="users")
public class User {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Integer id;
 @ManyToOne(optional=false) @JoinColumn(name="role_id", nullable=false, foreignKey=@ForeignKey(name="fk_users_role")) public Role role;
 @Column(nullable=false, unique=true, length=100) public String username;
 @Column(nullable=false, unique=true, length=150) public String email;
 @Column(name="password_hash", nullable=false, length=255) public String passwordHash;
 @Column(name="full_name", nullable=false, length=150) public String fullName;
 @Column(length=20) public String phone;
 @Column(columnDefinition="TEXT") public String address;
 @Column(name="avatar_url", length=500) public String avatarUrl;
 @Column(name="is_active", nullable=false) public Boolean active=true;
 @Column(name="created_at", insertable=false, updatable=false) public LocalDateTime createdAt;
 @Column(name="updated_at", insertable=false, updatable=false) public LocalDateTime updatedAt;
}
