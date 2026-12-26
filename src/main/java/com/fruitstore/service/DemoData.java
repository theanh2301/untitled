package com.fruitstore.service;
import com.fruitstore.entity.*;
import jakarta.persistence.*;
import org.springframework.stereotype.Component;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import java.util.*;
@Component
public class DemoData {
 @PersistenceContext public EntityManager em;
 public User user(String role) {
  var auth=org.springframework.security.core.context.SecurityContextHolder.getContext().getAuthentication();
  if(auth!=null && auth.getPrincipal() instanceof com.fruitstore.config.AuthSecurityConfig.AuthPrincipal principal) {
   User current=em.find(User.class,principal.id());
   if(current==null || !Boolean.TRUE.equals(current.active)) throw new org.springframework.web.server.ResponseStatusException(org.springframework.http.HttpStatus.UNAUTHORIZED,"Tài khoản không hoạt động");
   if(role!=null && !role.equals(current.role.name)) throw new org.springframework.web.server.ResponseStatusException(org.springframework.http.HttpStatus.FORBIDDEN,"Tài khoản không có quyền thực hiện thao tác này");
   return current;
  }
  return firstUser(role);
 }
 public User currentUser(){
  var auth=org.springframework.security.core.context.SecurityContextHolder.getContext().getAuthentication();
  return auth!=null && auth.getPrincipal() instanceof com.fruitstore.config.AuthSecurityConfig.AuthPrincipal ? user(null) : firstUser("BUYER");
 }
 private User firstUser(String role) {
  var rows=em.createQuery("select u from User u where u.role.name=:role order by u.id",User.class)
   .setParameter("role",role).setMaxResults(1).getResultList();
  if(rows.isEmpty()) throw missing(); return rows.get(0);
 }
 public ResponseStatusException missing(){return new ResponseStatusException(HttpStatus.NOT_FOUND,"Không tìm thấy dữ liệu");}
 public ResponseStatusException bad(){return new ResponseStatusException(HttpStatus.BAD_REQUEST,"Dữ liệu không hợp lệ");}
 public ResponseStatusException conflict(){return new ResponseStatusException(HttpStatus.CONFLICT,"Dữ liệu đã thay đổi hoặc không đủ tồn kho");}
 public Product product(int id){Product p=em.find(Product.class,id); if(p==null) throw missing(); return p;}
 public ShoppingState state(){int id=currentUser().id; ShoppingState s=em.find(ShoppingState.class,id);
  if(s==null){s=new ShoppingState();s.userId=id;em.persist(s);} return s;}
 public Map<String,Object> productView(Product p){
  Map<String,Object> m=new LinkedHashMap<>();m.put("id",p.id);m.put("name",p.name);m.put("category",p.category.name);
  m.put("price",p.price);m.put("stock",p.stockQuantity);m.put("unit",p.unit);m.put("shopId",p.seller.id);
  m.put("description",p.description);m.put("imageUrl",p.imageUrl);
  m.put("origin",p.origin==null?"":p.origin);m.put("emoji",p.emoji==null?"🍎":p.emoji);
  m.put("color",p.color==null?"#fff0dc":p.color);return m;
 }
}
