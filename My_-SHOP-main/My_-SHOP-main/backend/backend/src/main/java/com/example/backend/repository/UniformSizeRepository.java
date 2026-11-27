package com.example.backend.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

import com.example.backend.model.UniformSize;

public interface UniformSizeRepository extends JpaRepository<UniformSize, Long> {
    List<UniformSize> findByItemIdOrderBySizeValueAsc(Long itemId);

    @Modifying
    @Query("DELETE FROM UniformSize u WHERE u.item.id = :itemId")
    void deleteByItemId(Long itemId);

    @Modifying
    @Query("DELETE FROM UniformSize u WHERE u.item.school.id = :schoolId")
    void deleteBySchoolId(Long schoolId);
}
