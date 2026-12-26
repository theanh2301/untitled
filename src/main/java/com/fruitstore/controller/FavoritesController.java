package com.fruitstore.controller;
import com.fruitstore.service.FavoritesService;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
import org.springframework.context.annotation.Profile;
import java.util.Map;
@RestController @RequestMapping("/api") @Profile("demo")
public class FavoritesController {
 private final FavoritesService s;
 public FavoritesController(FavoritesService s){this.s=s;}
 @GetMapping("/me/favorites") public Object favorites(){return s.favorites();}
 @PutMapping("/me/favorites/{id}") @ResponseStatus(HttpStatus.NO_CONTENT) public void favorite(@PathVariable int id){s.favorite(id,true);}
 @DeleteMapping("/me/favorites/{id}") @ResponseStatus(HttpStatus.NO_CONTENT) public void unfavorite(@PathVariable int id){s.favorite(id,false);}
}
