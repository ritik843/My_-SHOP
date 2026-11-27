package com.example.backend.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

import com.example.backend.model.Stock;

public interface StockRepository extends JpaRepository<Stock, Long> {
    Optional<Stock> findBySchoolIdAndItemIdAndSizeId(Long schoolId, Long itemId, Long sizeId);

    List<Stock> findByQuantityLessThanOrderByQuantityAsc(Integer threshold);

    @Modifying
    @Query("DELETE FROM Stock s WHERE s.size.id = :sizeId")
    void deleteBySizeId(Long sizeId);

    @Modifying
    @Query("DELETE FROM Stock s WHERE s.item.id = :itemId")
    void deleteByItemId(Long itemId);

    @Modifying
    @Query("DELETE FROM Stock s WHERE s.school.id = :schoolId")
    void deleteBySchoolId(Long schoolId);
}
