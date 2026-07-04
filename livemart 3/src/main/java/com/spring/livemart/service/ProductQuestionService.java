package com.spring.livemart.service;

import com.spring.livemart.model.ProductQuestion;
import com.spring.livemart.repo.ProductQuestionRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class ProductQuestionService {

    @Autowired
    private ProductQuestionRepo productQuestionRepo;

    public List<ProductQuestion> getQuestionsByProductId(int productId) {
        return productQuestionRepo.findByProductId(productId);
    }

    public ProductQuestion createQuestion(ProductQuestion question) {
        return productQuestionRepo.save(question);
    }

    public ProductQuestion answerQuestion(Long questionId, String answer) {
        Optional<ProductQuestion> questionOpt = productQuestionRepo.findById(questionId);
        if (questionOpt.isPresent()) {
            ProductQuestion question = questionOpt.get();
            question.setAnswer(answer);
            question.setAnsweredAt(LocalDateTime.now());
            return productQuestionRepo.save(question);
        }
        return null; // Or throw exception
    }
}
