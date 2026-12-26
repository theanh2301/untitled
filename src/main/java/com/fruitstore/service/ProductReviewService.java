package com.fruitstore.service;

import com.fruitstore.entity.Product;
import com.fruitstore.entity.ReviewEntry;
import com.fruitstore.repository.ProductRepository;
import com.fruitstore.repository.ReviewEntryRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import java.util.Map;

@Service
@Transactional(readOnly=true)
public class ProductReviewService {
    private final ProductRepository products;
    private final ReviewEntryRepository reviews;
    public ProductReviewService(ProductRepository products, ReviewEntryRepository reviews) {
        this.products=products;
        this.reviews=reviews;
    }

    public Object list(int productId) {
        Product product=products.findById(productId).orElse(null);
        if(product==null || !"AVAILABLE".equals(product.status))
            throw new ResponseStatusException(HttpStatus.NOT_FOUND,"Không tìm thấy sản phẩm");
        var entries=reviews.findByProductIdOrderByIdDesc(productId);
        return Map.of("items",entries,"total",entries.size());
    }
}
