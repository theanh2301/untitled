package com.fruitstore.service;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.*;
import java.math.BigDecimal;
@Service @Transactional
public class CartService {
 private final DemoData d;
 public CartService(DemoData d){this.d=d;}
 public Map<String,Object> cart(){
  var s=d.state();var items=new ArrayList<Map<String,Object>>();int qty=0;BigDecimal total=BigDecimal.ZERO;
  for(var e:s.cart.entrySet()){var p=d.product(e.getKey());boolean selected=!s.unselected.contains(p.id);
   items.add(Map.of("productId",p.id,"quantity",e.getValue(),"selected",selected,"product",d.productView(p)));
   qty+=e.getValue();if(selected)total=total.add(p.price.multiply(BigDecimal.valueOf(e.getValue())));
  }return Map.of("items",items,"totalQuantity",qty,"selectedTotal",total);
 }
 public Object change(int id,Integer quantity,Boolean selected,boolean add,boolean delete){
  var s=d.state();var p=d.product(id);
  if(delete){s.cart.remove(id);s.unselected.remove(id);return cart();}
  if(quantity!=null){int n=add?s.cart.getOrDefault(id,0)+quantity:quantity;
   if(quantity<1 || n>p.stockQuantity || !"AVAILABLE".equals(p.status))throw d.conflict();
   s.cart.put(id,n);}
  if(!s.cart.containsKey(id))throw d.missing();
  if(selected!=null){if(selected)s.unselected.remove(id);else s.unselected.add(id);}
  return cart();
 }
}
