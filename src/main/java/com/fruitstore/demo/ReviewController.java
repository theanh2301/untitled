package com.fruitstore.demo;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
import org.springframework.context.annotation.Profile;
import java.util.Map;
@RestController @RequestMapping("/api") @Profile("demo")
public class ReviewController {
 private final OrderService s;
 public ReviewController(OrderService s){this.s=s;}
 @PostMapping("/orders/{id}/reviews") public Object review(@PathVariable String id,@RequestBody Map<String,Object>b){return s.review(id,((Number)b.get("score")).intValue(),(String)b.get("text"));}
 @GetMapping("/products/{id}/reviews") public Object reviews(@PathVariable int id){return s.reviews(id);}
}
