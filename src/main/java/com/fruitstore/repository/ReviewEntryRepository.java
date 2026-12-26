package com.fruitstore.repository;

import com.fruitstore.entity.ReviewEntry;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ReviewEntryRepository extends JpaRepository<ReviewEntry,Integer> {
    List<ReviewEntry> findByProductIdOrderByIdDesc(Integer productId);
}
