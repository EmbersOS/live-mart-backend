package com.spring.livemart.repo;

import com.spring.livemart.model.Wholesaler;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface WholesalerRepository extends JpaRepository<Wholesaler, Long> {
    Optional<Wholesaler> findByUserId(Long userId);
    Optional<Wholesaler> findByEmail(String email);
}
