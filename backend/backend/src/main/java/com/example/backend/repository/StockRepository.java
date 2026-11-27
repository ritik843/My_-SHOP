package com.example.backend.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.backend.model.Stock;

public interface StockRepository extends JpaRepository<Stock, Long> {
    Optional<Stock> findBySchoolIdAndItemIdAndSizeId(Long schoolId, Long itemId, Long sizeId);

    List<Stock> findByQuantityLessThanOrderByQuantityAsc(Integer threshold);
}
