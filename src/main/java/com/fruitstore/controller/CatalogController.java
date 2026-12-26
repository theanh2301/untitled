package com.fruitstore.controller;
import com.fruitstore.service.CatalogService;

import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class CatalogController {
    private final CatalogService catalog;
    public CatalogController(CatalogService catalog) { this.catalog=catalog; }
    @GetMapping("/categories") public Object categories() { return catalog.categories(); }
    @GetMapping("/products") public Object products(@RequestParam(required=false) String search,
        @RequestParam(required=false) String category,@RequestParam(defaultValue="1") int page,
        @RequestParam(defaultValue="20") int limit) {
        return catalog.products(search,category,page,limit,null,null);
    }
    @GetMapping("/products/{id}") public Object detail(@PathVariable int id) { return catalog.detail(id); }
    @GetMapping("/products/{id}/related") public Object related(@PathVariable int id) { return catalog.related(id); }
    @GetMapping("/shops/{id}") public Object shop(@PathVariable int id) { return catalog.shop(id); }
    @GetMapping("/shops/{id}/products") public Object shopProducts(@PathVariable int id,
        @RequestParam(defaultValue="best_selling") String sort,@RequestParam(defaultValue="1") int page,
        @RequestParam(defaultValue="20") int limit) {
        catalog.shop(id);
        return catalog.products(null,null,page,limit,id,sort);
    }
}
