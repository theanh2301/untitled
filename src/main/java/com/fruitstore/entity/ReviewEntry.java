package com.fruitstore.entity;
import jakarta.persistence.*;
import java.time.Instant;
@Entity @Table(name="review_entries",uniqueConstraints=@UniqueConstraint(columnNames={"orderId","productId"}))
public class ReviewEntry {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Integer id;
 public Integer orderId,productId;
 public String userName;
 public int score;
 @Column(length=2000) public String text;
 public Instant date;
}
