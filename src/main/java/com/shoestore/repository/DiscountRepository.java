package com.shoestore.repository;

import com.shoestore.entity.Discount;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDateTime;
import java.util.List;

public interface DiscountRepository extends JpaRepository<Discount, Long> {
    List<Discount> findByStatusAndStartDateBeforeAndEndDateAfter(
        String status, LocalDateTime now1, LocalDateTime now2);
}
