package com.fruitstore.service;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.*;
import java.math.BigDecimal;
@Service @Transactional
public class FavoritesService {
 private final DemoData d;
 public FavoritesService(DemoData d){this.d=d;}
 public Object favorites(){return Map.of("items",d.state().favorites.stream().map(d::product).map(d::productView).toList());}
 public void favorite(int id,boolean on){d.product(id);if(on)d.state().favorites.add(id);else d.state().favorites.remove(id);}
}
