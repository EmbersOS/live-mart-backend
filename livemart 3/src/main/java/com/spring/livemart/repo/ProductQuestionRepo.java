package com.spring.livemart.repo;

import com.spring.livemart.model.ProductQuestion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProductQuestionRepo extends JpaRepository<ProductQuestion, Long> {
    List<ProductQuestion> findByProductId(int productId);
}
