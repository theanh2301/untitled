package com.fruitstore.controller;
import com.fruitstore.service.OrderService;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
import org.springframework.context.annotation.Profile;
import java.util.Map;
@RestController @RequestMapping("/api") @Profile("demo")
public class OrderController {
 private final OrderService s;
 public OrderController(OrderService s){this.s=s;}
 @PostMapping("/orders") @ResponseStatus(HttpStatus.CREATED) public Object create(@RequestBody Map<String,Object>b){return s.create(b);}
 @GetMapping("/me/orders") public Object mine(@RequestParam(defaultValue="all") String status){return s.list(status,false);}
 @GetMapping("/seller/orders") public Object seller(@RequestParam(defaultValue="all") String status){return s.list(status,true);}
 @GetMapping("/orders/{id}") public Object detail(@PathVariable String id){return s.detail(id);}
 @PostMapping("/orders/{id}/cancel") public Object cancel(@PathVariable String id){return s.cancel(id);}
 @PatchMapping("/seller/orders/{id}/status") public Object status(@PathVariable String id,@RequestBody Map<String,String>b){return s.status(id,b.get("status"));}
}
