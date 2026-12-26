package com.fruitstore.controller;
import com.fruitstore.service.DemoData;
import com.fruitstore.service.SellerService;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
import org.springframework.context.annotation.Profile;
import java.time.LocalDate;
import java.util.Map;
@RestController @RequestMapping("/api/seller") @Profile("demo")
public class SellerController {
 private final SellerService s;
 public SellerController(SellerService s){this.s=s;}
 @GetMapping("/products") public Object list(@RequestParam(defaultValue="")String search,@RequestParam(defaultValue="all")String stock){return s.list(search,stock);}
 @PostMapping("/products") @ResponseStatus(HttpStatus.CREATED) public Object create(@RequestBody Map<String,Object>b){return s.save(null,b);}
 @PatchMapping("/products/{id}") public Object update(@PathVariable int id,@RequestBody Map<String,Object>b){return s.save(id,b);}
 @DeleteMapping("/products/{id}") @ResponseStatus(HttpStatus.NO_CONTENT) public void delete(@PathVariable int id){s.delete(id);}
 @GetMapping("/dashboard") public Object dashboard(@RequestParam(defaultValue="7")int days){if(days<1||days>366)throw new DemoData().bad();return s.analytics(LocalDate.now().minusDays(days-1),LocalDate.now(),true);}
 @GetMapping("/analytics") public Object analytics(@RequestParam LocalDate from,@RequestParam LocalDate to){return s.analytics(from,to,false);}
}
