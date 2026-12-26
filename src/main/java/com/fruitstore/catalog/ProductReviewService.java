package com.fruitstore.catalog;

import com.fruitstore.entity.Product;
import com.fruitstore.demo.ReviewEntry;
import jakarta.persistence.EntityManager;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import java.util.Map;

@Service
@Transactional(readOnly=true)
public class ProductReviewService {
    private final EntityManager em;
    public ProductReviewService(EntityManager em) { this.em=em; }

    public Object list(int productId) {
        Product product=em.find(Product.class,productId);
        if(product==null || !"AVAILABLE".equals(product.status))
            throw new ResponseStatusException(HttpStatus.NOT_FOUND,"Không tìm thấy sản phẩm");
        var reviews=em.createQuery(
            "select r from ReviewEntry r where r.productId=:id order by r.id desc",ReviewEntry.class)
            .setParameter("id",productId).getResultList();
        return Map.of("items",reviews,"total",reviews.size());
    }
}
