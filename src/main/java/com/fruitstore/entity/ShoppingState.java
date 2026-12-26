package com.fruitstore.entity;
import jakarta.persistence.*;
import java.util.*;
@Entity @Table(name="shopping_state")
public class ShoppingState {
 @Id public Integer userId;
 @ElementCollection @CollectionTable(name="cart_lines") @MapKeyColumn(name="product_id")
 public Map<Integer,Integer> cart=new HashMap<>();
 @ElementCollection @CollectionTable(name="cart_selection") public Set<Integer> unselected=new HashSet<>();
 @ElementCollection @CollectionTable(name="favorite_products") public Set<Integer> favorites=new HashSet<>();
 @ElementCollection @CollectionTable(name="followed_shops") public Set<Integer> following=new HashSet<>();
 public boolean orderUpdates=true, promotions=false, emailUpdates=true;
}
