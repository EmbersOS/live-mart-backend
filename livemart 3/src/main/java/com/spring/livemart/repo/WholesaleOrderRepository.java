package com.spring.livemart.repo;

import com.spring.livemart.model.WholesaleOrder;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface WholesaleOrderRepository extends JpaRepository<WholesaleOrder, Long> {
    List<WholesaleOrder> findByRetailerId(Long retailerId);
    List<WholesaleOrder> findByWholesalerId(Long wholesalerId);
}
