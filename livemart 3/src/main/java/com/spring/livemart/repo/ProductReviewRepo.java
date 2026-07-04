package com.spring.livemart.repo;

import com.spring.livemart.model.ProductReview;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProductReviewRepo extends JpaRepository<ProductReview, Long> {
    List<ProductReview> findByProductId(int productId);
}
