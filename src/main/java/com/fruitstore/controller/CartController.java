package com.fruitstore.controller;
import com.fruitstore.service.CartService;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
import org.springframework.context.annotation.Profile;
import java.util.Map;
@RestController @RequestMapping("/api") @Profile("demo")
public class CartController {
 private final CartService s;
 public CartController(CartService s){this.s=s;}
 @GetMapping("/cart") public Object cart(){return s.cart();}
 @PostMapping("/cart/items") public Object add(@RequestBody Map<String,Object> b){
  return s.change(((Number)b.get("productId")).intValue(),((Number)b.get("quantity")).intValue(),null,true,false);}
 @PatchMapping("/cart/items/{id}") public Object patch(@PathVariable int id,@RequestBody Map<String,Object>b){
  return s.change(id,b.containsKey("quantity")?((Number)b.get("quantity")).intValue():null,(Boolean)b.get("selected"),false,false);}
 @DeleteMapping("/cart/items/{id}") public Object remove(@PathVariable int id){return s.change(id,null,null,false,true);}
}
