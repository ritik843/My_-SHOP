package com.example.backend.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.backend.model.UniformSize;

public interface UniformSizeRepository extends JpaRepository<UniformSize, Long> {
    List<UniformSize> findByItemIdOrderBySizeValueAsc(Long itemId);
}
