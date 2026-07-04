package com.spring.livemart.repo;

import com.spring.livemart.model.WholesaleCartItem;
import com.spring.livemart.model.Retailer;
import com.spring.livemart.model.WholesaleProduct;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface WholesaleCartItemRepository extends JpaRepository<WholesaleCartItem, Long> {
    List<WholesaleCartItem> findByRetailerId(Long retailerId);
    Optional<WholesaleCartItem> findByRetailerAndWholesaleProduct(Retailer retailer, WholesaleProduct wholesaleProduct);
    void deleteByRetailerAndWholesaleProduct(Retailer retailer, WholesaleProduct wholesaleProduct);
}
