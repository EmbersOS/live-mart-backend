package com.spring.livemart.repo;

import com.spring.livemart.model.OrderItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface OrderItemRepository extends JpaRepository<OrderItem, Long> {
    
    @Query("SELECT oi FROM OrderItem oi WHERE oi.product.retailerId = :retailerId")
    List<OrderItem> findByProductRetailerId(Long retailerId);
}
