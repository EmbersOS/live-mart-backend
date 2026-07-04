package com.spring.livemart.service;

import com.spring.livemart.model.ProductReview;
import com.spring.livemart.repo.ProductReviewRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ProductReviewService {

    @Autowired
    private ProductReviewRepo productReviewRepo;

    public List<ProductReview> getReviewsByProductId(int productId) {
        return productReviewRepo.findByProductId(productId);
    }

    public ProductReview createReview(ProductReview review) {
        return productReviewRepo.save(review);
    }
}
