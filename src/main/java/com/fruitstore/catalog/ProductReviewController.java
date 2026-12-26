package com.fruitstore.catalog;

import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/products")
public class ProductReviewController {
    private final ProductReviewService reviews;
    public ProductReviewController(ProductReviewService reviews) { this.reviews=reviews; }

    @GetMapping("/{id}/reviews")
    public Object list(@PathVariable int id) { return reviews.list(id); }
}
